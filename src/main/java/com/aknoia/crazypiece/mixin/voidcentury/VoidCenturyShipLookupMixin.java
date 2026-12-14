package com.aknoia.crazypiece.mixin.voidcentury;

import java.lang.reflect.Method;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * Void Century looks up Valkyrien Skies' ship methods by reflection ({@code Class.getMethod}) when it
 * checks for ships, for example while placing its sea structures from a player's tick. Looking up a
 * method loads the types of every public method of that class, and Valkyrien Skies' utility class has
 * some that take {@code ClientLevel}: on a dedicated server Forge refuses to load it with a
 * RuntimeException that Void Century does not catch, and the player is kicked with "Internal server
 * error".
 * <p>
 * On a dedicated server the two lookups return "not found" before they start, so Void Century works
 * as without Valkyrien Skies (no ship checks). Anywhere else a failed lookup is turned into a
 * {@link NoSuchMethodException}, which Void Century catches.
 */
@Pseudo
@Mixin(targets = "net.mcreator.voidcentury.o.odf", remap = false)
public class VoidCenturyShipLookupMixin {
    /** The cached lookup used by the ship search near an area. */
    @Inject(method = "exr()Ljava/lang/reflect/Method;", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void crazypiece$noShipSearchOnServer(CallbackInfoReturnable<Method> cir) {
        if (FMLEnvironment.dist.isDedicatedServer()) cir.setReturnValue(null);
    }

    /** The ship height lookup. */
    @Inject(method = "exr(Lnet/minecraft/world/level/Level;DDDDDD)Ljava/lang/Double;", at = @At("HEAD"),
            cancellable = true, remap = false, require = 0)
    private static void crazypiece$noShipHeightOnServer(Level level, double minX, double minY, double minZ,
                                                        double maxX, double maxY, double maxZ,
                                                        CallbackInfoReturnable<Double> cir) {
        if (FMLEnvironment.dist.isDedicatedServer()) cir.setReturnValue(null);
    }

    @Redirect(method = {"exr", "wyh"}, remap = false, require = 0, at = @At(value = "INVOKE",
            target = "Ljava/lang/Class;getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;"))
    private static Method crazypiece$safeGetMethod(Class<?> owner, String name, Class<?>[] parameters)
            throws NoSuchMethodException {
        try {
            return owner.getMethod(name, parameters);
        } catch (RuntimeException | LinkageError e) {
            throw new NoSuchMethodException(owner.getName() + "." + name + ": " + e);
        }
    }
}