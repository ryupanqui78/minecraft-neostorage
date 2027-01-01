package com.ryu.minecraft.mod.neoforge.neostorage.helpers;

import java.util.List;
import java.util.function.Predicate;

import com.ryu.minecraft.mod.neoforge.neostorage.inventory.SpecialItemStackWithSlot;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public class SpecialContainerHelper {
    
    public static final String TAG_ITEMS = "Items";
    
    /**
     * Clears items from the inventory matching a predicate.
     * 
     * @return The amount of items cleared
     *
     * @param maxItems
     *            The maximum amount of items to be cleared. A negative value means unlimited and 0 means count how many items are found that could be cleared.
     */
    public static int clearOrCountMatchingItems(Container container, Predicate<ItemStack> itemPredicate, int maxItems, boolean simulate) {
        int i = 0;
        
        for (int j = 0; j < container.getContainerSize(); j++) {
            final ItemStack itemstack = container.getItem(j);
            final int k = SpecialContainerHelper.clearOrCountMatchingItems(itemstack, itemPredicate, maxItems - i,
                    simulate);
            if ((k > 0) && !simulate && itemstack.isEmpty()) {
                container.setItem(j, ItemStack.EMPTY);
            }
            
            i += k;
        }
        
        return i;
    }
    
    public static int clearOrCountMatchingItems(ItemStack stack, Predicate<ItemStack> itemPredicate, int maxItems, boolean simulate) {
        if (stack.isEmpty() || !itemPredicate.test(stack)) {
            return 0;
        } else if (simulate) {
            return stack.getCount();
        } else {
            final int i = maxItems < 0 ? stack.getCount() : Math.min(maxItems, stack.getCount());
            stack.shrink(i);
            return i;
        }
    }
    
    public static void loadAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (final Tag entry : tag.getListOrEmpty(SpecialContainerHelper.TAG_ITEMS)) {
            SpecialItemStackWithSlot.CODEC.parse(ops, entry).result().ifPresent(itemstackwithslot -> {
                if (itemstackwithslot.isValidInContainer(items.size())) {
                    items.set(itemstackwithslot.slot(), itemstackwithslot.stack());
                }
            });
        }
    }
    
    public static ItemStack removeItem(List<ItemStack> stacks, int index, int amount) {
        return (index >= 0) && (index < stacks.size()) && !stacks.get(index).isEmpty() && (amount > 0)
                ? stacks.get(index).split(amount)
                : ItemStack.EMPTY;
    }
    
    public static void saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        SpecialContainerHelper.saveAllItems(tag, items, registries, true);
    }
    
    public static void saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries, boolean allowEmpty) {
        final RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        final ListTag list = new ListTag();
        
        for (int i = 0; i < items.size(); i++) {
            final ItemStack itemstack = items.get(i);
            if (!itemstack.isEmpty()) {
                SpecialItemStackWithSlot.CODEC.encodeStart(ops, new SpecialItemStackWithSlot(i, itemstack)).result()
                        .ifPresent(list::add);
            }
        }
        
        if (!list.isEmpty() || allowEmpty) {
            tag.put(SpecialContainerHelper.TAG_ITEMS, list);
        }
    }
    
    public static ItemStack takeItem(List<ItemStack> stacks, int index) {
        return (index >= 0) && (index < stacks.size()) ? stacks.set(index, ItemStack.EMPTY) : ItemStack.EMPTY;
    }
    
    private SpecialContainerHelper() {
    }
    
}
