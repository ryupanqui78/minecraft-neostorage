package com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.ryu.minecraft.mod.neoforge.neostorage.blocks.AbstractStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.helpers.SlotCalculationHelper;
import com.ryu.minecraft.mod.neoforge.neostorage.helpers.SpecialContainerHelper;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.StorageMenu;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.ItemStored;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StorageMenuData;
import com.ryu.minecraft.mod.neoforge.neostorage.inventory.data.StoredContents;
import com.ryu.minecraft.mod.neoforge.neostorage.item.UpgradeLevelItem;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupDataComponents;
import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;

public abstract class AbstractStorageBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
    
    private static final String TAG_LEVEL_SLOTS = "LevelSlots";
    private static final String TAG_UPGRADE_LEVEL = "UpgradeLevel";
    
    /**
     * Returns the allowed tags that the items in the container already occupy. The upgrade slot is not considered.
     */
    public static List<TagKey<Item>> findTagKeys(Container pContainer, List<TagKey<Item>> pAllowedTags) {
        final List<TagKey<Item>> listTags = new ArrayList<>();
        IntStream.range(0, StorageMenu.SLOT_UPGRADE).mapToObj(pContainer::getItem)
                .filter(stack -> !stack.isEmpty() && !(stack.getItem() instanceof UpgradeLevelItem))
                .map(ItemStack::getItem).distinct().forEach(item -> new ItemStack(item).getTags()
                        .filter(pAllowedTags::contains).filter(tag -> !listTags.contains(tag)).forEach(listTags::add));
        return listTags;
    }
    
    /**
     * Item filter shared by the block entity and the menu, so the client and the server agree.
     */
    public static boolean matchesFilter(List<TagKey<Item>> pCurrentTags, ItemStack pStack, TagKey<Item> pFilterTag, int pLevelSlots) {
        return pCurrentTags.stream().anyMatch(pStack::is)
                || ((pCurrentTags.size() < pLevelSlots) && pStack.is(pFilterTag));
    }
    
    protected final ContainerData dataAccess = new ContainerData() {
        
        @Override
        public int get(int pIndex) {
            if (pIndex == 0) {
                return AbstractStorageBlockEntity.this.levelSlots;
            } else if (pIndex == 1) {
                return AbstractStorageBlockEntity.this.upgradeLevel;
            }
            return 0;
        }
        
        @Override
        public int getCount() {
            return StorageMenu.NUMBER_DATA_CONTAINER;
        }
        
        @Override
        public void set(int pIndex, int pValue) {
            if (pIndex == 0) {
                AbstractStorageBlockEntity.this.levelSlots = pValue;
            } else if (pIndex == 1) {
                AbstractStorageBlockEntity.this.upgradeLevel = pValue;
            }
        }
        
    };
    
    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        
        @Override
        protected boolean isOwnContainer(Player pPlayer) {
            if (pPlayer.containerMenu instanceof final StorageMenu storageMenu) {
                final Container container = storageMenu.getContainer();
                return container == AbstractStorageBlockEntity.this;
            } else {
                return false;
            }
        }
        
        @Override
        protected void onClose(Level pLevel, BlockPos pPos, BlockState pState) {
            AbstractStorageBlockEntity.this.updateBlockState(pState, false);
        }
        
        @Override
        protected void onOpen(Level pLevel, BlockPos pPos, BlockState pState) {
            AbstractStorageBlockEntity.this.updateBlockState(pState, true);
        }
        
        @Override
        protected void openerCountChanged(Level pLevel, BlockPos pPos, BlockState pState, int pCount, int pOpenCount) {
            // Nothing
        }
    };
    
    private final TagKey<Item> filterTag;
    
    protected NonNullList<ItemStack> items = NonNullList.withSize(StorageMenu.NUMBER_SLOTS_CONTAINER, ItemStack.EMPTY);
    
    private int levelSlots;
    private int upgradeLevel;
    
    /** Cleared on every inventory change. Hoppers query the filter once per slot, so it cannot be recomputed each time. */
    private List<TagKey<Item>> cachedTagKeys;
    /* The renderer asks for these on every frame. */
    private List<ItemStored> cachedItemsStored;
    private long cachedFilledSlots = -1;
    private int[] unlockedSlots = new int[0];
    
    /** Set while the block is mined with silk touch, so the content stays for the dropped item. */
    private boolean keepContents;
    
    protected AbstractStorageBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, TagKey<Item> pFilterTag) {
        super(pType, pPos, pBlockState);
        this.filterTag = pFilterTag;
        this.levelSlots = pBlockState.getValue(AbstractStorageBlock.LEVEL);
    }
    
    @Override
    protected void applyImplicitComponents(DataComponentGetter pComponentGetter) {
        // Restores the name and the lock, and empties the items before they are filled below
        super.applyImplicitComponents(pComponentGetter);
        final StoredContents contents = pComponentGetter.get(SetupDataComponents.STORED_CONTENTS);
        if (contents == null) {
            return;
        }
        for (int slot = 0; slot < Math.min(this.items.size(), contents.items().size()); slot++) {
            this.items.set(slot, contents.items().get(slot).copy());
        }
        this.upgradeLevel = this.items.get(StorageMenu.SLOT_UPGRADE).getItem() instanceof final UpgradeLevelItem upgrade
                ? upgrade.getUpgradeLevel()
                : 0;
        this.invalidateCaches();
    }
    
    @Override
    public boolean canPlaceItem(int pSlot, ItemStack pStack) {
        return this.isUnlockedSlot(pSlot) && AbstractStorageBlockEntity.matchesFilter(this.getCachedTagKeys(), pStack,
                this.filterTag, this.getLevelSlots());
    }
    
    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return this.canPlaceItem(pIndex, pStack);
    }
    
    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return this.isUnlockedSlot(pIndex);
    }
    
    @Override
    public void clearContent() {
        this.getItems().clear();
        this.invalidateCaches();
    }
    
    /*
     * The component methods do not call super: the vanilla container component fails above 256 slots.
     */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder pComponents) {
        if (this.getCustomName() != null) {
            pComponents.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        }
        if (!this.isEmpty()) {
            pComponents.set(SetupDataComponents.STORED_CONTENTS,
                    new StoredContents(this.items.stream().map(ItemStack::copy).toList()));
        }
    }
    
    @Override
    protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
        return new StorageMenu(pContainerId, pInventory,
                new StorageMenuData(this, this.dataAccess, this.filterTag, this.getAvailablesTagKey()));
    }
    
    private List<ItemStored> findItemsStoredByCount() {
        final List<TagKey<Item>> currentTagKeys = this.getCurrentTagKeys();
        final Map<Item, Long> sortedItems = this.getStoredItem()
                .collect(Collectors.groupingBy(ItemStack::getItem, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream().sorted(Map.Entry.<Item, Long> comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
        
        final List<ItemStored> listItemStored = new LinkedList<>();
        for (final Entry<Item, Long> entry : sortedItems.entrySet()) {
            for (final TagKey<Item> currentTag : currentTagKeys) {
                final ItemStack itemStack = new ItemStack(entry.getKey());
                if (itemStack.is(currentTag)) {
                    listItemStored.add(new ItemStored(itemStack, entry.getValue(), currentTag));
                    currentTagKeys.remove(currentTag);
                    break;
                }
            }
        }
        
        sortedItems.entrySet().forEach(entry -> {
            if (listItemStored.stream().noneMatch(item -> item.getItemStack().is(entry.getKey()))) {
                final ItemStack itemStack = new ItemStack(entry.getKey());
                for (int i = 0; i < listItemStored.size(); i++) {
                    final ItemStored itemStored = listItemStored.get(i);
                    if (itemStack.is(itemStored.getTagItem())) {
                        itemStored.addCount(entry.getValue());
                        break;
                    }
                }
            }
        });
        return listItemStored;
    }
    
    public abstract List<TagKey<Item>> getAvailablesTagKey();
    
    private List<TagKey<Item>> getCachedTagKeys() {
        if (this.cachedTagKeys == null) {
            this.cachedTagKeys = AbstractStorageBlockEntity.findTagKeys(this, this.getAvailablesTagKey());
        }
        return this.cachedTagKeys;
    }
    
    @Override
    public int getContainerSize() {
        return this.items.size();
    }
    
    /** Returns a copy that the caller may modify. */
    public List<TagKey<Item>> getCurrentTagKeys() {
        return new ArrayList<>(this.getCachedTagKeys());
    }
    
    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    public List<ItemStored> getItemsStoredByCount() {
        if (this.cachedItemsStored == null) {
            this.cachedItemsStored = List.copyOf(this.findItemsStoredByCount());
        }
        return this.cachedItemsStored;
    }
    
    public int getLevelSlots() {
        return this.levelSlots;
    }
    
    public long getNumberFilledSlots() {
        if (this.cachedFilledSlots < 0) {
            this.cachedFilledSlots = this.items.stream()
                    .filter(stack -> !stack.isEmpty() && !stack.is(SetupTags.UPGRADES)).count();
        }
        return this.cachedFilledSlots;
    }
    
    public int getNumberTotalSlots() {
        return (this.getLevelSlots() + this.getUpgradeLevel()) * StorageMenu.NUMBER_SLOTS_BY_PAGE;
    }
    
    /** Automation only reaches the unlocked slots, never the locked tabs or the upgrade slot. */
    @Override
    public int[] getSlotsForFace(Direction pSide) {
        if (this.unlockedSlots.length != this.getNumberTotalSlots()) {
            this.unlockedSlots = IntStream.range(0, this.getNumberTotalSlots()).toArray();
        }
        return this.unlockedSlots;
    }
    
    private Stream<ItemStack> getStoredItem() {
        return this.items.stream()
                .filter(itemStack -> !itemStack.isEmpty() && !(itemStack.getItem() instanceof UpgradeLevelItem));
    }
    
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(Provider pRegistries) {
        return this.saveWithoutMetadata(pRegistries);
    }
    
    public int getUpgradeLevel() {
        return this.upgradeLevel;
    }
    
    private void invalidateCaches() {
        this.cachedTagKeys = null;
        this.cachedItemsStored = null;
        this.cachedFilledSlots = -1;
    }
    
    public boolean isUnlockedSlot(int pSlot) {
        return (pSlot >= 0) && (pSlot < this.getNumberTotalSlots());
    }
    
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.invalidateCaches();
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(input)) {
            SpecialContainerHelper.loadAllItems(input, this.items);
            this.levelSlots = input.getByteOr(AbstractStorageBlockEntity.TAG_LEVEL_SLOTS, (byte) 0);
            this.upgradeLevel = input.getByteOr(AbstractStorageBlockEntity.TAG_UPGRADE_LEVEL, (byte) 0);
        }
    }
    
    @Override
    public void preRemoveSideEffects(BlockPos pPos, BlockState pState) {
        if (!this.keepContents) {
            super.preRemoveSideEffects(pPos, pState);
        }
    }
    
    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        this.invalidateCaches();
        return super.removeItemNoUpdate(pSlot);
    }
    
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            SpecialContainerHelper.saveAllItems(output, this.items);
            output.putByte(AbstractStorageBlockEntity.TAG_LEVEL_SLOTS, (byte) this.levelSlots);
            output.putByte(AbstractStorageBlockEntity.TAG_UPGRADE_LEVEL, (byte) this.upgradeLevel);
        }
    }
    
    /** Also keeps the block face of the clients up to date when hoppers change the content. */
    @Override
    public void setChanged() {
        this.invalidateCaches();
        super.setChanged();
        if ((this.level != null) && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }
    
    @Override
    public void setItem(int index, ItemStack stack) {
        super.setItem(index, stack);
        if (index == StorageMenu.SLOT_UPGRADE) {
            if (stack.getItem() instanceof final UpgradeLevelItem upgradeLevelItem) {
                this.upgradeLevel = upgradeLevelItem.getUpgradeLevel();
            } else {
                this.upgradeLevel = 0;
            }
        }
    }
    
    @Override
    protected void setItems(NonNullList<ItemStack> pItemStacks) {
        this.items = pItemStacks;
    }
    
    public void setKeepContents(boolean pKeepContents) {
        this.keepContents = pKeepContents;
    }
    
    @Override
    public void startOpen(Player pPlayer) {
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.incrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
            this.levelSlots = this.getBlockState().getValue(AbstractStorageBlock.LEVEL);
            this.setChanged();
        }
    }
    
    @Override
    public boolean stillValid(Player pPlayer) {
        return Container.stillValidBlockEntity(this, pPlayer);
    }
    
    @Override
    public void stopOpen(Player pPlayer) {
        if (!this.remove && !pPlayer.isSpectator()) {
            this.openersCounter.decrementOpeners(pPlayer, this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
        if (!this.level.isClientSide()) {
            this.setChanged();
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }
    
    /** Moves the stack, one item per empty unlocked slot, as far as the filter and the free space allow. */
    private void storeStack(ItemStack pStack) {
        if (pStack.isEmpty() || !this.canPlaceItem(0, pStack)) {
            return;
        }
        for (int slot = 0; (slot < this.getNumberTotalSlots()) && !pStack.isEmpty(); slot++) {
            if (this.items.get(slot).isEmpty()) {
                this.setItem(slot, pStack.split(1));
            }
        }
    }
    
    private InteractionResult takeItem(Player pPlayer, InteractionHand pHand, int pFrontSlot) {
        final List<ItemStored> itemsStored = this.getItemsStoredByCount();
        if (pFrontSlot >= itemsStored.size()) {
            return InteractionResult.PASS;
        }
        final Item item = itemsStored.get(pFrontSlot).getItemStack().getItem();
        for (int slot = this.getNumberTotalSlots() - 1; slot >= 0; slot--) {
            if (this.items.get(slot).is(item)) {
                if (!this.level.isClientSide()) {
                    pPlayer.setItemInHand(pHand, this.items.get(slot));
                    this.setItem(slot, ItemStack.EMPTY);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
    
    protected void updateBlockState(BlockState pState, boolean pOpen) {
        this.level.setBlock(this.getBlockPos(), pState.setValue(AbstractStorageBlock.OPEN, Boolean.valueOf(pOpen)), 3);
    }
    
    /**
     * Stores the held item in the storage, or takes an item from the clicked front slot when the hand is empty. Holding shift also stores every accepted item
     * of the inventory.
     * 
     * @return {@link InteractionResult#PASS} when there is nothing to do, so the click keeps its usual behavior
     */
    public InteractionResult useFront(ItemStack pStack, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult) {
        final BlockState state = this.getBlockState();
        final int frontSlot = SlotCalculationHelper.getSlotClicked(pHitResult,
                state.getValue(AbstractStorageBlock.LEVEL), state.getValue(AbstractStorageBlock.FACING));
        if (frontSlot == SlotCalculationHelper.NO_SLOT) {
            return InteractionResult.PASS;
        }
        if (pStack.isEmpty()) {
            return this.takeItem(pPlayer, pHand, frontSlot);
        }
        if (!this.level.isClientSide()) {
            this.storeStack(pStack);
            if (pPlayer.isShiftKeyDown()) {
                pPlayer.getInventory().getNonEquipmentItems().forEach(this::storeStack);
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public void writeClientSideData(AbstractContainerMenu pMenu, RegistryFriendlyByteBuf pBuffer) {
        pBuffer.writeResourceLocation(this.filterTag.location());
        pBuffer.writeCollection(this.getAvailablesTagKey(), (buf, tag) -> buf.writeResourceLocation(tag.location()));
    }
    
}
