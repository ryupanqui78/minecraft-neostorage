package com.ryu.minecraft.mod.neoforge.neostorage.blocks;

import java.util.function.BiFunction;

import com.mojang.serialization.MapCodec;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities.AbstractStorageBlockEntity;
import com.ryu.minecraft.mod.neoforge.neostorage.enums.StorageType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block shared by the armor, other, tool and weapon storages. Each variant only differs in the block entity it creates.
 */
public class SpecializedStorageBlock extends AbstractStorageBlock {
    
    public static final String ARMOR_NAME = "armorstorage";
    public static final String OTHER_NAME = "otherstorage";
    public static final String TOOL_NAME = "toolstorage";
    public static final String WEAPON_NAME = "weaponstorage";
    
    private final BiFunction<BlockPos, BlockState, BlockEntity> entityFactory;
    private final MapCodec<SpecializedStorageBlock> codec;
    
    public SpecializedStorageBlock(StorageType pStorageType, BiFunction<BlockPos, BlockState, BlockEntity> pEntityFactory, Properties pProperties) {
        super(pStorageType, pProperties);
        this.entityFactory = pEntityFactory;
        this.codec = BlockBehaviour
                .simpleCodec(properties -> new SpecializedStorageBlock(pStorageType, pEntityFactory, properties));
    }
    
    @Override
    protected MapCodec<SpecializedStorageBlock> codec() {
        return this.codec;
    }
    
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return this.entityFactory.apply(pPos, pState);
    }
    
    @Override
    protected void validateAndOpenMenu(BlockEntity pBlockEntity, Player pPlayer) {
        if (pBlockEntity instanceof final AbstractStorageBlockEntity storageBlockEntity) {
            pPlayer.openMenu(storageBlockEntity);
        }
    }
    
}
