package com.ryu.minecraft.mod.neoforge.neostorage.inventory;

import java.util.List;
import java.util.stream.IntStream;

import com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities.AbstractStorageBlockEntity;
import com.ryu.minecraft.mod.neoforge.neostorage.client.gui.screens.inventory.StorageScreen;
import com.ryu.minecraft.mod.neoforge.neostorage.helpers.StorageHelper;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StorageMenuData;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.slots.UpgradeLevelSlot;
import com.ryu.minecraft.mod.neoforge.neostorage.item.UpgradeLevelItem;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StorageMenu extends AbstractContainerMenu {
    
    public class SlotContent extends Slot {
        
        private final int level;
        
        public SlotContent(Container pContainer, int pLevel, int pSlot, int pX, int pY) {
            super(pContainer, pSlot, pX, pY);
            this.level = pLevel;
        }
        
        @Override
        public boolean isActive() {
            return StorageMenu.this.getCurrentTab() == this.level;
        }
        
        @Override
        public boolean mayPlace(ItemStack pStack) {
            return (this.getContainerSlot() < StorageMenu.this.getUnlockedSlots())
                    && StorageMenu.this.isValidItem(pStack);
        }
        
    }
    
    public static final String MENU_NAME = "storage";
    public static final int NUMBER_DATA_CONTAINER = 2;
    public static final int NUMBER_UPGRADE_MAX_LEVEL = 3;
    public static final int NUMBER_SLOTS_BY_PAGE = StorageMenu.NUMBER_OF_ROWS * StorageMenu.COLUMNS_PER_ROW;
    public static final int NUMBER_SLOTS_CONTAINER = (StorageMenu.NUMBER_SLOTS_BY_PAGE
            * (StorageMenu.MAX_UPGRADE + StorageMenu.NUMBER_UPGRADE_MAX_LEVEL)) + 1;
    public static final int SLOT_UPGRADE = StorageMenu.NUMBER_SLOTS_CONTAINER - 1;
    
    private static final int MAX_UPGRADE = 4;
    private static final int NUMBER_OF_ROWS = 6;
    private static final int COLUMNS_PER_ROW = 9;
    private static final int CONTENT_SLOT_START_POS_X = 31;
    private static final int CONTENT_SLOT_START_POS_Y = 19;
    private static final int SIZE_SLOT = 18;
    
    private static StorageMenuData createClientData(RegistryFriendlyByteBuf pExtraData) {
        final TagKey<Item> filterTag = ItemTags.create(pExtraData.readResourceLocation());
        final List<TagKey<Item>> allowedTags = pExtraData.readList(buf -> ItemTags.create(buf.readResourceLocation()));
        return new StorageMenuData(new SimpleContainer(StorageMenu.NUMBER_SLOTS_CONTAINER),
                new SimpleContainerData(StorageMenu.NUMBER_DATA_CONTAINER), filterTag, allowedTags);
    }
    
    private static int getUpgradeLevelOf(ItemStack pStack) {
        return pStack.getItem() instanceof final UpgradeLevelItem upgrade ? upgrade.getUpgradeLevel() : 0;
    }
    
    private final StorageMenuData data;
    
    private int currentTab = 0;
    
    private int replacementUpgradeLevel = 0;
    
    public StorageMenu(int pContainerId, Inventory pPlayerInventory, RegistryFriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, StorageMenu.createClientData(pExtraData));
    }
    
    public StorageMenu(int pContainerId, Inventory pInventory, StorageMenuData menuData) {
        super(SetupMenus.STORAGE.get(), pContainerId);
        AbstractContainerMenu.checkContainerSize(menuData.getContainer(), StorageMenu.NUMBER_SLOTS_CONTAINER);
        AbstractContainerMenu.checkContainerDataCount(menuData.getData(), StorageMenu.NUMBER_DATA_CONTAINER);
        
        this.data = menuData;
        menuData.getContainer().startOpen(pInventory.player);
        
        for (int i = 0; i < (StorageMenu.MAX_UPGRADE + StorageMenu.NUMBER_UPGRADE_MAX_LEVEL); i++) {
            for (int j = 0; j < StorageMenu.NUMBER_OF_ROWS; ++j) {
                for (int k = 0; k < StorageMenu.COLUMNS_PER_ROW; ++k) {
                    final int indexContainer = k + (j * StorageMenu.COLUMNS_PER_ROW)
                            + (i * StorageMenu.COLUMNS_PER_ROW * StorageMenu.NUMBER_OF_ROWS);
                    final int posX = StorageMenu.CONTENT_SLOT_START_POS_X + (k * StorageMenu.SIZE_SLOT);
                    this.addSlot(new SlotContent(menuData.getContainer(), i, indexContainer, posX,
                            StorageMenu.CONTENT_SLOT_START_POS_Y + (j * StorageMenu.SIZE_SLOT)));
                }
            }
        }
        this.addSlot(new UpgradeLevelSlot(menuData.getContainer(), StorageMenu.SLOT_UPGRADE,
                StorageScreen.POS_UPGRADE_SLOT_LEFT + 1, StorageScreen.POS_UPGRADE_SLOT_TOP + 1,
                () -> this.canChangeUpgradeTo(this.replacementUpgradeLevel),
                stack -> this.canChangeUpgradeTo(StorageMenu.getUpgradeLevelOf(stack))));
        StorageHelper.addDefaultInventorySlots(pInventory, StorageMenu.CONTENT_SLOT_START_POS_X, 201, 143,
                this::addSlot);
        
        this.addDataSlots(this.data.getData());
    }
    
    /**
     * An upgrade can only be removed or replaced by a lower one while the tabs that would be locked are empty.
     */
    private boolean canChangeUpgradeTo(int pNewLevel) {
        if (pNewLevel >= this.getUpgradeLevel()) {
            return true;
        }
        final int firstLockedSlot = (this.getLevelSlot() + pNewLevel) * StorageMenu.NUMBER_SLOTS_BY_PAGE;
        return IntStream.range(firstLockedSlot, StorageMenu.SLOT_UPGRADE)
                .allMatch(slot -> this.data.getContainer().getItem(slot).isEmpty());
    }
    
    @Override
    public void clicked(int pSlotId, int pButton, ClickType pClickType, Player pPlayer) {
        ItemStack replacement = ItemStack.EMPTY;
        if (pSlotId == StorageMenu.SLOT_UPGRADE) {
            if (pClickType == ClickType.PICKUP) {
                replacement = this.getCarried();
            } else if ((pClickType == ClickType.SWAP)
                    && (((pButton >= 0) && (pButton < 9)) || (pButton == Inventory.SLOT_OFFHAND))) {
                replacement = pPlayer.getInventory().getItem(pButton);
            }
        }
        this.replacementUpgradeLevel = StorageMenu.getUpgradeLevelOf(replacement);
        try {
            super.clicked(pSlotId, pButton, pClickType, pPlayer);
        } finally {
            this.replacementUpgradeLevel = 0;
        }
    }
    
    public Container getContainer() {
        return this.data.getContainer();
    }
    
    public int getCurrentTab() {
        return Math.clamp(this.currentTab, 0, (this.getLevelSlot() + this.getUpgradeLevel()) - 1);
    }
    
    public int getLevelSlot() {
        return this.data.getLevelSlots();
    }
    
    private int getUnlockedSlots() {
        return (this.getLevelSlot() + this.getUpgradeLevel()) * StorageMenu.NUMBER_SLOTS_BY_PAGE;
    }
    
    public int getUpgradeLevel() {
        return this.data.getUpgradeLevel();
    }
    
    protected boolean isValidItem(ItemStack pStack) {
        final Container container = this.data.getContainer();
        final List<TagKey<Item>> currentTags = container instanceof final AbstractStorageBlockEntity be
                ? be.getCurrentTagKeys()
                : AbstractStorageBlockEntity.findTagKeys(container, this.data.getAllowedTags());
        return AbstractStorageBlockEntity.matchesFilter(currentTags, pStack, this.data.getFilterTag(),
                this.getLevelSlot());
    }
    
    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        final Slot slot = this.slots.get(pIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        
        final ItemStack itemstack1 = slot.getItem();
        final ItemStack itemstack = itemstack1.copy();
        if (pIndex < StorageMenu.NUMBER_SLOTS_CONTAINER) {
            if (!this.moveItemStackTo(itemstack1, StorageMenu.NUMBER_SLOTS_CONTAINER, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!(this.moveItemStackTo(itemstack1, 0, this.getUnlockedSlots(), false) || this.moveItemStackTo(
                    itemstack1, StorageMenu.NUMBER_SLOTS_CONTAINER - 1, StorageMenu.NUMBER_SLOTS_CONTAINER, false))) {
                return ItemStack.EMPTY;
            }
        }
        
        if (itemstack1.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        
        return itemstack;
    }
    
    @Override
    public void removed(Player pPlayer) {
        super.removed(pPlayer);
        this.data.getContainer().stopOpen(pPlayer);
    }
    
    public void setCurrentTab(int pCurrentTab) {
        this.currentTab = pCurrentTab;
    }
    
    @Override
    public boolean stillValid(Player pPlayer) {
        return this.data.getContainer().stillValid(pPlayer);
    }
    
}
