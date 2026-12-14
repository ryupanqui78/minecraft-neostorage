package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.AbstractStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.SpecializedStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.enums.StorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SetupBlocks {
    
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NeoStorage.MODID);
    
    public static final List<DeferredBlock<AbstractStorageBlock>> ARMOR_STORAGE = List
            .copyOf(SetupBlocks.registerStorageLevels(SpecializedStorageBlock.ARMOR_NAME, 3f,
                    (pos, state) -> SetupBlockEntity.ARMOR_STORAGE.get().create(pos, state)));
    public static final List<DeferredBlock<AbstractStorageBlock>> OTHER_STORAGE = List
            .copyOf(SetupBlocks.registerStorageLevels(SpecializedStorageBlock.OTHER_NAME, 2.5f,
                    (pos, state) -> SetupBlockEntity.OTHER_STORAGE.get().create(pos, state)));
    public static final List<DeferredBlock<AbstractStorageBlock>> TOOL_STORAGE = List
            .copyOf(SetupBlocks.registerStorageLevels(SpecializedStorageBlock.TOOL_NAME, 3f,
                    (pos, state) -> SetupBlockEntity.TOOL_STORAGE.get().create(pos, state)));
    public static final List<DeferredBlock<AbstractStorageBlock>> WEAPON_STORAGE = List
            .copyOf(SetupBlocks.registerStorageLevels(SpecializedStorageBlock.WEAPON_NAME, 3f,
                    (pos, state) -> SetupBlockEntity.WEAPON_STORAGE.get().create(pos, state)));
    
    private static List<DeferredBlock<AbstractStorageBlock>> registerStorageLevels(String pName, float pStrength, BiFunction<BlockPos, BlockState, BlockEntity> pEntityFactory) {
        final List<DeferredBlock<AbstractStorageBlock>> registerBlocks = new ArrayList<>();
        final Properties properties = BlockBehaviour.Properties.of().strength(pStrength).requiresCorrectToolForDrops();
        Stream.of(StorageType.values()).forEach(type -> {
            final String nameBlock = pName + type.getValue();
            final DeferredBlock<AbstractStorageBlock> registerBlock = SetupBlocks.BLOCKS.registerBlock(nameBlock,
                    p -> new SpecializedStorageBlock(type, pEntityFactory, p), properties);
            SetupItems.ITEMS.registerSimpleBlockItem(registerBlock);
            registerBlocks.add(registerBlock);
        });
        
        return registerBlocks;
    }
    
    private SetupBlocks() {
    }
    
}
