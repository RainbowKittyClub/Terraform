package com.terraformersmc.terraform.wood.api.polymer.block;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import com.terraformersmc.terraform.wood.api.polymer.res.ResourceHelper;
import org.jspecify.annotations.Nullable;

// This copy's instruments and asset source, the one file that differs between the three copies.
final class CarrierHost implements CarrierColours.Assets {

    // This copy's instruments in an ordinary group.
    static final Set<String> INSTRUMENTS = CarrierTiers.TERRAFORM_INSTRUMENTS;

    // An asset from the mods this fork patches and every other mod, else the vanilla client jar.
    @Override
    public @Nullable InputStream open(String namespace, String path) throws IOException {
        var asset = ResourceHelper.getAsset(namespace, path);
        return asset == null ? null : asset.get();
    }
}
