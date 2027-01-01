package com.ryu.minecraft.mod.neoforge.neostorage.inventory.slots;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import com.ryu.minecraft.mod.neoforge.neostorage.item.UpgradeLevelItem;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class UpgradeLevelSlot extends Slot {
    
    private final BooleanSupplier canPickup;
    private final Predicate<ItemStack> canPlace;
    
    public UpgradeLevelSlot(Container pContainer, int pSlot, int pX, int pY, BooleanSupplier pCanPickup, Predicate<ItemStack> pCanPlace) {
        super(pContainer, pSlot, pX, pY);
        this.canPickup = pCanPickup;
        this.canPlace = pCanPlace;
    }
    
    @Override
    public int getMaxStackSize() {
        return 1;
    }
    
    @Override
    public boolean mayPickup(Player pPlayer) {
        return this.canPickup.getAsBoolean();
    }
    
    @Override
    public boolean mayPlace(ItemStack pStack) {
        return (pStack.getItem() instanceof UpgradeLevelItem) && this.canPlace.test(pStack);
    }
    
}
