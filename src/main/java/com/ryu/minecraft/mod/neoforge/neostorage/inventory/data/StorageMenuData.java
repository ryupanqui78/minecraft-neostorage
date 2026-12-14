package com.ryu.minecraft.mod.neoforge.neostorage.inventory.data;

import java.util.List;

import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;

public class StorageMenuData {
    private final Container container;
    private final ContainerData dataMultiple;
    private final TagKey<Item> filterTag;
    private final List<TagKey<Item>> allowedTags;
    
    public StorageMenuData(Container pContainer, ContainerData pDataMultiple, TagKey<Item> pFilterTag, List<TagKey<Item>> pAllowedTags) {
        this.container = pContainer;
        this.dataMultiple = pDataMultiple;
        this.filterTag = pFilterTag;
        this.allowedTags = pAllowedTags;
    }
    
    public List<TagKey<Item>> getAllowedTags() {
        return this.allowedTags;
    }
    
    public Container getContainer() {
        return this.container;
    }
    
    public ContainerData getData() {
        return this.dataMultiple;
    }
    
    public TagKey<Item> getFilterTag() {
        return this.filterTag;
    }
    
    public int getLevelSlots() {
        return this.dataMultiple.get(0);
    }
    
    public int getUpgradeLevel() {
        return this.dataMultiple.get(1);
    }
    
    public void setUpgradeLevel(int level) {
        this.dataMultiple.set(1, level);
    }
    
}
