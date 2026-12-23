package org.mod.nova_core.nlib.mixin;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.mod.nova_core.nlib.crafting.NLibRecipeLoading;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// После загрузки рецептов даёт слушателям NLibRecipeLoadingEvent добавить свои и пересобирает карты менеджера
// After recipes load, lets NLibRecipeLoadingEvent listeners add theirs and rebuilds the manager's maps
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow
    @Mutable
    private Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> recipes;

    @Shadow
    @Mutable
    private Map<ResourceLocation, Recipe<?>> byName;

    @Inject(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("TAIL")
    )
    private void nlib$onApply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager,
                              ProfilerFiller profiler, CallbackInfo ci) {
        List<Recipe<?>> extra = NLibRecipeLoading.collect((RecipeManager) (Object) this);
        if (extra.isEmpty()) return;

        // Исходные карты неизменяемые, поэтому копируем с сохранением порядка
        // The original maps are immutable, so copy them preserving order
        Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> newRecipes = new LinkedHashMap<>();
        for (Map.Entry<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> entry : recipes.entrySet()) {
            newRecipes.put(entry.getKey(), new LinkedHashMap<>(entry.getValue()));
        }
        Map<ResourceLocation, Recipe<?>> newByName = new LinkedHashMap<>(byName);

        for (Recipe<?> recipe : extra) {
            newRecipes.computeIfAbsent(recipe.getType(), type -> new LinkedHashMap<>()).put(recipe.getId(), recipe);
            newByName.put(recipe.getId(), recipe);
        }

        this.recipes = newRecipes;
        this.byName = newByName;
    }
}