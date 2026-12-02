package org.mod.nova_core.ui.minecraft.container.interaction;

import net.minecraft.world.item.ItemStack;

// Что показать в слоте во время жеста: предмет, сколько в него ляжет и лежит ли в слоте уже что-то
// What to show in a slot during a gesture: the item, how many will go into it, and whether the slot already holds something
public record SlotPreview(int slotId, ItemStack stack, int added, boolean slotHasItem) {}