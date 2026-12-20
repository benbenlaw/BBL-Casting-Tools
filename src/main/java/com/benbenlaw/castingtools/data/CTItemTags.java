package com.benbenlaw.castingtools.data;

import appeng.core.definitions.AEParts;
import com.benbenlaw.castingtools.CastingTools;
import com.benbenlaw.castingtools.block.CTBlocks;
import com.benbenlaw.castingtools.fluids.CTFluids;
import com.benbenlaw.castingtools.item.CTItems;
import com.benbenlaw.castingtools.utils.CTTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class CTItemTags extends ItemTagsProvider {

    public CTItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, CastingTools.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        //Not Modifiable
        tag(CTTags.Items.NOT_MODIFIABLE);

        //Annihilation Planes, these only take modifiers that list this tag
        tag(CTTags.Items.ANNIHILATION_PLANES)
                .addOptional(AEParts.ANNIHILATION_PLANE.get());
        getOrCreateRawBuilder(CTTags.Items.ANNIHILATION_PLANES)
                .addOptionalElement(Identifier.fromNamespaceAndPath("extendedae", "smart_annihilation_plane"));

        //Valid
        tag(CTTags.Items.VALID_UPGRADER_ITEMS);

        //Cluster Max Harvestables
        tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(CTItems.OMNITHIUM_PICKAXE.get());

        //Tools
        tag(ItemTags.PICKAXES).add(CTItems.OMNITHIUM_PICKAXE.get());
        tag(ItemTags.SHOVELS).add(CTItems.OMNITHIUM_SHOVEL.get());
        tag(ItemTags.AXES).add(CTItems.OMNITHIUM_AXE.get());
        tag(ItemTags.HOES).add(CTItems.OMNITHIUM_HOE.get());
        tag(ItemTags.SWORDS).add(CTItems.OMNITHIUM_SWORD.get());
        tag(ItemTags.SPEARS).add(CTItems.OMNITHIUM_SPEAR.get());
        tag(ItemTags.HEAD_ARMOR).add(CTItems.OMNITHIUM_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(CTItems.OMNITHIUM_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(CTItems.OMNITHIUM_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(CTItems.OMNITHIUM_BOOTS.get());
        tag(Tags.Items.TOOLS_BOW).add(CTItems.OMNITHIUM_BOW.get());
        tag(Tags.Items.TOOLS_CROSSBOW).add(CTItems.OMNITHIUM_CROSSBOW.get());

        tag(ItemTags.TRIMMABLE_ARMOR)
                .add(CTItems.OMNITHIUM_LEGGINGS.get())
                .add(CTItems.OMNITHIUM_CHESTPLATE.get())
                .add(CTItems.OMNITHIUM_HELMET.get())
                .add(CTItems.OMNITHIUM_BOOTS.get())
                ;

        //Ingot
        tag(Tags.Items.INGOTS).add(CTItems.OMNITHIUM_INGOT.get());
        tag(CTTags.Items.OMNITHIUM_INGOT).add(CTItems.OMNITHIUM_INGOT.get());

        //Nuggets
        tag(Tags.Items.NUGGETS).add(CTItems.OMNITHIUM_NUGGET.get());
        tag(CTTags.Items.OMNITHIUM_NUGGET).add(CTItems.OMNITHIUM_NUGGET.get());

        //Blocks
        tag(Tags.Items.STORAGE_BLOCKS).add(CTBlocks.OMNITHIUM_BLOCK.get().asItem());
        tag(CTTags.Items.OMNITHIUM_BLOCK).add(CTBlocks.OMNITHIUM_BLOCK.get().asItem());

        //Bucket
        tag(Tags.Items.BUCKETS).add(CTFluids.MOLTEN_OMNITHIUM.getBucket());

        //Is Enhanced
        tag(CTTags.Items.ENHANCED)
                .add(CTItems.OMNITHIUM_PICKAXE.get())
                .add(CTItems.OMNITHIUM_SHOVEL.get())
                .add(CTItems.OMNITHIUM_AXE.get())
                .add(CTItems.OMNITHIUM_HOE.get())
                .add(CTItems.OMNITHIUM_SWORD.get())
                .add(CTItems.OMNITHIUM_SPEAR.get())
                .add(CTItems.OMNITHIUM_HELMET.get())
                .add(CTItems.OMNITHIUM_CHESTPLATE.get())
                .add(CTItems.OMNITHIUM_LEGGINGS.get())
                .add(CTItems.OMNITHIUM_BOOTS.get())
                .add(CTItems.OMNITHIUM_BOW.get())
                .add(CTItems.OMNITHIUM_CROSSBOW.get())
        ;


        //Armor
        tag(CTTags.Items.ALL_ARMORS)
                .addTag(ItemTags.HEAD_ARMOR)
                .addTag(ItemTags.CHEST_ARMOR)
                .addTag(ItemTags.LEG_ARMOR)
                .addTag(ItemTags.FOOT_ARMOR)
        ;

        //All Tools
        tag(CTTags.Items.ALL_TOOLS)
                .addTag(ItemTags.PICKAXES)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SHOVELS)
                .addTag(ItemTags.HOES)
                .addTag(ItemTags.SWORDS)
                .addTag(Tags.Items.TOOLS_SHEAR)
        ;

        //All Weapons
        tag(CTTags.Items.ALL_WEAPONS)
                .addTag(CTTags.Items.ALL_MELEE_WEAPONS)
                .addTag(CTTags.Items.ALL_RANGED_WEAPONS)
        ;

        //Melee Weapons
        tag(CTTags.Items.ALL_MELEE_WEAPONS)
                .addTag(ItemTags.SWORDS)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SPEARS)
                .addTag(Tags.Items.TOOLS_MACE)
        ;

        //Ranged Weapons
        tag(CTTags.Items.ALL_RANGED_WEAPONS)
                .addTag(Tags.Items.TOOLS_BOW)
                .addTag(Tags.Items.TOOLS_CROSSBOW)
        ;

        //


    }
}
