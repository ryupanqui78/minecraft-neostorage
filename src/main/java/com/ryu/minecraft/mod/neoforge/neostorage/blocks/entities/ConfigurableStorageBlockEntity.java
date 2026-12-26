package com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities;

import java.util.List;

import com.ryu.minecraft.mod.neoforge.neostorage.setup.SetupTags;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Storage block entity configured by the items it accepts and the name it shows.
 */
public class ConfigurableStorageBlockEntity extends AbstractStorageBlockEntity {
    
    public static final List<TagKey<Item>> ARMOR_TAGS = List.of(ItemTags.FOOT_ARMOR, ItemTags.CHEST_ARMOR,
            ItemTags.HEAD_ARMOR, ItemTags.LEG_ARMOR, SetupTags.ELYTRAS, SetupTags.SADDLES, SetupTags.HORSE_ARMORS,
            SetupTags.WOLF_ARMORS, SetupTags.HARNESSES);
    
    public static final List<TagKey<Item>> OTHER_TAGS = List.of(SetupTags.POTIONS, SetupTags.SOUPS,
            SetupTags.FILLED_MAPS, SetupTags.GOAT_HORNS, SetupTags.TOTEMS, SetupTags.SPYGLASSES);
    
    public static final List<TagKey<Item>> TOOL_TAGS = List.of(ItemTags.PICKAXES, ItemTags.AXES, ItemTags.SHOVELS,
            ItemTags.HOES, SetupTags.SHEARS, SetupTags.BRUSHES, ItemTags.FISHING_ENCHANTABLE, ItemTags.BUNDLES,
            SetupTags.FLIT_AND_STEELS, SetupTags.WRITABLE_BOOKS, SetupTags.WRITTEN_BOOKS, SetupTags.CARROT_ON_A_STICKS,
            SetupTags.WARPED_FUNGUS_ON_A_STICKS);
    
    public static final List<TagKey<Item>> WEAPON_TAGS = List.of(ItemTags.BOW_ENCHANTABLE,
            ItemTags.CROSSBOW_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.SWORDS, SetupTags.SHIELDS,
            ItemTags.MACE_ENCHANTABLE);
    
    private final List<TagKey<Item>> allowedTags;
    private final String translationKey;
    
    public ConfigurableStorageBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, TagKey<Item> pFilterTag, List<TagKey<Item>> pAllowedTags, String pTranslationKey) {
        super(pType, pPos, pBlockState, pFilterTag);
        this.allowedTags = pAllowedTags;
        this.translationKey = pTranslationKey;
    }
    
    @Override
    public List<TagKey<Item>> getAvailablesTagKey() {
        return this.allowedTags;
    }
    
    @Override
    protected Component getDefaultName() {
        return Component.translatable(this.translationKey);
    }
    
}
