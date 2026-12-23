package org.mod.nova_core.nlib.crafting.conditions;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.util.NLibFeatureFlags;

// Условие рецепта: {"type": "nova_core:feature_flag", "flag": "mymod:armor"}
// Recipe condition: {"type": "nova_core:feature_flag", "flag": "mymod:armor"}
public record FeatureFlagCondition(ResourceLocation flag) implements ICondition {
    private static final ResourceLocation ID = Nova_core.makeId("feature_flag");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        return NLibFeatureFlags.isEnabled(flag);
    }

    public static class Serializer implements IConditionSerializer<FeatureFlagCondition> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, FeatureFlagCondition value) {
            json.addProperty("flag", value.flag.toString());
        }

        @Override
        public FeatureFlagCondition read(JsonObject json) {
            return new FeatureFlagCondition(Nova_core.parse(GsonHelper.getAsString(json, "flag")));
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}