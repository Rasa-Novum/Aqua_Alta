package net.rasanovum.aquaalta.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import net.rasanovum.rosetta.loaders.Platform;

import java.lang.reflect.Method;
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

    private static volatile boolean smallShipsMethodsLookedUp = false;
    private static Method smallShipsIsSinkingMethod;
    private static Method smallShipsIsSunkenMethod;

    private BoatCompatibility() {
    }

    public static boolean isTierTwoBoat(Entity entity) {
        ResourceLocation entityId = getEntityId(entity);
        return entityId != null && AquaAltaConfig.tierTwoBoats.contains(entityId.toString());
    }

    public static boolean isSmallShipsBoat(Entity entity) {
        if (!Platform.INSTANCE.isModLoaded(SMALL_SHIPS_MOD_ID)) {
            return false;
        }

        ResourceLocation entityId = getEntityId(entity);
        return entityId != null
                && SMALL_SHIPS_MOD_ID.equals(entityId.getNamespace())
                && !SMALL_SHIPS_NON_BOAT_ENTITY_IDS.contains(entityId.getPath());
    }

    public static boolean isSmallShipsSinkingOrSunken(Entity entity) {
        if (!isSmallShipsBoat(entity)) {
            return false;
        }

        ensureSmallShipsMethods(entity.getClass());
        try {
            if (smallShipsIsSinkingMethod != null && Boolean.TRUE.equals(smallShipsIsSinkingMethod.invoke(entity))) {
                return true;
            }
            if (smallShipsIsSunkenMethod != null && Boolean.TRUE.equals(smallShipsIsSunkenMethod.invoke(entity))) {
                return true;
            }
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
        return false;
    }

    private static void ensureSmallShipsMethods(Class<?> entityClass) {
        if (smallShipsMethodsLookedUp) {
            return;
        }
        try {
            smallShipsIsSinkingMethod = entityClass.getMethod("isSinking");
        } catch (NoSuchMethodException ignored) {
            smallShipsIsSinkingMethod = null;
        }
        try {
            smallShipsIsSunkenMethod = entityClass.getMethod("isSunken");
        } catch (NoSuchMethodException ignored) {
            smallShipsIsSunkenMethod = null;
        }
        smallShipsMethodsLookedUp = true;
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
        return Platform.INSTANCE.isModLoaded(EUREKA_MOD_ID)
                && EUREKA_MOUNTING_ENTITY_CLASS.equals(entity.getClass().getName());
    }

    private static ResourceLocation getEntityId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }
}
