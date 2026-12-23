package org.mod.nova_core.ui.api;

import org.mod.nova_core.ui.graphics.UiGraphics;
import org.mod.nova_core.ui.graphics.UiText;
import org.mod.nova_core.ui.overlay.TooltipBubble;
import org.mod.nova_core.ui.overlay.Tooltips;

import java.util.function.Supplier;

// Текст, который заново запрашивается каждый кадр (значения меняются во время работы окна)
// Text that is re-read every frame (values change while the window is open)
public class LiveTextWidget extends TextWidget {
    private static final long TOOLTIP_DELAY_MS = 250L;

    private final Supplier<UiText> source;

    // Длинный текст обрезается многоточием, полный текст показывается в подсказке
    // Long text is cut with an ellipsis, the full text is shown in the tooltip
    public LiveTextWidget(int x, int y, int width, int height, Supplier<UiText> source) {
        this(x, y, width, height, source, null);
    }

    // Своя подсказка (поставщик может вернуть null: тогда подсказки нет)
    // A custom tooltip (the supplier may return null: then there is no tooltip)
    public LiveTextWidget(int x, int y, int width, int height, Supplier<UiText> source, Supplier<TooltipBubble> tooltip) {
        super(x, y, width, height, source.get());
        this.source = source;
        if (tooltip != null) {
            Tooltips.attach(this, tooltip, TOOLTIP_DELAY_MS);
        } else {
            setEllipsize(true);
        }
    }

    @Override
    protected void renderSelf(UiGraphics g, int mouseX, int mouseY, float partialTick) {
        setText(source.get());
        super.renderSelf(g, mouseX, mouseY, partialTick);
    }
}