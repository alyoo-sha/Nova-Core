package org.mod.nova_core.nlib.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.mod.nova_core.nlib.crafting.NLibRecipeSerializers;

// Фигурный рецепт без зеркального отражения (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Shaped recipe without mirroring (based on Cucumber Library, © 2018 BlakeBr0, MIT)
public class ShapedNoMirrorRecipe extends ShapedRecipe {
    private final ItemStack output;

    public ShapedNoMirrorRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                                NonNullList<Ingredient> inputs, ItemStack output, boolean showNotification) {
        super(id, group, category, width, height, inputs, output, showNotification);
        this.output = output;
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level level) {
        for (int x = 0; x <= inventory.getWidth() - getWidth(); x++) {
            for (int y = 0; y <= inventory.getHeight() - getHeight(); y++) {
                if (checkMatch(inventory, x, y)) return true;
            }
        }
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NLibRecipeSerializers.SHAPED_NO_MIRROR.get();
    }

    private boolean checkMatch(CraftingContainer inventory, int offsetX, int offsetY) {
        for (int i = 0; i < inventory.getWidth(); i++) {
            for (int j = 0; j < inventory.getHeight(); j++) {
                int k = i - offsetX;
                int l = j - offsetY;
                Ingredient ingredient = Ingredient.EMPTY;
                if (k >= 0 && l >= 0 && k < getWidth() && l < getHeight()) {
                    ingredient = getIngredients().get(k + l * getWidth());
                }
                if (!ingredient.test(inventory.getItem(i + j * inventory.getWidth()))) return false;
            }
        }
        return true;
    }

    public static class Serializer implements RecipeSerializer<ShapedNoMirrorRecipe> {
        @Override
        public ShapedNoMirrorRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readJson(json);
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            boolean show = ShapedRecipeIO.readShowNotification(json);
            return new ShapedNoMirrorRecipe(id, head.group(), head.category(), head.width(), head.height(), head.ingredients(), output, show);
        }

        @Override
        public ShapedNoMirrorRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readNetwork(buffer);
            ItemStack output = buffer.readItem();
            boolean show = buffer.readBoolean();
            return new ShapedNoMirrorRecipe(id, head.group(), head.category(), head.width(), head.height(), head.ingredients(), output, show);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapedNoMirrorRecipe recipe) {
            ShapedRecipeIO.writeNetwork(buffer, recipe);
            buffer.writeItem(recipe.output);
            buffer.writeBoolean(recipe.showNotification());
        }
    }
}