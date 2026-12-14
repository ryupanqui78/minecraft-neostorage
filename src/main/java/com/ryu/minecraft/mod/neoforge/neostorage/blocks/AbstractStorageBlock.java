package com.ryu.minecraft.mod.neoforge.neostorage.blocks;

import com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities.AbstractStorageBlockEntity;
import com.ryu.minecraft.mod.neoforge.neostorage.enums.StorageType;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public abstract class AbstractStorageBlock extends BaseEntityBlock {
    
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty LEVEL = IntegerProperty.create("visual_slot", 1, 4);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    
    protected AbstractStorageBlock(StorageType pStorageType, Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AbstractStorageBlock.FACING, Direction.NORTH)
                .setValue(AbstractStorageBlock.OPEN, Boolean.valueOf(false))
                .setValue(AbstractStorageBlock.LEVEL, pStorageType.getValue()));
    }
    
    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(AbstractStorageBlock.FACING, AbstractStorageBlock.OPEN, AbstractStorageBlock.LEVEL);
    }
    
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(AbstractStorageBlock.FACING,
                context.getHorizontalDirection().getOpposite());
    }
    
    /**
     * Mining with silk touch keeps the content in the dropped item. The loot table builds that item; in creative mode there is no loot, so it is dropped here.
     */
    @Override
    public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
        if (!pLevel.isClientSide()
                && (pLevel.getBlockEntity(pPos) instanceof final AbstractStorageBlockEntity storage)) {
            final boolean keepContents = !storage.isEmpty()
                    && EnchantmentHelper.hasTag(pPlayer.getMainHandItem(), SetupTags.PREVENTS_DROP_CONTENT_WHEN_MINING)
                    && (pPlayer.isCreative() || pState.canHarvestBlock(pLevel, pPos, pPlayer));
            storage.setKeepContents(keepContents);
            if (keepContents && pPlayer.isCreative()) {
                final ItemStack stack = new ItemStack(this);
                stack.applyComponents(storage.collectComponents());
                Block.popResource(pLevel, pPos, stack);
            }
        }
        return super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
    }
    
    /** Clicks on a front slot store or take items. Anything else opens the storage screen. */
    @Override
    protected InteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult) {
        if ((pState.getValue(AbstractStorageBlock.FACING) == pHitResult.getDirection())
                && (pLevel.getBlockEntity(pPos) instanceof final AbstractStorageBlockEntity storage)) {
            final InteractionResult result = storage.useFront(pStack, pPlayer, pHand, pHitResult);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return super.useItemOn(pStack, pState, pLevel, pPos, pPlayer, pHand, pHitResult);
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHitResult) {
        if (pLevel.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            this.validateAndOpenMenu(pLevel.getBlockEntity(pPos), pPlayer);
            return InteractionResult.CONSUME;
        }
    }
    
    protected abstract void validateAndOpenMenu(BlockEntity pBlockEntity, Player pPlayer);
    
}
