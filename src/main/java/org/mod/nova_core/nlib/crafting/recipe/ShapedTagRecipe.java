package org.mod.nova_core.nlib.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.mod.nova_core.nlib.crafting.NLibRecipeSerializers;
import org.mod.nova_core.nlib.crafting.NLibTagMapper;

import java.util.function.Supplier;

// Фигурный рецепт без отражения с результатом по тегу: {"result": {"tag": "forge:ingots/copper", "count": 2}}
// Shaped recipe without mirroring whose result comes from a tag
public class ShapedTagRecipe extends ShapedNoMirrorRecipe {
    // Результат вычисляется при каждом обращении, чтобы не закэшировать пустое значение до загрузки тегов
    // The result is evaluated on every access so an empty value is not cached before tags are loaded
    private final Supplier<ItemStack> output;

    public ShapedTagRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                           NonNullList<Ingredient> inputs, Supplier<ItemStack> output, boolean showNotification) {
        super(id, group, category, width, height, inputs, ItemStack.EMPTY, showNotification);
        this.output = output;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return output.get();
    }

    @Override
    public boolean isSpecial() {
        return output.get().isEmpty();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NLibRecipeSerializers.SHAPED_TAG.get();
    }

    public static class Serializer implements RecipeSerializer<ShapedTagRecipe> {
        @Override
        public ShapedTagRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readJson(json);
            JsonObject result = GsonHelper.getAsJsonObject(json, "result");
            String tag = GsonHelper.getAsString(result, "tag");
            int count = GsonHelper.getAsInt(result, "count", 1);
            boolean show = ShapedRecipeIO.readShowNotification(json);
            return new ShapedTagRecipe(id, head.group(), head.category(), head.width(), head.height(), head.ingredients(),
                    () -> NLibTagMapper.getStackForTag(tag, count), show);
        }

        @Override
        public ShapedTagRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readNetwork(buffer);
            // На клиенте результат уже готов, теги не нужны / On the client the result is ready, no tags needed
            ItemStack output = buffer.readItem();
            boolean show = buffer.readBoolean();
            return new ShapedTagRecipe(id, head.group(), head.category(), head.width(), head.height(), head.ingredients(),
                    () -> output, show);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapedTagRecipe recipe) {
            ShapedRecipeIO.writeNetwork(buffer, recipe);
            buffer.writeItemStack(recipe.output.get(), false);
            buffer.writeBoolean(recipe.showNotification());
        }
    }
}