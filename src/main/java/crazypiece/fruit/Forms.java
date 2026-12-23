package crazypiece.fruit;

import crazypiece.combat.Ongoing;
import crazypiece.data.SavedData;
import crazypiece.fx.Fx;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * La forma di ognuno. La conosce chiunque veda quel corpo e non si salva: finisce da sola con la morte, l'uscita, il mare e
 * la perdita del frutto.
 */
public final class Forms {
    private static final StreamCodec<ByteBuf, Form> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> Form.values()[id], Form::ordinal);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Form>> TYPE =
            SavedData.registerVisible("form", () -> Form.NONE, STREAM_CODEC);

    private Forms() {}

    /** Da chiamare all'avvio, perché il dato si registri in tempo. */
    static void register() {}

    public static Form of(LivingEntity owner) {
        return owner.getExistingData(TYPE).orElse(Form.NONE);
    }

    public static void set(LivingEntity owner, Form form) {
        Form before = of(owner);
        if (before == form) return;
        for (Form.Boost boost : before.boosts) {
            var attribute = owner.getAttribute(boost.attribute());
            if (attribute != null) attribute.removeModifier(boost.change());
        }
        for (Form.Boost boost : form.boosts) {
            var attribute = owner.getAttribute(boost.attribute());
            if (attribute != null) attribute.addOrUpdateTransientModifier(boost.change());
        }
        owner.setData(TYPE, form);
        if (form.aura == null) Fx.release(owner, FxSlot.FORM);
        else Fx.hold(owner, FxSlot.FORM, form.aura, FxPhase.LOOP, 1);
        if (form != Form.NONE) Ongoing.start(age -> {
            if (of(owner) != form) return true;
            if (age < form.ticks && canKeep(owner) && form.life.goesOn(owner, age)) return false;
            set(owner, Form.NONE);
            return true;
        });
        before.life.end(owner);
    }

    /** Un mob non ha un frutto da perdere: gli basta essere vivo. */
    private static boolean canKeep(LivingEntity owner) {
        return owner.isAlive() && !owner.isRemoved() && (!(owner instanceof Player) || DevilFruit.isActive(owner));
    }
}
