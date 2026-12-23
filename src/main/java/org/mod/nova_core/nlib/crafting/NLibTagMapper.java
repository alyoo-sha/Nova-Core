package org.mod.nova_core.nlib.crafting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITagManager;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.config.NLibConfig;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Сопоставление тегов с предметами через config/nova_core-nlib-tags.json
// (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Maps tags to items via config/nova_core-nlib-tags.json
// (based on Cucumber Library, © 2018 BlakeBr0, MIT)
@Mod.EventBusSubscriber(modid = Nova_core.MOD_ID)
public final class NLibTagMapper {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String COMMENT_KEY = "__comment";
    private static final String NULL_VALUE = "null";
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("nova_core-nlib-tags.json");

    // Тег -> id предмета / Tag -> item id
    private static final Map<String, String> TAG_TO_ITEM = new ConcurrentHashMap<>();

    // Содержимое файла; доступ только под synchronized / File contents; access only under synchronized
    private static JsonObject root = createEmptyRoot();
    // false, если файл битый: тогда не перезаписываем его / false if the file is broken: then we never overwrite it
    private static boolean writable = true;

    private NLibTagMapper() {}

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.shouldUpdateStaticData()) reload();
    }

    // Читает файл и заново заполняет карту / Reads the file and refills the map
    public static synchronized void reload() {
        long start = System.nanoTime();
        TAG_TO_ITEM.clear();
        root = readFile();

        boolean refresh = NLibConfig.AUTO_REFRESH_TAG_ENTRIES.get();
        boolean changed = false;

        // Копия, потому что computeEntry меняет root / A copy, because computeEntry modifies root
        for (Map.Entry<String, JsonElement> entry : new ArrayList<>(root.entrySet())) {
            String tagId = entry.getKey();
            if (COMMENT_KEY.equals(tagId)) continue;

            String itemId = entry.getValue().isJsonPrimitive() ? entry.getValue().getAsString() : "";
            // Пустое или "null" значение: подберём предмет при первом запросе / Empty or "null": picked on first request
            if (isBlank(itemId)) continue;

            if (refresh && resolve(itemId) == Items.AIR) {
                computeEntry(tagId);
                changed = true;
            } else {
                TAG_TO_ITEM.put(tagId, itemId);
            }
        }

        if (changed) save();
        LOGGER.info("Loaded nova_core-nlib-tags.json in {} ms", (System.nanoTime() - start) / 1_000_000L);
    }

    public static Item getItemForTag(String tagId) {
        String itemId = TAG_TO_ITEM.get(tagId);
        if (itemId == null) {
            synchronized (NLibTagMapper.class) {
                itemId = TAG_TO_ITEM.get(tagId);
                if (itemId == null) {
                    itemId = computeEntry(tagId);
                    save();
                }
            }
        }
        return resolve(itemId);
    }

    public static ItemStack getStackForTag(String tagId, int count) {
        Item item = getItemForTag(tagId);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, count);
    }

    // Выбирает предмет для тега и записывает в root и карту (без сохранения на диск)
    // Picks an item for the tag and writes it to root and the map (no saving to disk)
    private static String computeEntry(String tagId) {
        String itemId = NULL_VALUE;
        ResourceLocation tagLocation = ResourceLocation.tryParse(tagId);
        if (tagLocation != null) {
            Item item = pickItem(tagLocation);
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
            if (item != Items.AIR && key != null) itemId = key.toString();
        }
        root.addProperty(tagId, itemId);
        TAG_TO_ITEM.put(tagId, itemId);
        return itemId;
    }

    // Мод из списка приоритетов выигрывает; остальные по id для стабильности
    // A mod from the priority list wins; the rest are ordered by id for stability
    private static Item pickItem(ResourceLocation tagLocation) {
        ITagManager<Item> tags = ForgeRegistries.ITEMS.tags();
        if (tags == null) return Items.AIR;

        List<? extends String> priorities = NLibConfig.MOD_TAG_PRIORITIES.get();
        return tags.getTag(ItemTags.create(tagLocation)).stream()
                .min(Comparator.comparingInt((Item item) -> priorityOf(item, priorities))
                        .thenComparing(item -> String.valueOf(ForgeRegistries.ITEMS.getKey(item))))
                .orElse(Items.AIR);
    }

    private static int priorityOf(Item item, List<? extends String> priorities) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        if (key == null) return Integer.MAX_VALUE;
        int index = priorities.indexOf(key.getNamespace());
        return index < 0 ? Integer.MAX_VALUE : index;
    }

    private static Item resolve(String itemId) {
        if (isBlank(itemId)) return Items.AIR;
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        return id == null ? Items.AIR : ForgeRegistries.ITEMS.getValue(id);
    }

    private static boolean isBlank(String value) {
        return value.isEmpty() || NULL_VALUE.equalsIgnoreCase(value);
    }

    private static JsonObject createEmptyRoot() {
        JsonObject object = new JsonObject();
        object.addProperty(COMMENT_KEY, "Tag -> item id. Empty or null = pick automatically. / Тег -> id предмета. Пусто или null = выбрать автоматически.");
        return object;
    }

    private static JsonObject readFile() {
        if (!Files.isRegularFile(FILE)) {
            writable = true;
            root = createEmptyRoot();
            save();
            return root;
        }
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (parsed.isJsonObject()) {
                writable = true;
                return parsed.getAsJsonObject();
            }
            LOGGER.error("nova_core-nlib-tags.json is not a JSON object");
        } catch (IOException | JsonParseException e) {
            LOGGER.error("An error occurred while reading nova_core-nlib-tags.json", e);
        }
        // Не трогаем битый файл, чтобы не потерять правки пользователя / Leave a broken file alone so user edits are not lost
        writable = false;
        return createEmptyRoot();
    }

    private static void save() {
        if (!writable) return;
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            GSON.toJson(root, writer);
        } catch (IOException e) {
            LOGGER.error("An error occurred while writing nova_core-nlib-tags.json", e);
        }
    }
}