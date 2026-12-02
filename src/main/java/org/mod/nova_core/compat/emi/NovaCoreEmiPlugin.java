package org.mod.nova_core.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import org.mod.nova_core.ui.minecraft.RecipeBookPanel;

// Необязательная интеграция с EMI: область книги рецептов Nova исключается из панелей EMI, они её обходят.
// Класс загружает только EMI, остальной код Nova Core о нём не знает
// An optional EMI integration: the Nova recipe book area is excluded from the EMI panels, so they avoid it.
// Only EMI loads this class, the rest of Nova Core does not know about it
@EmiEntrypoint
public final class NovaCoreEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, consumer) -> {
            int[] area = RecipeBookPanel.reservedBounds(screen);
            if (area != null) consumer.accept(new Bounds(area[0], area[1], area[2], area[3]));
        });
    }
}