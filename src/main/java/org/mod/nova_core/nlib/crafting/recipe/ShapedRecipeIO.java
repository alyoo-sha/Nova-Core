package org.mod.nova_core.nlib.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.Map;

// Общий разбор и запись формы фигурных рецептов (JSON и сеть). Требует AT для ShapedRecipe
// Shared parsing and writing of shaped recipe layout (JSON and network). Requires the ShapedRecipe AT
final class ShapedRecipeIO {
    // Общая часть: всё, кроме результата / Common part: everything except the result
    record Head(String group, CraftingBookCategory category, int width, int height, NonNullList<Ingredient> ingredients) {}

    private ShapedRecipeIO() {}

    static Head readJson(JsonObject json) {
        String group = GsonHelper.getAsString(json, "group", "");
        CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                GsonHelper.getAsString(json, "category", null), CraftingBookCategory.MISC);
        Map<String, Ingredient> key = ShapedRecipe.keyFromJson(GsonHelper.getAsJsonObject(json, "key"));
        String[] pattern = ShapedRecipe.shrink(ShapedRecipe.patternFromJson(GsonHelper.getAsJsonArray(json, "pattern")));
        int width = pattern[0].length();
        int height = pattern.length;
        NonNullList<Ingredient> ingredients = ShapedRecipe.dissolvePattern(pattern, key, width, height);
        return new Head(group, category, width, height, ingredients);
    }

    static Head readNetwork(FriendlyByteBuf buffer) {
        String group = buffer.readUtf(32767);
        CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
        int width = buffer.readVarInt();
        int height = buffer.readVarInt();
        NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
        for (int i = 0; i < ingredients.size(); i++) {
            ingredients.set(i, Ingredient.fromNetwork(buffer));
        }
        return new Head(group, category, width, height, ingredients);
    }

    static void writeNetwork(FriendlyByteBuf buffer, ShapedRecipe recipe) {
        buffer.writeUtf(recipe.getGroup());
        buffer.writeEnum(recipe.category());
        buffer.writeVarInt(recipe.getWidth());
        buffer.writeVarInt(recipe.getHeight());
        for (Ingredient ingredient : recipe.getIngredients()) {
            ingredient.toNetwork(buffer);
        }
    }

    static boolean readShowNotification(JsonObject json) {
        return GsonHelper.getAsBoolean(json, "show_notification", true);
    }
}