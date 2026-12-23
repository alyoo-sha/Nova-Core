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

// Фигурный рецепт: результат получает NBT предмета из слота transfer_slot
// Shaped recipe: the result gets the NBT of the item in transfer_slot
public class ShapedTransferNBTRecipe extends ShapedRecipe {
    private final ItemStack result;
    private final int transferSlot;

    public ShapedTransferNBTRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                                   NonNullList<Ingredient> inputs, ItemStack result, boolean showNotification, int transferSlot) {
        super(id, group, category, width, height, inputs, result, showNotification);
        this.result = result;
        this.transferSlot = transferSlot;
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess access) {
        CompoundTag tag = inventory.getItem(transferSlot).getTag();
        ItemStack assembled = getResultItem(access).copy();
        if (tag != null) assembled.setTag(tag.copy());
        return assembled;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NLibRecipeSerializers.SHAPED_TRANSFER_NBT.get();
    }

    public static class Serializer implements RecipeSerializer<ShapedTransferNBTRecipe> {
        @Override
        public ShapedTransferNBTRecipe fromJson(ResourceLocation id, JsonObject json) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readJson(json);
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            boolean show = ShapedRecipeIO.readShowNotification(json);
            int transferSlot = GsonHelper.getAsInt(json, "transfer_slot");
            return new ShapedTransferNBTRecipe(id, head.group(), head.category(), head.width(), head.height(),
                    head.ingredients(), result, show, transferSlot);
        }

        @Override
        public ShapedTransferNBTRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipeIO.Head head = ShapedRecipeIO.readNetwork(buffer);
            ItemStack result = buffer.readItem();
            boolean show = buffer.readBoolean();
            int transferSlot = buffer.readVarInt();
            return new ShapedTransferNBTRecipe(id, head.group(), head.category(), head.width(), head.height(),
                    head.ingredients(), result, show, transferSlot);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ShapedTransferNBTRecipe recipe) {
            ShapedRecipeIO.writeNetwork(buffer, recipe);
            buffer.writeItem(recipe.result);
            buffer.writeBoolean(recipe.showNotification());
            buffer.writeVarInt(recipe.transferSlot);
        }
    }
}