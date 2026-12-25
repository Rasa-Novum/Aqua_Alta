package net.rasanovum.aquaalta.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.Boat;
/*? if >=1.21 {*/
import net.minecraft.world.entity.vehicle.VehicleEntity;
/*?}*/
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/*? if <1.21 {*/
/*@Mixin(Boat.class)
*//*?} else {*/
@Mixin(VehicleEntity.class)
/*?}*/
public abstract class BoatDropMixin {

    /*? if <1.21 {*/
    /*@Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    *//*?} else {*/
    @Inject(method = "destroy(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"), cancellable = true)
    /*?}*/
    private void overrideBoatDestroyDrops(DamageSource damageSource, CallbackInfo ci) {
        if (!((Object) this instanceof Boat boat)) {
            return;
        }

        if (!boat.level().isClientSide()) {
            if (!boat.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                boat.discard();
                ci.cancel();
                return;
            }

            if (aquaAlta$dropCraftingIngredients(boat, boat.getDropItem(), 0)) {
                boat.discard();
                ci.cancel();
            }
        }
    }

    @Unique
    private static boolean aquaAlta$dropCraftingIngredients(Boat boat, Item targetItem, int depth) {
        if (depth > 2) {
            return false;
        }

        Optional<CraftingRecipe> recipeOpt = boat.level().getRecipeManager()
                .getAllRecipesFor(RecipeType.CRAFTING).stream()
                /*? if >=1.21 {*/
                .map(holder -> holder.value())
                /*?}*/
                .filter(recipe -> recipe.getResultItem(boat.level().registryAccess()).getItem() == targetItem)
                .findFirst();

        if (recipeOpt.isEmpty()) {
            return false;
        }

        for (Ingredient ingredient : recipeOpt.get().getIngredients()) {
            if (ingredient.isEmpty()) {
                continue;
            }

            ItemStack[] items = ingredient.getItems();
            if (items.length == 0) {
                continue;
            }

            ItemStack ingredientDrop = items[0].copy();
            // Expand nested BoatItem ingredients (e.g. ChestBoat -> Boat + Chest -> Planks + Chest)
            if (ingredientDrop.getItem() instanceof BoatItem && depth < 2
                    && aquaAlta$dropCraftingIngredients(boat, ingredientDrop.getItem(), depth + 1)) {
                continue;
            }

            boat.spawnAtLocation(ingredientDrop);
        }

        return true;
    }
}
