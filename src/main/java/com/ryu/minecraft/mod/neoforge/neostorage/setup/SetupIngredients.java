package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;
import com.ryu.minecraft.mod.neoforge.neostorage.crafting.EmptyStorageIngredient;

import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class SetupIngredients {
    
    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister
            .create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, NeoStorage.MODID);
    
    public static final DeferredHolder<IngredientType<?>, IngredientType<EmptyStorageIngredient>> EMPTY_STORAGE = SetupIngredients.INGREDIENT_TYPES
            .register("empty_storage", () -> new IngredientType<>(EmptyStorageIngredient.CODEC));
    
    private SetupIngredients() {
    }
    
}
