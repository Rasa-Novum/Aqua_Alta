package net.rasanovum.aquaalta.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import net.rasanovum.rosetta.util.RegistryCompat;

public final class BoatSinkingHandler {
    private static final int WARNING_INTERVAL_TICKS = 10;
    private static final int WARNING_HURT_TIME = 10;
    private static final float WARNING_DAMAGE = 5.0F;
    private static final int SMALL_SHIPS_DAMAGE_INTERVAL_TICKS = 10;
    private static final float SMALL_SHIPS_UNDERWATER_DAMAGE = 15.0F;

    private BoatSinkingHandler() {
    }

    public static int tick(Entity entity, int sinkingCounter) {
        if (entity.level().isClientSide() || !(entity instanceof Boat boat)) {
            return 0;
        }

        boolean alreadySinking = sinkingCounter > AquaAltaConfig.ticksBeforeSinking;
        if (!alreadySinking && boat.getFirstPassenger() == null) {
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

        boolean isSmallShip = BoatCompatibility.isSmallShipsBoat(boat);
        if (isSmallShip && BoatCompatibility.isSmallShipsSinkingOrSunken(boat)) {
            // Small Ships has taken over with its own sinking/sunken state; let it finish naturally.
            return sinkingCounter;
        }

        int nextSinkingCounter = sinkingCounter + 1;
        if (nextSinkingCounter <= AquaAltaConfig.ticksBeforeSinking) {
            if (nextSinkingCounter == 1 || nextSinkingCounter % WARNING_INTERVAL_TICKS == 0) {
                boat.setHurtDir(-boat.getHurtDir());
                boat.setHurtTime(WARNING_HURT_TIME);
                boat.setDamage(Math.max(boat.getDamage(), WARNING_DAMAGE));
            }
        } else {
            Vec3 velocity = entity.getDeltaMovement();
            entity.setDeltaMovement(velocity.x, -0.25, velocity.z);
            entity.hurtMarked = true;

            if (isSmallShip) {
                int ticksUnderwater = nextSinkingCounter - AquaAltaConfig.ticksBeforeSinking;
                if (ticksUnderwater == 1 || ticksUnderwater % SMALL_SHIPS_DAMAGE_INTERVAL_TICKS == 0) {
                    boat.hurt(boat.damageSources().drown(), SMALL_SHIPS_UNDERWATER_DAMAGE);
                }
            }
        }

        return nextSinkingCounter;
    }
}
