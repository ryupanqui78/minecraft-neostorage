package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import java.util.List;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.AbstractStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.SpecializedStorageBlock;
import com.ryu.minecraft.mod.neoforge.neostorage.blocks.entities.ConfigurableStorageBlockEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SetupBlockEntity {
    
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister
            .create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NeoStorage.MODID);
    
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> ARMOR_STORAGE = SetupBlockEntity
            .registerStorage(SpecializedStorageBlock.ARMOR_NAME, SetupBlocks.ARMOR_STORAGE, SetupTags.STORE_ARMORS,
                    ConfigurableStorageBlockEntity.ARMOR_TAGS, "screen.container.armorstorage");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> OTHER_STORAGE = SetupBlockEntity
            .registerStorage(SpecializedStorageBlock.OTHER_NAME, SetupBlocks.OTHER_STORAGE, SetupTags.STORE_OTHERS,
                    ConfigurableStorageBlockEntity.OTHER_TAGS, "screen.container.otherstorage");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> TOOL_STORAGE = SetupBlockEntity
            .registerStorage(SpecializedStorageBlock.TOOL_NAME, SetupBlocks.TOOL_STORAGE, SetupTags.STORE_TOOLS,
                    ConfigurableStorageBlockEntity.TOOL_TAGS, "screen.container.toolstorage");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> WEAPON_STORAGE = SetupBlockEntity
            .registerStorage(SpecializedStorageBlock.WEAPON_NAME, SetupBlocks.WEAPON_STORAGE, SetupTags.STORE_WEAPONS,
                    ConfigurableStorageBlockEntity.WEAPON_TAGS, "screen.container.weaponstorage");
    
    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> registerStorage(String pName, List<DeferredBlock<AbstractStorageBlock>> pBlocks, TagKey<Item> pFilterTag, List<TagKey<Item>> pAllowedTags, String pTranslationKey) {
        final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfigurableStorageBlockEntity>> holder = DeferredHolder
                .create(BuiltInRegistries.BLOCK_ENTITY_TYPE.key(),
                        ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, pName));
        SetupBlockEntity.BLOCK_ENTITIES.register(pName,
                () -> new BlockEntityType<ConfigurableStorageBlockEntity>(
                        (pos, state) -> new ConfigurableStorageBlockEntity(holder.get(), pos, state, pFilterTag,
                                pAllowedTags, pTranslationKey),
                        pBlocks.stream().map(DeferredBlock<AbstractStorageBlock>::get).toList().toArray(new Block[0])));
        return holder;
    }
    
    private SetupBlockEntity() {
    }
    
}
