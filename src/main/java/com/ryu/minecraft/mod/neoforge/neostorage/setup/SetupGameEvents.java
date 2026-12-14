package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import java.util.LinkedHashMap;
import java.util.Map;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.AbstractStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities.AbstractStorageBlockEntity;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.StorageMenu;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StoredContents;
import com.ryu.minecraft.mod.neoforge.neostorage.item.UpgradeLevelItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = NeoStorage.MODID)
public class SetupGameEvents {
    
    private static final int TOOLTIP_MAX_ITEMS = 5;
    private static final int COLOR_LOW = 0x3FB53F;
    private static final int COLOR_MEDIUM = 0xD4C020;
    private static final int COLOR_HIGH = 0xD43F3F;
    private static final double THRESHOLD_MEDIUM = 0.6;
    private static final double THRESHOLD_HIGH = 0.85;
    
    private static int colorFor(double pRatio) {
        if (pRatio > SetupGameEvents.THRESHOLD_HIGH) {
            return SetupGameEvents.COLOR_HIGH;
        }
        return pRatio > SetupGameEvents.THRESHOLD_MEDIUM ? SetupGameEvents.COLOR_MEDIUM : SetupGameEvents.COLOR_LOW;
    }
    
    /** Shows what a storage item mined with silk touch holds. */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent pEvent) {
        final ItemStack stack = pEvent.getItemStack();
        final StoredContents contents = stack.get(SetupDataComponents.STORED_CONTENTS);
        if ((contents == null) || !(stack.getItem() instanceof final BlockItem blockItem)
                || !(blockItem.getBlock() instanceof AbstractStorageBlock)) {
            return;
        }
        int upgradeLevel = 0;
        int filled = 0;
        final Map<Item, Integer> counts = new LinkedHashMap<>();
        for (final ItemStack stored : contents.items()) {
            if (stored.getItem() instanceof final UpgradeLevelItem upgrade) {
                upgradeLevel = upgrade.getUpgradeLevel();
            } else if (!stored.isEmpty()) {
                filled += stored.getCount();
                counts.merge(stored.getItem(), stored.getCount(), Integer::sum);
            }
        }
        final int max = (blockItem.getBlock().defaultBlockState().getValue(AbstractStorageBlock.LEVEL) + upgradeLevel)
                * StorageMenu.NUMBER_SLOTS_BY_PAGE;
        final double ratio = Math.min(1.0, (double) filled / max);
        
        pEvent.getToolTip()
                .add(Component
                        .translatable("container.storage.capacity.header",
                                filled + " / " + max + " (" + Math.round(ratio * 100) + "%)")
                        .withStyle(Style.EMPTY.withColor(SetupGameEvents.colorFor(ratio))));
        counts.entrySet().stream().sorted(Map.Entry.<Item, Integer> comparingByValue().reversed())
                .limit(SetupGameEvents.TOOLTIP_MAX_ITEMS)
                .forEach(entry -> pEvent.getToolTip()
                        .add(Component
                                .translatable("container.storage.capacity.slot",
                                        new ItemStack(entry.getKey()).getHoverName(), entry.getValue())
                                .withStyle(ChatFormatting.GRAY)));
        final int remaining = counts.size() - SetupGameEvents.TOOLTIP_MAX_ITEMS;
        if (remaining > 0) {
            pEvent.getToolTip().add(Component.translatable("container.storage.capacity.more", remaining)
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }
    
    /**
     * A sneaking player holding an item does not interact with blocks, so the shift click on the front of a storage has to be handled here.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock pEvent) {
        final Player player = pEvent.getEntity();
        if (!player.isShiftKeyDown() || player.isSpectator() || pEvent.getUseBlock().isFalse()
                || (pEvent.getHand() != InteractionHand.MAIN_HAND)) {
            return;
        }
        final BlockState state = pEvent.getLevel().getBlockState(pEvent.getPos());
        if ((pEvent.getLevel().getBlockEntity(pEvent.getPos()) instanceof final AbstractStorageBlockEntity storage)
                && (state.getValue(AbstractStorageBlock.FACING) == pEvent.getFace())) {
            final InteractionResult result = storage.useFront(pEvent.getItemStack(), player, pEvent.getHand(),
                    pEvent.getHitVec());
            if (result != InteractionResult.PASS) {
                pEvent.setCancellationResult(result);
                pEvent.setCanceled(true);
            }
        }
    }
    
    private SetupGameEvents() {
    }
    
}
