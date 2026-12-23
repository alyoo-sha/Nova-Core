package org.mod.nova_core.nlib.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

// Кэш последнего подошедшего рецепта, чтобы не искать его каждый тик
// Cache of the last matched recipe so it is not searched for every tick
public class CachedRecipe<T extends Recipe<Container>> {
    private final RecipeType<T> type;
    private T recipe;

    public CachedRecipe(RecipeType<T> type) {
        this.type = type;
    }

    public boolean check(Container inventory, Level level) {
        if (recipe != null && recipe.matches(inventory, level)) return true;

        recipe = level.getRecipeManager().getRecipeFor(type, inventory, level).orElse(null);
        return recipe != null;
    }

    public boolean check(BaseItemStackHandler inventory, Level level) {
        return check(inventory.asRecipeWrapper(), level);
    }

    public boolean exists() {
        return recipe != null;
    }

    @Nullable
    public T get() {
        return recipe;
    }

    @Nullable
    public T checkAndGet(Container inventory, Level level) {
        return check(inventory, level) ? recipe : null;
    }

    @Nullable
    public T checkAndGet(BaseItemStackHandler inventory, Level level) {
        return check(inventory, level) ? recipe : null;
    }
}