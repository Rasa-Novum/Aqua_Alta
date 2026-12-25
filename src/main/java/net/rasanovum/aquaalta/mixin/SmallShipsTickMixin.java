package net.rasanovum.aquaalta.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.rasanovum.aquaalta.compat.BoatSinkingHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.talhanation.smallships.world.entity.ship.Ship", remap = false)
public abstract class SmallShipsTickMixin extends Entity {
    @Unique private int aquaAlta$sinkingCounter = 0;

    protected SmallShipsTickMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    /*? if <1.21 {*/
    /*@Inject(method = "method_5773", at = @At("TAIL"))
    *//*?} else {*/
    @Inject(method = "tick", at = @At("TAIL"))
    /*?}*/
    private void forceOceanSinkingAfterSmallShipsTick(CallbackInfo ci) {
        this.aquaAlta$sinkingCounter = BoatSinkingHandler.tick(this, this.aquaAlta$sinkingCounter);
    }
}
