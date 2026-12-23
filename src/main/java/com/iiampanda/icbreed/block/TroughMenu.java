package com.iiampanda.icbreed.block;

import com.iiampanda.icbreed.traits.FoodTrough;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The six-slot Food Trough menu. Only food can go in. */
public class TroughMenu extends AbstractContainerMenu {
    private final Container trough;

    /** Client side. */
    public TroughMenu(int id, Inventory inv) {
        this(id, inv, new SimpleContainer(FoodTroughBlockEntity.SIZE));
    }

    public TroughMenu(int id, Inventory inv, Container trough) {
        super(ModBlocks.TROUGH_MENU, id);
        this.trough = trough;
        for (int i = 0; i < 6; i++) {
            this.addSlot(new Slot(trough, i, 8 + i * 18, 18, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return FoodTrough.isFoodItem(stack, inv.player.level());
                }
            });
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 49 + r * 18, Slot.Section.INVENTORY));
        }
        for (int c = 0; c < 9; c++) this.addSlot(new Slot(inv, c, 8 + c * 18, 107, Slot.Section.HOTBAR));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return result;
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < 6) {
            if (!this.moveItemStackTo(stack, 6, 42, true)) return ItemStack.EMPTY;
        } else if (FoodTrough.isFoodItem(stack, player.level())) {
            if (!this.moveItemStackTo(stack, 0, 6, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return trough.stillValid(player);
    }
}
