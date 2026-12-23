package org.mod.nova_core.nlib.event;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.eventbus.api.Event;

import java.util.List;

// Событие загрузки рецептов: добавляйте свои рецепты в getRecipes() (шина MinecraftForge.EVENT_BUS)
// Рецепт с уже существующим id заменит старый
// Recipe loading event: add your recipes to getRecipes() (MinecraftForge.EVENT_BUS)
// A recipe with an already existing id replaces the old one
public class NLibRecipeLoadingEvent extends Event {
    private final RecipeManager recipeManager;
    private final List<Recipe<?>> recipes;

    public NLibRecipeLoadingEvent(RecipeManager recipeManager, List<Recipe<?>> recipes) {
        this.recipeManager = recipeManager;
        this.recipes = recipes;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    public List<Recipe<?>> getRecipes() {
        return recipes;
    }
}