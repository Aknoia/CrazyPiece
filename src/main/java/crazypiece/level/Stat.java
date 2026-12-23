package crazypiece.level;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Locale;

/**
 * Le statistiche e quanto cresce ognuna per ogni TP speso. Agiscono solo attraverso attributi, anche quelle che
 * Minecraft non ha: così {@link #apply} è l'unico punto che le mette in gioco.
 */
public enum Stat implements StringRepresentable {
    STRENGTH(new Growth(Attributes.ATTACK_DAMAGE, 0.02, Operation.ADD_MULTIPLIED_BASE),
            new Growth(Attributes.ATTACK_KNOCKBACK, 0.02, Operation.ADD_VALUE)),
    RESISTANCE(new Growth(Attributes.MAX_HEALTH, 0.4, Operation.ADD_VALUE),
            new Growth(Attributes.ARMOR, 0.1, Operation.ADD_VALUE)),
    AGILITY(new Growth(Attributes.MOVEMENT_SPEED, 0.004, Operation.ADD_MULTIPLIED_BASE),
            new Growth(Attributes.JUMP_STRENGTH, 0.004, Operation.ADD_MULTIPLIED_BASE)),
    /** Alza entrambe le riserve: quella per stili e tecniche e quella dell'Haki. */
    SPIRIT(new Growth(Custom.MAX_VIGOR, 4, Operation.ADD_VALUE),
            new Growth(Custom.MAX_SPIRIT, 4, Operation.ADD_VALUE)),
    FRUIT_POWER(new Growth(Custom.FRUIT_POWER, 0.02, Operation.ADD_MULTIPLIED_BASE));

    static final StreamCodec<ByteBuf, Stat> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(Stat::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Stat::ordinal);
    /** È salvato nei mondi: cambiarlo lascerebbe attivi i modificatori vecchi. */
    private static final ResourceLocation MODIFIER = CrazyPiece.id("level");

    private final List<Growth> growths;

    Stat(Growth... growths) {
        this.growths = List.of(growths);
    }

    public List<Growth> growths() {
        return growths;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Quanto cresce un attributo per ogni TP. */
    public record Growth(Holder<Attribute> attribute, double perPoint, Operation operation) {
        public double at(int points) {
            return perPoint * points;
        }
    }

    /** Gli attributi che Minecraft non ha. Li possiedono solo i giocatori. */
    static final class Custom {
        private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, CrazyPiece.ID);

        static final DeferredHolder<Attribute, Attribute> MAX_VIGOR = create("max_vigor", 100, 10000);
        static final DeferredHolder<Attribute, Attribute> MAX_SPIRIT = create("max_spirit", 100, 10000);
        /** Moltiplica il danno delle mosse del frutto. */
        static final DeferredHolder<Attribute, Attribute> FRUIT_POWER = create("fruit_power", 1, 100);

        private Custom() {}

        private static DeferredHolder<Attribute, Attribute> create(String name, double initial, double max) {
            return ATTRIBUTES.register(name, () ->
                    new RangedAttribute("attribute.name.crazypiece." + name, initial, 0, max).setSyncable(true));
        }
    }

    static void register(IEventBus modBus) {
        Custom.ATTRIBUTES.register(modBus);
        modBus.addListener((EntityAttributeModificationEvent event) ->
                Custom.ATTRIBUTES.getEntries().forEach(attribute -> event.add(EntityType.PLAYER, attribute)));
    }

    /**
     * Allinea gli attributi ai TP spesi; ripeterlo non cambia nulla. I modificatori si salvano, perché all'ingresso Minecraft
     * riduce la vita al massimo che trova in quel momento.
     */
    public static void apply(ServerPlayer player) {
        StatPoints points = StatPoints.valid(player);
        for (Stat stat : values()) {
            for (Growth growth : stat.growths) {
                player.getAttribute(growth.attribute).addOrReplacePermanentModifier(
                        new AttributeModifier(MODIFIER, growth.at(points.in(stat)), growth.operation));
            }
        }
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }
}
