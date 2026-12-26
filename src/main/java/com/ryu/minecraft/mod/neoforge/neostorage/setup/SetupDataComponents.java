package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StoredContents;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SetupDataComponents {
    
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, NeoStorage.MODID);
    
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<StoredContents>> STORED_CONTENTS = SetupDataComponents.DATA_COMPONENTS
            .registerComponentType("stored_contents", builder -> builder.persistent(StoredContents.CODEC)
                    .networkSynchronized(StoredContents.STREAM_CODEC));
    
    private SetupDataComponents() {
    }
    
}
