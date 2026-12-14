package com.aknoia.crazypiece.mixin.mmnm;

import com.aknoia.crazypiece.integration.mmnm.MmnmHakiLink;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiEmissionAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiFullBodyHardeningAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiHardeningAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiImbuingAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiInternalDestructionAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.HakiHelper;
import xyz.pixelatedw.mineminenomi.abilities.haki.HaoshokuHakiInfusionAbility;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;

/**
 * In the CrazyPiece battle mode the Haki the player owns counts as active for the techniques and the
 * damage of MMNM and its addons, without turning on MMNM's own Haki abilities.
 */
@Mixin(value = HakiHelper.class, remap = false)
public class HakiHelperMixin {

    @Inject(method = "hasHardeningActive(Lnet/minecraft/world/entity/LivingEntity;ZZ)Z",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$hardening(LivingEntity entity, boolean includeInfusion, boolean includeAdvancedBuso,
                                             CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, BusoshokuHakiHardeningAbility.INSTANCE, cir);
    }

    @Inject(method = "hasImbuingActive(Lnet/minecraft/world/entity/LivingEntity;ZZ)Z",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$imbuing(LivingEntity entity, boolean includeInfusion, boolean includeAdvancedBuso,
                                           CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, BusoshokuHakiImbuingAbility.INSTANCE, cir);
    }

    @Inject(method = "hasBusoFullbodyActive", at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$fullBody(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, BusoshokuHakiFullBodyHardeningAbility.INSTANCE, cir);
    }

    @Inject(method = "hasBusoEmissionActive", at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$emission(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, BusoshokuHakiEmissionAbility.INSTANCE, cir);
    }

    @Inject(method = "hasBusoInternalDestructionActive", at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$internalDestruction(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, BusoshokuHakiInternalDestructionAbility.INSTANCE, cir);
    }

    @Inject(method = "hasInfusionActive", at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$infusion(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        crazypiece$check(entity, HaoshokuHakiInfusionAbility.INSTANCE, cir);
    }

    @Unique
    private static void crazypiece$check(LivingEntity entity, RegistryObject<? extends AbilityCore<?>> ability,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (MmnmHakiLink.isEnabled() && MmnmHakiLink.isActive(entity, ability.get())) cir.setReturnValue(true);
    }
}
