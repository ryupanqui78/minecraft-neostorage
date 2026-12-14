package com.ryu.minecraft.mod.neoforge.neostorage.setup;

import com.ryu.minecraft.mod.neoforge.neostorage.NeoStorage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

public class SetupTags {
    
    public static final TagKey<Item> BRUSHES = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "brushes"));
    public static final TagKey<Item> CARROT_ON_A_STICKS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "carrot_on_a_sticks"));
    public static final TagKey<Item> ELYTRAS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "elytras"));
    public static final TagKey<Item> FILLED_MAPS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "filled_maps"));
    public static final TagKey<Item> FLIT_AND_STEELS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "flint_and_steels"));
    public static final TagKey<Item> GOAT_HORNS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "goat_horns"));
    public static final TagKey<Item> HARNESSES = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "harnesses"));
    public static final TagKey<Item> HORSE_ARMORS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "horse_armors"));
    public static final TagKey<Item> POTIONS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "potions"));
    public static final TagKey<Item> SADDLES = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "saddles"));
    public static final TagKey<Item> SHEARS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "shears"));
    public static final TagKey<Item> SHIELDS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "shields"));
    public static final TagKey<Item> SOUPS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "soups"));
    public static final TagKey<Item> SPYGLASSES = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "spyglasses"));
    public static final TagKey<Item> TOTEMS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "totems"));
    public static final TagKey<Item> WARPED_FUNGUS_ON_A_STICKS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "warped_fungus_on_a_sticks"));
    public static final TagKey<Item> WOLF_ARMORS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "wolf_armors"));
    public static final TagKey<Item> WRITABLE_BOOKS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "writable_books"));
    public static final TagKey<Item> WRITTEN_BOOKS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "written_books"));
    
    public static final TagKey<Item> STORE_ARMORS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "store_armors"));
    public static final TagKey<Item> STORE_OTHERS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "store_others"));
    public static final TagKey<Item> STORE_TOOLS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "store_tools"));
    public static final TagKey<Item> STORE_WEAPONS = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "store_weapons"));
    
    public static final TagKey<Item> UPGRADES = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "upgrades"));
    
    public static final TagKey<Enchantment> PREVENTS_DROP_CONTENT_WHEN_MINING = TagKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(NeoStorage.MODID, "prevents_drop_content_when_mining"));
    
    private SetupTags() {
    }
    
}
