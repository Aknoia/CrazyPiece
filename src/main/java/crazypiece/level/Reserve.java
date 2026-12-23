package crazypiece.level;

import com.mojang.serialization.Codec;
import crazypiece.data.SavedData;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Ciò che le tecniche consumano e che torna col tempo. Si salva quando sarà di nuovo piena, non quanta ne resta: così non
 * serve aggiornarla e inviarla a ogni tick. Chi non ha l'attributo, come i mob, non ne ha bisogno.
 */
public enum Reserve {
    VIGOR("vigor", Stat.Custom.MAX_VIGOR, 400),
    SPIRIT("spirit", Stat.Custom.MAX_SPIRIT, 1200);

    private final Holder<Attribute> max;
    private final int rechargeTicks;
    private final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> fullAt;

    /** @param rechargeTicks da vuota a piena, a ogni livello */
    Reserve(String name, Holder<Attribute> max, int rechargeTicks) {
        this.max = max;
        this.rechargeTicks = rechargeTicks;
        this.fullAt = SavedData.register(name + "_full_at", () -> 0L, Codec.LONG, ByteBufCodecs.VAR_LONG);
    }

    static void load() {}

    /** Quanta ne resta, da 0 a 1. */
    public float fraction(LivingEntity owner) {
        return 1 - (float) missingTicks(owner) / rechargeTicks;
    }

    public double left(LivingEntity owner) {
        return owner.getAttributes().hasAttribute(max) ? owner.getAttributeValue(max) * fraction(owner) : Double.MAX_VALUE;
    }

    /** Consuma la riserva solo se basta. */
    public boolean spend(LivingEntity owner, double amount) {
        if (left(owner) < amount) return false;
        drain(owner, amount, 0);
        return true;
    }

    /**
     * Consuma anche l'ultima goccia.
     *
     * @param pause tick di ricarica da annullare: chi tiene accesa una tecnica intanto non recupera
     * @return falso se la riserva adesso è vuota
     */
    public boolean drain(LivingEntity owner, double amount, int pause) {
        if (!owner.getAttributes().hasAttribute(max)) return true;
        int cost = Mth.ceil(amount / owner.getAttributeValue(max) * rechargeTicks) + pause;
        int missing = Math.min(missingTicks(owner) + cost, rechargeTicks);
        owner.setData(fullAt, owner.level().getGameTime() + missing);
        return missing < rechargeTicks;
    }
    private int missingTicks(LivingEntity owner) {
        long full = owner.getExistingData(fullAt).orElse(0L);
        return (int) Mth.clamp(full - owner.level().getGameTime(), 0, rechargeTicks);
    }
}
