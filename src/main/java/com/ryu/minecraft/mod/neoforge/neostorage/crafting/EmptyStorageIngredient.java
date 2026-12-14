package com.ryu.minecraft.mod.neoforge.neostorage.crafting;

import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StoredContents;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupDataComponents;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupIngredients;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;

/**
 * A storage item without stored content, so crafting cannot destroy what a silk touched storage holds.
 */
public record EmptyStorageIngredient(Holder<Item> item) implements ICustomIngredient {
    
    public static final MapCodec<EmptyStorageIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(EmptyStorageIngredient::item))
            .apply(instance, EmptyStorageIngredient::new));
    
    @Override
    public boolean test(ItemStack pStack) {
        final StoredContents contents = pStack.get(SetupDataComponents.STORED_CONTENTS);
        return pStack.is(this.item) && ((contents == null) || contents.items().stream().allMatch(ItemStack::isEmpty));
    }
    
    @Override
    public Stream<Holder<Item>> items() {
        return Stream.of(this.item);
    }
    
    @Override
    public boolean isSimple() {
        return false;
    }
    
    @Override
    public IngredientType<?> getType() {
        return SetupIngredients.EMPTY_STORAGE.get();
    }
    
}
