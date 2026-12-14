package com.ryu.minecraft.mod.neoforge.neostorage.inventory.data;

import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * Content of a storage kept on its item. Vanilla's container component cannot be used because it is limited to 256 slots.
 */
public record StoredContents(List<ItemStack> items) {
    
    public static final Codec<StoredContents> CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(StoredContents::new,
            StoredContents::items);
    public static final StreamCodec<RegistryFriendlyByteBuf, StoredContents> STREAM_CODEC = ItemStack.OPTIONAL_LIST_STREAM_CODEC
            .map(StoredContents::new, StoredContents::items);
    
    @Override
    public boolean equals(Object pOther) {
        return (this == pOther) || ((pOther instanceof final StoredContents contents)
                && ItemStack.listMatches(this.items, contents.items));
    }
    
    @Override
    public int hashCode() {
        return ItemStack.hashStackList(this.items);
    }
    
}
