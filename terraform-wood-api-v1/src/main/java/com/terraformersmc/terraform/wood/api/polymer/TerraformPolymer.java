package com.terraformersmc.terraform.wood.api.polymer;

import com.terraformersmc.terraform.wood.api.polymer.block.DetailedBlocks;
import com.terraformersmc.terraform.wood.api.polymer.block.LeafyLogBreaking;
import com.terraformersmc.terraform.wood.api.polymer.block.MiningCracks;
import com.terraformersmc.terraform.wood.api.polymer.block.PolymerBlockHelper;
import com.terraformersmc.terraform.wood.api.polymer.block.SmallLogDisplays;
import com.terraformersmc.terraform.wood.api.polymer.block.mod.ModPolymerBlockHelper;
import com.terraformersmc.terraform.wood.api.polymer.entity.BoatShells;
import com.terraformersmc.terraform.wood.api.polymer.entity.PolyBoatEntity;
import com.terraformersmc.terraform.wood.api.polymer.item.PolyBaseItem;
import com.terraformersmc.terraform.wood.api.polymer.res.ResourceHelper;
import com.terraformersmc.terraform.wood.api.polymer.res.ResourcePackGenerator;
import eu.pb4.polymer.core.api.item.PolymerCreativeModeTabUtils;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.extras.api.ResourcePackExtras;
import eu.pb4.polymer.resourcepack.extras.api.format.item.ItemAsset;
import eu.pb4.polymer.resourcepack.extras.api.format.item.model.BasicItemModel;
import eu.pb4.polymer.resourcepack.extras.api.format.item.tint.CustomModelDataTintSource;
import eu.pb4.polymer.soundpatcher.api.SoundPatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Services shared by Terraform woods. The content mod owns registration and model selection. */
public final class TerraformPolymer implements ModInitializer {
    public static final String MOD_ID = "terraform-wood-api-v1";
    // Datagen runs as a client before the models it produces exist.
    public static final boolean SERVER = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Set<String> NAMESPACES = new LinkedHashSet<>(List.of("terraform", MOD_ID));

    @Override
    public void onInitialize() {
        if (!SERVER) return;
        PolymerResourcePackUtils.RESOURCE_PACK_CREATION_EVENT.register(ResourceHelper::init);
        ResourcePackGenerator.setup();
        PolymerResourcePackUtils.RESOURCE_PACK_AFTER_INITIAL_CREATION_EVENT.register(BoatShells::addAssets);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> PolyBoatEntity.warmTrackedData());
        MiningCracks.setup();
        DetailedBlocks.register();
        SmallLogDisplays.setup();
        LeafyLogBreaking.register();
        // A note-block carrier would otherwise play wood sounds for stone and soil too.
        SoundPatcher.forceBlockSoundSetIntoServerSounds(BlockSoundSets.WOOD);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Set<String> assetNamespaces() {
        return Collections.unmodifiableSet(NAMESPACES);
    }

    public static void assets(String namespace) {
        if (SERVER && NAMESPACES.add(namespace)) {
            ResourcePackExtras.forDefault().addBridgedModelsFolder(Identifier.fromNamespaceAndPath(namespace, "block"),
                (model, builder) -> new ItemAsset(new BasicItemModel(model,
                    List.of(new CustomModelDataTintSource(0, 0xFFFFFF))), ItemAsset.Properties.DEFAULT));
        }
    }

    /** Registration must precede Fabric's block state cache initialization. */
    public static <B extends Block> B block(ResourceKey<Block> key, B block, ModPolymerBlockHelper models) {
        if (SERVER) PolymerBlockHelper.registerPolymerBlock(key.identifier(), block, models);
        return block;
    }

    public static <I extends Item> I item(I item) {
        if (SERVER) PolymerItem.registerOverlay(item, new PolyBaseItem(item));
        return item;
    }

    public static void creativeTab(ResourceKey<CreativeModeTab> key, CreativeModeTab tab) {
        if (SERVER) PolymerCreativeModeTabUtils.registerPolymerCreativeModeTab(key, tab);
        else Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, tab);
    }
}
