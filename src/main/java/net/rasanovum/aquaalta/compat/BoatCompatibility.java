package net.rasanovum.aquaalta.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.rasanovum.aquaalta.config.AquaAltaConfig;

import java.util.Set;

public final class BoatCompatibility {
    private static final String SMALL_SHIPS_MOD_ID = "smallships";
    private static final String EUREKA_MOD_ID = "vs_eureka";
    private static final String EUREKA_MOUNTING_ENTITY_CLASS =
            "org.valkyrienskies.mod.common.entity.ShipMountingEntity";
    private static final Set<String> SMALL_SHIPS_NON_BOAT_ENTITY_IDS = Set.of(
            "cannon_ball",
            "ship_part"
    );

    private BoatCompatibility() {
    }

    public static boolean isTierTwoBoat(Entity entity) {
        ResourceLocation entityId = getEntityId(entity);
        return entityId != null
                && (AquaAltaConfig.tierTwoBoats.contains(entityId.toString())
                || isSmallShipsBoat(entity));
    }

    public static boolean isSmallShipsBoat(Entity entity) {
        if (!FabricLoader.getInstance().isModLoaded(SMALL_SHIPS_MOD_ID)) {
            return false;
        }

        ResourceLocation entityId = getEntityId(entity);
        return entityId != null
                && SMALL_SHIPS_MOD_ID.equals(entityId.getNamespace())
                && !SMALL_SHIPS_NON_BOAT_ENTITY_IDS.contains(entityId.getPath());
    }

    public static boolean isProtectedPassenger(Entity passenger) {
        if (!passenger.isPassenger()) {
            return false;
        }

        Entity vehicle = passenger.getVehicle();
        return vehicle != null
                && (vehicle instanceof Boat
                || isSmallShipsBoat(vehicle)
                || isTierTwoBoat(vehicle)
                || isEurekaMountingEntity(vehicle));
    }

    private static boolean isEurekaMountingEntity(Entity entity) {
        return FabricLoader.getInstance().isModLoaded(EUREKA_MOD_ID)
                && EUREKA_MOUNTING_ENTITY_CLASS.equals(entity.getClass().getName());
    }

    private static ResourceLocation getEntityId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }
}
