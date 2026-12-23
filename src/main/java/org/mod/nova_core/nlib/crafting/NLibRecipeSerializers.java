package org.mod.nova_core.nlib.crafting;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.crafting.conditions.FeatureFlagCondition;
import org.mod.nova_core.nlib.crafting.recipe.ShapedNoMirrorRecipe;
import org.mod.nova_core.nlib.crafting.recipe.ShapedTagRecipe;
import org.mod.nova_core.nlib.crafting.recipe.ShapedTransferDamageRecipe;
import org.mod.nova_core.nlib.crafting.recipe.ShapedTransferNBTRecipe;
import org.mod.nova_core.nlib.crafting.recipe.ShapelessTagRecipe;

// Типы рецептов и условие NLib / NLib recipe types and condition
public final class NLibRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Nova_core.MOD_ID);

    public static final RegistryObject<RecipeSerializer<?>> SHAPED_NO_MIRROR =
            REGISTRY.register("shaped_no_mirror", ShapedNoMirrorRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<?>> SHAPED_TRANSFER_DAMAGE =
            REGISTRY.register("shaped_transfer_damage", ShapedTransferDamageRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<?>> SHAPED_TRANSFER_NBT =
            REGISTRY.register("shaped_transfer_nbt", ShapedTransferNBTRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<?>> SHAPED_TAG =
            REGISTRY.register("shaped_tag", ShapedTagRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<?>> SHAPELESS_TAG =
            REGISTRY.register("shapeless_tag", ShapelessTagRecipe.Serializer::new);

    private NLibRecipeSerializers() {}

    public static void register(IEventBus modEventBus) {
        REGISTRY.register(modEventBus);
        modEventBus.addListener(NLibRecipeSerializers::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.RECIPE_SERIALIZERS,
                helper -> CraftingHelper.register(FeatureFlagCondition.Serializer.INSTANCE));
    }
}