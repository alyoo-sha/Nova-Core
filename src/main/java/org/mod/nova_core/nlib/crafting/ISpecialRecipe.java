package org.mod.nova_core.nlib.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

// Рецепт машины, работающий с IItemHandler (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Machine recipe working with IItemHandler (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public interface ISpecialRecipe extends Recipe<Container> {
    ItemStack assemble(IItemHandler inventory, RegistryAccess access);

    @Override
    default ItemStack assemble(Container inventory, RegistryAccess access) {
        return assemble(new InvWrapper(inventory), access);
    }

    @Override
    default boolean matches(Container inventory, Level level) {
        return matches(new InvWrapper(inventory));
    }

    @Override
    default NonNullList<ItemStack> getRemainingItems(Container inventory) {
        return getRemainingItems(new InvWrapper(inventory));
    }

    default boolean matches(IItemHandler inventory) {
        return matches(inventory, 0, inventory.getSlots());
    }

    // Слоты [startIndex, endIndex) должны подойти под ингредиенты / Slots [startIndex, endIndex) must match the ingredients
    default boolean matches(IItemHandler inventory, int startIndex, int endIndex) {
        NonNullList<ItemStack> inputs = NonNullList.create();
        for (int i = startIndex; i < endIndex; i++) {
            inputs.add(inventory.getStackInSlot(i));
        }
        return RecipeMatcher.findMatches(inputs, getIngredients()) != null;
    }

    default NonNullList<ItemStack> getRemainingItems(IItemHandler inventory) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inventory.getSlots(), ItemStack.EMPTY);
        for (int i = 0; i < remaining.size(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.hasCraftingRemainingItem()) {
                remaining.set(i, stack.getCraftingRemainingItem());
            }
        }
        return remaining;
    }
}