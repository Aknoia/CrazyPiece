package crazypiece.haki;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.CrazyPiece;
import crazypiece.combat.Hits;
import crazypiece.combat.Helpless;
import crazypiece.data.SavedData;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import crazypiece.level.Experience;
import crazypiece.level.Reserve;
import crazypiece.level.Stat;
import crazypiece.level.StatPoints;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.EnumSet;
import java.util.Set;

/**
 * L'Ambizione di qualcuno: quali tipi ha risvegliato e fino a quando è esaurita o scossa, in tempo del mondo. Si paga con
 * {@link Reserve#SPIRIT}. Quali tipi tiene accesi è un dato a parte, perché lo vede chiunque e non si salva.
 */
public record Haki(Set<HakiType> awakened, long exhaustedUntil, long shakenUntil) {
    /** Nel capitolo 786 Rufy resta dieci minuti senza Ambizione dopo il Gear 4. Qui trenta secondi, o la lotta finisce. */
    private static final int EXHAUSTION_TICKS = 600;
    private static final int UPKEEP_INTERVAL = 20;
    /** Spirito al secondo in più per tenere pronta la distruzione interna. */
    private static final double INTERNAL_UPKEEP = 0.5;
    /** Il rivestimento del Re colpisce senza toccare, capitolo 1010. */
    private static final AttributeModifier KING_REACH =
            new AttributeModifier(CrazyPiece.id("conqueror_coat"), 2, AttributeModifier.Operation.ADD_VALUE);

    private static final Haki NONE = new Haki(Set.of(), 0, 0);
    private static final Codec<Haki> CODEC = RecordCodecBuilder.create(haki -> haki.group(
            HakiType.SET_CODEC.fieldOf("awakened").forGetter(Haki::awakened),
            Codec.LONG.fieldOf("exhausted_until").forGetter(Haki::exhaustedUntil),
            Codec.LONG.fieldOf("shaken_until").forGetter(Haki::shakenUntil)).apply(haki, Haki::new));
    private static final StreamCodec<ByteBuf, Haki> STREAM_CODEC = StreamCodec.composite(
            HakiType.SET_STREAM_CODEC, Haki::awakened, ByteBufCodecs.VAR_LONG, Haki::exhaustedUntil,
            ByteBufCodecs.VAR_LONG, Haki::shakenUntil, Haki::new);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Haki>> TYPE =
            SavedData.register("haki", () -> NONE, CODEC, STREAM_CODEC);
    /**
     * Ciò che è acceso adesso.
     *
     * @param internal la distruzione interna: scorre sopra l'Armatura, quindi senza di lei non può esistere
     */
    private record Active(Set<HakiType> types, boolean internal) {
        private static final Active NOTHING = new Active(Set.of(), false);
        private static final StreamCodec<ByteBuf, Active> STREAM_CODEC = StreamCodec.composite(
                HakiType.SET_STREAM_CODEC, Active::types, ByteBufCodecs.BOOL, Active::internal, Active::new);

        private Active {
            internal &= types.contains(HakiType.ARMAMENT);
        }
    }

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Active>> ACTIVE =
            SavedData.registerVisible("haki_active", () -> Active.NOTHING, Active.STREAM_CODEC);

    static void load() {}

    private static Haki of(LivingEntity owner) {
        return owner.getExistingData(TYPE).orElse(NONE);
    }

    /** Sul client si conosce solo la propria. */
    public static boolean knows(LivingEntity owner, HakiType type) {
        return of(owner).awakened.contains(type);
    }

    /** Vero per chi la tiene accesa adesso. Lo sa anche il client, di chiunque. */
    public static boolean isActive(LivingEntity owner, HakiType type) {
        return active(owner).contains(type);
    }

    public static Set<HakiType> active(LivingEntity owner) {
        return owner.getExistingData(ACTIVE).orElse(Active.NOTHING).types;
    }

    /** Vero per chi fa scorrere la distruzione interna sopra l'Armatura. Lo sa anche il client, di chiunque. */
    public static boolean isInternal(LivingEntity owner) {
        return owner.getExistingData(ACTIVE).orElse(Active.NOTHING).internal;
    }

    /** Tick prima di poter usare di nuovo l'Ambizione; 0 se non è esaurita. */
    public static int exhaustedTicks(LivingEntity owner) {
        return (int) Math.max(of(owner).exhaustedUntil - owner.level().getGameTime(), 0);
    }

    /** Vero per chi ha perso la calma: la Percezione gli serve a poco. */
    public static boolean isShaken(LivingEntity owner) {
        return of(owner).shakenUntil > owner.level().getGameTime();
    }

    /**
     * Quanto è forte la sua volontà, per decidere uno scontro: livello e TP in Spirito per un giocatore, da 1 a 100. Gli altri
     * contano per la loro vita massima: uno zombi 5, un enderman 10, un golem di ferro 25, il Warden 125.
     */
    public static double strength(LivingEntity who) {
        return who instanceof Player player ? Experience.of(player).level() + StatPoints.of(player).in(Stat.SPIRIT)
                : who.getMaxHealth() / 4;
    }

    static void awaken(LivingEntity owner, HakiType type) {
        Haki before = of(owner);
        var awakened = EnumSet.of(type);
        awakened.addAll(before.awakened);
        owner.setData(TYPE, new Haki(Set.copyOf(awakened), before.exhaustedUntil, before.shakenUntil));
    }

    static void forget(LivingEntity owner) {
        stop(owner);
        owner.removeData(TYPE);
    }

    static void recover(LivingEntity owner) {
        owner.setData(TYPE, new Haki(of(owner).awakened, 0, 0));
    }

    static void shake(LivingEntity owner, int ticks) {
        Haki before = of(owner);
        owner.setData(TYPE, new Haki(before.awakened, before.exhaustedUntil, owner.level().getGameTime() + ticks));
    }

    static void toggle(LivingEntity owner, HakiType type) {
        setActive(owner, type, !isActive(owner, type));
    }

    /** Accende o spegne la distruzione interna; senza Armatura non parte. */
    static void toggleInternal(LivingEntity owner) {
        if (!isActive(owner, HakiType.ARMAMENT)) {
            tell(owner, "message.crazypiece.haki.needs_armament");
            return;
        }
        boolean on = !isInternal(owner);
        owner.setData(ACTIVE, new Active(active(owner), on));
        if (on) burst(owner, HakiFx.INTERNAL_COAT);
    }

    private static void setActive(LivingEntity owner, HakiType type, boolean on) {
        if (isActive(owner, type) == on) return;
        var active = EnumSet.noneOf(HakiType.class);
        active.addAll(active(owner));
        if (on) active.add(type);
        else active.remove(type);
        owner.setData(ACTIVE, new Active(Set.copyOf(active), isInternal(owner)));

        if (on) burst(owner, switch (type) {
            case OBSERVATION -> HakiFx.OBSERVATION;
            case ARMAMENT -> HakiFx.COAT;
            case CONQUEROR -> HakiFx.KING_COAT_START;
        });
        if (type != HakiType.CONQUEROR) return;
        var reach = owner.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (on) {
            Fx.hold(owner, FxSlot.AURA, HakiFx.KING_COAT, FxPhase.LOOP, 1);
            if (reach != null) reach.addOrUpdateTransientModifier(KING_REACH);
        } else {
            Fx.release(owner, FxSlot.AURA);
            if (reach != null) reach.removeModifier(KING_REACH.id());
        }
    }

    private static void stop(LivingEntity owner) {
        for (HakiType type : active(owner)) setActive(owner, type, false);
    }

    /** Una tecnica: parte solo se lo Spirito basta. */
    static boolean pay(LivingEntity owner, double spirit) {
        if (Reserve.SPIRIT.spend(owner, spirit)) return true;
        tell(owner, "message.crazypiece.haki.not_enough");
        return false;
    }

    private static void tell(LivingEntity owner, String message) {
        if (owner instanceof Player player) player.displayClientMessage(Component.translatable(message), true);
    }

    /** Ciò che si consuma tenendo accesa l'Ambizione: può svuotare la riserva, e allora si spegne tutto. */
    static void drain(LivingEntity owner, double spirit) {
        drain(owner, spirit, 0);
    }

    private static void drain(LivingEntity owner, double spirit, int pause) {
        if (!Reserve.SPIRIT.drain(owner, spirit, pause)) exhaust(owner);
    }

    /** Spegne tutto e per un po' non si può riaccendere. */
    public static void exhaust(LivingEntity owner) {
        stop(owner);
        Haki before = of(owner);
        owner.setData(TYPE, new Haki(before.awakened, owner.level().getGameTime() + EXHAUSTION_TICKS, before.shakenUntil));
        burst(owner, HakiFx.EXHAUSTED);
    }

    static void tick(LivingEntity owner) {
        Set<HakiType> active = active(owner);
        if (active.isEmpty()) return;
        if (!owner.isAlive() || Helpless.is(owner)) {
            stop(owner);
        } else if (owner.tickCount % UPKEEP_INTERVAL == 0) {
            double upkeep = isInternal(owner) ? INTERNAL_UPKEEP * UPKEEP_INTERVAL / 20 : 0;
            for (HakiType type : active) upkeep += type.upkeep() * UPKEEP_INTERVAL / 20;
            drain(owner, upkeep, UPKEEP_INTERVAL);
        }
    }

    static void burst(LivingEntity owner, FxCue cue) {
        Fx.burst(Hits.level(owner), cue, new FxAnchor.Body(owner.getId()), null, 1);
    }
}
