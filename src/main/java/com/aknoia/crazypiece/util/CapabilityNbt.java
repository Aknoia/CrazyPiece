package com.aknoia.crazypiece.util;

import java.lang.reflect.Method;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.CapabilityProvider;

/**
 * Reads and writes the capability data of an entity (what Forge saves under {@code ForgeCaps})
 * without saving or loading the whole entity. Used to reach other mods' data by NBT key only.
 * <p>
 * Uses Forge's protected {@code CapabilityProvider.serializeCaps/deserializeCaps} through
 * reflection. If they cannot be found, reading falls back to saving the whole entity and
 * writing is refused (logged once).
 */
public final class CapabilityNbt {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FORGE_CAPS = "ForgeCaps";

    private static final Method SERIALIZE = find("serializeCaps");
    private static final Method DESERIALIZE = find("deserializeCaps", CompoundTag.class);

    private CapabilityNbt() {}

    private static Method find(String name, Class<?>... params) {
        try {
            Method m = CapabilityProvider.class.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("CapabilityProvider.{} not found: falling back to full entity NBT", name, e);
            return null;
        }
    }

    /** All capability data of the entity, keyed by capability id (never null). */
    public static CompoundTag read(Entity entity) {
        if (SERIALIZE != null) {
            try {
                Object tag = SERIALIZE.invoke(entity);
                return tag instanceof CompoundTag c ? c : new CompoundTag();
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.warn("Could not read the capabilities of {}", entity, e);
            }
        }
        return entity.saveWithoutId(new CompoundTag()).getCompound(FORGE_CAPS);
    }

    /** The data of one capability (e.g. {@code hakminepiece:player_variables}); empty if absent. */
    public static CompoundTag read(Entity entity, String capabilityId) {
        return read(entity).getCompound(capabilityId);
    }

    /**
     * Reloads only the capabilities present in {@code changedCaps} (same layout as
     * {@link #read(Entity)}); the rest of the entity is untouched.
     *
     * @return false if it could not be done
     */
    public static boolean write(Entity entity, CompoundTag changedCaps) {
        if (DESERIALIZE == null) return false;
        try {
            DESERIALIZE.invoke(entity, changedCaps);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not write the capabilities of {}", entity, e);
            return false;
        }
    }
}
