package org.mod.nova_core.nlib.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.Mod;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.config.NLibConfig;

import java.util.List;
import java.util.stream.Stream;

// Тултипы тегов и NBT (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Tag and NBT tooltips (based on Cucumber Library, © 2018 BlakeBr0, MIT)
@Mod.EventBusSubscriber(modid = Nova_core.MOD_ID, value = Dist.CLIENT)
public final class NLibTooltips {
    private static final String KEY = "tooltip.nova_core.nlib.";
    private static final int MAX_NBT_LINES = 40;

    private NLibTooltips() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltip(ItemTooltipEvent event) {
        // Только при F3+H / Only with F3+H
        if (!event.getFlags().isAdvanced()) return;

        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();

        if (NLibConfig.TAG_TOOLTIPS.get()) addTags(stack, tooltip);
        if (NLibConfig.NBT_TOOLTIPS.get()) addNbt(stack, tooltip);
    }

    private static void addTags(ItemStack stack, List<Component> tooltip) {
        List<ResourceLocation> blocks = stack.getItem() instanceof BlockItem blockItem
                ? sorted(blockItem.getBlock().defaultBlockState().getTags())
                : List.of();
        List<ResourceLocation> items = sorted(stack.getTags());
        List<ResourceLocation> fluids = FluidUtil.getFluidContained(stack)
                .map(fluid -> sorted(fluid.getFluid().defaultFluidState().getTags()))
                .orElse(List.of());

        if (blocks.isEmpty() && items.isEmpty() && fluids.isEmpty()) return;

        if (!Screen.hasControlDown()) {
            tooltip.add(line("hold_ctrl"));
            return;
        }

        addGroup(tooltip, "block_tags", blocks);
        addGroup(tooltip, "item_tags", items);
        addGroup(tooltip, "fluid_tags", fluids);
    }

    private static void addNbt(ItemStack stack, List<Component> tooltip) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;

        if (!Screen.hasAltDown()) {
            tooltip.add(line("hold_alt"));
            return;
        }

        String[] lines = new SnbtPrinterTagVisitor().visit(tag).split("\n");
        int shown = Math.min(lines.length, MAX_NBT_LINES);
        for (int i = 0; i < shown; i++) {
            tooltip.add(Component.literal(lines[i]).withStyle(ChatFormatting.DARK_GRAY));
        }
        // Обрезаем большой NBT / Cut off large NBT
        if (lines.length > shown) {
            tooltip.add(Component.translatable(KEY + "more_lines", lines.length - shown)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static <T> List<ResourceLocation> sorted(Stream<TagKey<T>> tags) {
        return tags.map(TagKey::location).sorted().toList();
    }

    private static void addGroup(List<Component> tooltip, String key, List<ResourceLocation> tags) {
        if (tags.isEmpty()) return;
        tooltip.add(line(key));
        for (ResourceLocation tag : tags) {
            tooltip.add(Component.literal("  " + tag).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static Component line(String key) {
        return Component.translatable(KEY + key).withStyle(ChatFormatting.GRAY);
    }
}