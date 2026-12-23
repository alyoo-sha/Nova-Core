package org.mod.nova_core.nlib.client;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mod.nova_core.Nova_core;
import org.mod.nova_core.nlib.iface.ICustomBow;

// Сужает поле зрения при натяжении кастомного лука (по мотивам Cucumber Library, © 2018 BlakeBr0, MIT)
// Narrows the FOV while drawing a custom bow (based on Cucumber Library, © 2018 BlakeBr0, MIT)
@Mod.EventBusSubscriber(modid = Nova_core.MOD_ID, value = Dist.CLIENT)
public final class NLibBowFovHandler {
    private NLibBowFovHandler() {}

    @SubscribeEvent
    public static void onFovModifier(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        ItemStack stack = player.getUseItem();
        if (stack.isEmpty()) return;

        if (stack.getItem() instanceof ICustomBow bow && bow.hasFOVChange()) {
            float draw = Mth.clamp((stack.getUseDuration() - player.getUseItemRemainingTicks())
                    * bow.getDrawSpeedMulti(stack) / 20.0F, 0.0F, 1.0F);
            event.setNewFovModifier(event.getNewFovModifier() - draw * draw * 0.15F);
        }
    }
}