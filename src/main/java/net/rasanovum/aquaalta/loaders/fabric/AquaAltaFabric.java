package net.rasanovum.aquaalta.loaders.fabric;

import net.fabricmc.api.ModInitializer;
import net.rasanovum.aquaalta.AquaAlta;

public final class AquaAltaFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AquaAlta.initialize();
    }
}
