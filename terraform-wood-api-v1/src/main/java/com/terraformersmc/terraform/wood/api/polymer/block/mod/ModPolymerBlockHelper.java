package com.terraformersmc.terraform.wood.api.polymer.block.mod;

import eu.pb4.polymer.core.api.block.PolymerBlock;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public interface ModPolymerBlockHelper {
    @Nullable
    PolymerBlock requestPolymerBlock(Identifier id, Block block);
}
