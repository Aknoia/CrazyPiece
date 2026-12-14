package com.aknoia.crazypiece.integration.mmnm;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

/**
 * Reflection helpers used to read Mine Mine no Mi ability data (registry cores, static constants,
 * attribute modifiers, description lines) for the CrazyPiece ability screens.
 * <p>
 * No compile-time reference to MMNM classes: safe to load when MMNM is not installed.
 */
public final class MMNMUtils {
    private static final ResourceLocation ABILITY_REGISTRY =
            ResourceLocation.fromNamespaceAndPath(Mods.MINE_MINE_NO_MI, "abilities");
    /** Decimal places shown by {@link #fmt(double)}. */
    private static final int DISPLAY_DECIMALS = 2;

    private MMNMUtils() {}

    /** Reads a (possibly private, possibly inherited) field; {@code null} if missing or unreadable. */
    public static Object readField(Object obj, String name) {
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
                // Try the superclass
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    /** Creates a throw-away ability instance through the core's private {@code factory}. */
    public static Object createInstance(Object core) {
        Object factory = readField(core, "factory");
        if (factory == null) return null;

        for (Class<?> iface : factory.getClass().getInterfaces()) {
            for (Method m : iface.getMethods()) {
                if (!Modifier.isAbstract(m.getModifiers())) continue;
                try {
                    m.setAccessible(true);
                    return switch (m.getParameterCount()) {
                        case 0 -> m.invoke(factory);
                        case 1 -> m.invoke(factory, core);
                        default -> null;
                    };
                } catch (Throwable t) {
                    MmnmReflection.warnOnce("factory:" + factory.getClass().getName() + "." + m.getName(),
                            "factory.{} failed: {}", m.getName(), t.toString());
                }
            }
        }
        return null;
    }

    /**
     * Invokes a public method by name and argument count, logging a warning for every failed
     * attempt. Returns {@code null} if the receiver is null or no call succeeded.
     */
    public static Object call(Object receiver, String name, Object... args) {
        return MmnmReflection.callLogged(receiver, name, args);
    }

    /** Reads the {@code static final} primitive constants declared by the ability class of {@code core}. */
    public static Map<String, Object> readStaticConstants(Object core) {
        Map<String, Object> out = new LinkedHashMap<>();
        Object instance = createInstance(core);
        if (instance == null) return out;

        Class<?> cls = instance.getClass();
        for (Field f : cls.getDeclaredFields()) {
            int mod = f.getModifiers();
            if (!Modifier.isStatic(mod) || !Modifier.isFinal(mod)) continue;

            Class<?> t = f.getType();
            boolean simple = t == int.class || t == float.class || t == double.class
                    || t == long.class || t == boolean.class;
            if (!simple) continue;

            try {
                f.setAccessible(true);
                out.put(f.getName(), f.get(null));
            } catch (Throwable ignored) {
                // Skip unreadable constants
            }
        }
        return out;
    }

    /** Resolves a dynamic MMNM description line ({@code getTextComponent(player, null)}). */
    public static Component callDynamicLine(Object line, Player player) {
        for (Method m : line.getClass().getMethods()) {
            if (!m.getName().equals("getTextComponent") || m.getParameterCount() != 2) continue;
            try {
                Object r = m.invoke(line, player, null);
                return r instanceof Component c ? c : null;
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    /** Looks up an MMNM {@code AbilityCore} in the Forge registry; {@code null} if unknown. */
    public static Object getCoreById(String id) {
        ForgeRegistry<?> reg = RegistryManager.ACTIVE.getRegistry(ABILITY_REGISTRY);
        if (reg == null) return null;
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null || !reg.containsKey(rl)) return null;
        return reg.getValue(rl);
    }

    /** Reads the static {@link AttributeModifier} fields of the ability class (label -> amount). */
    public static Map<String, Object> readStaticModifiers(Object core) {
        Map<String, Object> out = new LinkedHashMap<>();
        Object instance = createInstance(core);
        if (instance == null) return out;

        for (Field f : instance.getClass().getDeclaredFields()) {
            int mod = f.getModifiers();
            if (!Modifier.isStatic(mod) || !AttributeModifier.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                AttributeModifier am = (AttributeModifier) f.get(null);
                if (am != null) {
                    out.put(formatAttribute(am.getName()), fmt(am.getAmount()));
                }
            } catch (Throwable ignored) {
                // Skip unreadable modifiers
            }
        }
        return out;
    }

    /** Friendlier labels for a few MMNM attribute modifier names. */
    public static String formatAttribute(String name) {
        if (name.contains("Brawler Speed")) return "Attack Speed";
        if (name.contains("Brawler Punch")) return "Punch Damage Bonus";
        return name;
    }

    /**
     * Reads the player-dependent attribute modifiers of the ability class, i.e. the results of its
     * {@code (LivingEntity) -> AttributeModifier} methods (label -> formatted amount).
     */
    public static Map<String, String> readDynamicStats(Object core, Player player) {
        Map<String, String> out = new LinkedHashMap<>();
        Object inst = createInstance(core);
        if (inst == null || player == null) return out;

        for (Class<?> c = inst.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getParameterCount() != 1
                        || !LivingEntity.class.isAssignableFrom(m.getParameterTypes()[0])
                        || !AttributeModifier.class.isAssignableFrom(m.getReturnType())) continue;
                try {
                    m.setAccessible(true);
                    AttributeModifier am = (AttributeModifier) m.invoke(inst, player);
                    if (am != null) {
                        out.put(formatAttribute(am.getName()), fmt(am.getAmount()));
                    }
                } catch (Throwable t) {
                    MmnmReflection.warnOnce("dyn:" + c.getName() + "." + m.getName(),
                            "[dyn] {}.{} failed: {}", c.getSimpleName(), m.getName(), t.toString());
                }
            }
        }
        return out;
    }

    /** Formats a number with at most two decimals and no trailing zeros. */
    public static String fmt(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return String.valueOf(v);
        return BigDecimal.valueOf(v)
                .setScale(DISPLAY_DECIMALS, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }
}
