package com.aknoia.crazypiece.integration.mmnm;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.entity.LivingEntity;

/**
 * Shared reflection plumbing for the Mine Mine no Mi integration.
 * <p>
 * Like {@link MineMineNoMiBridge} and {@link MMNMUtils}, this class has no compile-time reference
 * to MMNM classes, so it is safe to load when MMNM is not installed.
 */
final class MmnmReflection {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Root package of every Mine Mine no Mi class. */
    static final String ROOT = "xyz.pixelatedw.mineminenomi.";

    /** Keys of the warnings already logged (see {@link #warnOnce}). */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private MmnmReflection() {}

    /**
     * Logs a warning only the first time {@code key} is seen. The ability screens read the same
     * abilities again on every opening (and the hotbar retries every second), so a failure that
     * always happens for one ability would otherwise fill the log.
     */
    static void warnOnce(String key, String format, Object... args) {
        if (WARNED.add(key)) {
            LOGGER.warn(format, args);
        }
    }

    /**
     * Invokes the first public method of {@code receiver} named {@code name} that accepts
     * {@code args}, silently ignoring failures.
     *
     * @return the method result, or {@code null} if the receiver is null or no call succeeded
     */
    static Object call(Object receiver, String name, Object... args) {
        return invoke(receiver, name, false, args);
    }

    /** Same as {@link #call}, but logs a warning (once per class and method) for failed invocations. */
    static Object callLogged(Object receiver, String name, Object... args) {
        return invoke(receiver, name, true, args);
    }

    private static Object invoke(Object receiver, String name, boolean log, Object... args) {
        if (receiver == null) return null;
        for (Method method : receiver.getClass().getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
            try {
                return method.invoke(receiver, args);
            } catch (InvocationTargetException e) {
                if (log) {
                    warnOnce("call:" + receiver.getClass().getName() + "." + name,
                            "call {}.{}() threw {}", receiver.getClass().getSimpleName(), name, e.getCause());
                }
            } catch (ReflectiveOperationException | IllegalArgumentException e) {
                if (log) {
                    warnOnce("call:" + receiver.getClass().getName() + "." + name,
                            "call {}.{}() failed: {}", receiver.getClass().getSimpleName(), name, e.toString());
                }
            }
        }
        return null;
    }

    /**
     * Reads an MMNM capability through its static {@code get(LivingEntity)} accessor.
     *
     * @param owner fully qualified name of the capability class
     * @return the capability instance (unwrapped from its optional), or {@code null}
     */
    static Object getCapability(String owner, LivingEntity entity) {
        try {
            Class<?> type = Class.forName(owner);
            Object value = type.getMethod("get", LivingEntity.class).invoke(null, entity);
            return unwrap(value);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    /** Unwraps an {@link Optional} (empty becomes {@code null}); other values are returned as is. */
    static Object unwrap(Object value) {
        return value instanceof Optional<?> optional ? optional.orElse(null) : value;
    }

    /**
     * Normalises a registry key: drops everything up to the FIRST {@code ':'}, lower-cases it
     * and keeps only {@code [a-z0-9]}. A {@code null} value becomes {@code ""}.
     */
    static String normalizeAfterFirstColon(String value) {
        if (value == null) return "";
        int colon = value.indexOf(':');
        return normalizeTail(value, colon);
    }

    /**
     * Normalises a registry key: drops everything up to the LAST {@code ':'}, lower-cases it
     * and keeps only {@code [a-z0-9]}. A {@code null} value becomes {@code ""}.
     */
    static String normalizeAfterLastColon(String value) {
        if (value == null) return "";
        int colon = value.lastIndexOf(':');
        return normalizeTail(value, colon);
    }

    private static String normalizeTail(String value, int colon) {
        if (colon >= 0) value = value.substring(colon + 1);
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
