package org.mod.nova_core.nlib.crafting.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.mod.nova_core.nlib.crafting.NLibRecipeSerializers;
import org.mod.nova_core.nlib.crafting.NLibTagMapper;

import java.util.function.Supplier;

// Бесформенный рецепт с результатом по тегу / Shapeless recipe whose result comes from a tag
public class ShapelessTagRecipe extends ShapelessRecipe {
    private static final int MAX_INGREDIENTS = 9;

    // Вычисляется при каждом обращении (см. ShapedTagRecipe) / Evaluated on every access (see ShapedTagRecipe)
    private final Supplier<ItemStack> output;

    public ShapelessTagRecipe(ResourceLocation id, String group, CraftingBookCategory category,
                              NonNullList<Ingredient> inputs, Supplier<ItemStack> output) {
        super(id, group, category, ItemStack.EMPTY, inputs);
        this.output = output;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return output.get();
    }

    // У ванильного ShapelessRecipe assemble берёт своё пустое поле, поэтому переопределяем
    // Vanilla ShapelessRecipe#assemble uses its own empty field, so we override it
    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess access) {
        return output.get().copy();
    }

    @Override
    public boolean isSpecial() {
        return output.get().isEmpty();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NLibRecipeSerializers.SHAPELESS_TAG.get();
    }

    public static class Serializer implements RecipeSerializer<ShapelessTagRecipe> {
        @Override
        public ShapelessTagRecipe fromJson(ResourceLocation id, JsonObject json) {
            String group = GsonHelper.getAsString(json, "group", "");
            CraftingBookCategory category = CraftingBookCategory.CODEC.byName(
                    GsonHelper.getAsString(json, "category", null), CraftingBookCategory.MISC);

            NonNullList<Ingredient> ingredients = readIngredients(GsonHelper.getAsJsonArray(json, "ingredients"));
            if (ingredients.isEmpty()) {
                throw new JsonParseException("No ingredients for shapeless recipe");
            } else if (ingredients.size() > MAX_INGREDIENTS) {
                throw new JsonParseException("Too many ingredients for shapeless recipe, the max is " + MAX_INGREDIENTS);
            }

            JsonObject result = GsonHelper.getAsJsonObject(json, "result");
            String tag = GsonHelper.getAsString(result, "tag");
            int count = GsonHelper.getAsInt(result, "count", 1);
            return new ShapelessTagRecipe(id, group, category, ingredients, () -> NLibTagMapper.getStackForTag(tag, count));
        }

        @Override
        public ShapelessTagRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            String group = buffer.readUtf(32767);
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();

            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                ingredients.set(i, Ingredient.fromNetwork(buffer));
            }

            ItemStack output = buffer.readItem();
            return new ShapelessTagRecipe(id, group, category, ingredients, () -> output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapelessTagRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            buffer.writeEnum(recipe.category());
            buffer.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients()) {
                ingredient.toNetwork(buffer);
            }
            buffer.writeItemStack(recipe.output.get(), false);
        }

        private static NonNullList<Ingredient> readIngredients(JsonArray array) {
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int i = 0; i < array.size(); i++) {
                Ingredient ingredient = Ingredient.fromJson(array.get(i));
                if (!ingredient.isEmpty()) ingredients.add(ingredient);
            }
            return ingredients;
        }
    }
}