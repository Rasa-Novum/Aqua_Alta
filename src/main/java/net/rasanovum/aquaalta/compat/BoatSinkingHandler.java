package net.rasanovum.aquaalta.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import net.rasanovum.rosetta.util.RegistryCompat;

public final class BoatSinkingHandler {
    private BoatSinkingHandler() {
    }

    public static int tick(Entity entity, int sinkingCounter) {
        if (entity.level().isClientSide() || !(entity instanceof Boat boat)) {
            return 0;
        }

        if (boat.getFirstPassenger() == null) {
            return 0;
        }

        Holder<Biome> biomeHolder = entity.level().getBiome(entity.blockPosition());
        String currentBiomeId = biomeHolder.unwrapKey()
                .map(key -> RegistryCompat.keyLocation(key).toString())
                .orElse("UNKNOWN");

        if (!AquaAltaConfig.deepOceanBiomes.contains(currentBiomeId)
                || BoatCompatibility.isTierTwoBoat(boat)) {
            return 0;
        }

        int nextSinkingCounter = sinkingCounter + 1;
        if (nextSinkingCounter > AquaAltaConfig.ticksBeforeSinking) {
            Vec3 velocity = entity.getDeltaMovement();
            entity.setDeltaMovement(velocity.x, -0.25, velocity.z);
            entity.hurtMarked = true;
        }

        return nextSinkingCounter;
    }
}
