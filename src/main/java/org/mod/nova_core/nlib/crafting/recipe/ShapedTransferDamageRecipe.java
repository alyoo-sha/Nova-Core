package org.mod.nova_core.nlib.crafting.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.mod.nova_core.nlib.crafting.NLibRecipeSerializers;

// Фигурный рецепт: результат наследует прочность (или весь NBT) первого повреждаемого предмета
// Shaped recipe: the result inherits the durability (or all NBT) of the first damageable item
public class ShapedTransferDamageRecipe extends ShapedRecipe {
    private final ItemStack result;
    private final boolean transferNBT;

    public ShapedTransferDamageRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                                      NonNullList<Ingredient> inputs, ItemStack result, boolean showNotification, boolean transferNBT) {
        super(id, group, category, width, height, inputs, result, showNotification);
        this.result = result;
        this.transferNBT = transferNBT;
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess access) {
        ItemStack damageable = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack slotStack = inventory.getItem(i);
            if (slotStack.isDamageableItem()) {
                damageable = slotStack;
                break;
            }
        }

        if (damageable.isEmpty()) return super.assemble(inventory, access);

        ItemStack assembled = getResultItem(access).copy();
        if (transferNBT) {
            CompoundTag tag = damageable.getTag();
            if (tag != null) assembled.setTag(tag.copy());
        } else {
            assembled.setDamageValue(damageable.getDamageValue());
        }
        return assembled;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NLibRecipeSerializers.SHAPED_TRANSFER_DAMAGE.get();
    }

    public static class Serializer implements RecipeSerializer<ShapedTransferDamageRecipe> {
        @Override
        public ShapedTransferDamageRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readJson(json);
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            boolean show = ShapedRecipeIO.readShowNotification(json);
            boolean transferNBT = GsonHelper.getAsBoolean(json, "transfer_nbt", false);
            return new ShapedTransferDamageRecipe(id, head.group(), head.category(), head.width(), head.height(),
                    head.ingredients(), result, show, transferNBT);
        }

        @Override
        public ShapedTransferDamageRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readNetwork(buffer);
            ItemStack result = buffer.readItem();
            boolean show = buffer.readBoolean();
            boolean transferNBT = buffer.readBoolean();
            return new ShapedTransferDamageRecipe(id, head.group(), head.category(), head.width(), head.height(),
                    head.ingredients(), result, show, transferNBT);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapedTransferDamageRecipe recipe) {
            ShapedRecipeIO.writeNetwork(buffer, recipe);
            buffer.writeItem(recipe.result);
            buffer.writeBoolean(recipe.showNotification());
            buffer.writeBoolean(recipe.transferNBT);
        }
    }
}