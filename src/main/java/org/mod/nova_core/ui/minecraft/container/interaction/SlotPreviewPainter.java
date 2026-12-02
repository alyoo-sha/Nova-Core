package org.mod.nova_core.ui.minecraft.container.interaction;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

// Рисует предпросмотр слота. Вызывать между отрисовкой слотов и предметом на курсоре (в этой фазе ванильный экран
// выключает проверку глубины, поэтому порядок вызовов и есть порядок наложения). Один код для окон Nova и чужих окон
// Draws a slot preview. Call it between the slot drawing and the cursor item (in this phase the vanilla screen
// disables the depth test, so the call order is the layering order). One code for Nova windows and foreign windows
public final class SlotPreviewPainter {
    private static final int ADDED_COLOR = 0xFFFF55;

    private SlotPreviewPainter() {}

    // x, y: левый верхний угол слота (16x16) в координатах окна, то есть от leftPos и topPos
    // x, y: the top-left corner of the slot (16x16) in window coordinates, i.e. relative to leftPos and topPos
    public static void draw(GuiGraphics g, Font font, int x, int y, SlotPreview preview) {
        if (preview.slotHasItem()) {
            g.drawString(font, "+" + preview.added(), x, y, ADDED_COLOR, true);
        } else {
            ItemStack shown = preview.stack().copy();
            shown.setCount(preview.added());
            g.renderItem(shown, x, y);
            g.renderItemDecorations(font, shown, x, y, ChatFormatting.YELLOW + String.valueOf(preview.added()));
        }
    }
}