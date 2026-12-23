package org.mod.nova_core.nlib.crafting;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.common.MinecraftForge;
import org.mod.nova_core.nlib.event.NLibRecipeLoadingEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

// Рассылает NLibRecipeLoadingEvent; вызывается из RecipeManagerMixin
// Fires NLibRecipeLoadingEvent; called from RecipeManagerMixin
public final class NLibRecipeLoading {
    private static final Logger LOGGER = LogUtils.getLogger();

    private NLibRecipeLoading() {}

    public static List<Recipe<?>> collect(RecipeManager manager) {
        List<Recipe<?>> recipes = new ArrayList<>();
        try {
            MinecraftForge.EVENT_BUS.post(new NLibRecipeLoadingEvent(manager, recipes));
        } catch (Exception e) {
            // Ошибка слушателя не должна ломать загрузку рецептов / A listener error must not break recipe loading
            LOGGER.error("An error occurred while firing NLibRecipeLoadingEvent", e);
        }
        LOGGER.info("NLib: recipes added through NLibRecipeLoadingEvent: {}", recipes.size());
        return recipes;
    }
}