package com.terraformersmc.terraform.wood.api.polymer.block.mod;

import com.terraformersmc.terraform.leaves.api.block.LeafPileBlock;
import com.terraformersmc.terraform.wood.api.block.SmallLogBlock;
import eu.pb4.polymer.blocks.api.BlockModelType;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import com.terraformersmc.terraform.wood.api.polymer.block.type.SmallLogPolymerBlock;
import com.terraformersmc.terraform.wood.api.polymer.block.type.StatePolymerBlock;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import org.jetbrains.annotations.Nullable;

public class TerraformPolymerBlockHelper implements ModPolymerBlockHelper {
    public static final TerraformPolymerBlockHelper INSTANCE = new TerraformPolymerBlockHelper();

    @Override
    public @Nullable PolymerBlock requestPolymerBlock(Identifier id, Block block) {
        return switch (block) {
            case SmallLogBlock smallLog -> SmallLogPolymerBlock.of(id, smallLog);
            case RotatedPillarBlock ignored -> StatePolymerBlock.of(id, block, BlockModelType.FULL_BLOCK);
            case LeafPileBlock ignored -> StatePolymerBlock.of(id, block, BlockModelType.TRIPWIRE_FLAT);
            default -> null;
        };
    }
}
