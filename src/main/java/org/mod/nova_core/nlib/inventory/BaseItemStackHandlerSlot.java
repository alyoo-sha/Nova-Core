package org.mod.nova_core.nlib.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

// Слот меню для BaseItemStackHandler: игрок обходит запреты внешней выемки (container = true)
// Menu slot for BaseItemStackHandler: the player bypasses the external extraction restrictions (container = true)
public class BaseItemStackHandlerSlot extends SlotItemHandler {
    private final BaseItemStackHandler inventory;

    public BaseItemStackHandlerSlot(BaseItemStackHandler inventory, int index, int x, int y) {
        super(inventory, index, x, y);
        this.inventory = inventory;
    }

    @Override
    public boolean mayPickup(Player player) {
        return !inventory.extractItem(getContainerSlot(), 1, true, true).isEmpty();
    }

    @Override
    public ItemStack remove(int amount) {
        return inventory.extractItem(getContainerSlot(), amount, false, true);
    }
}