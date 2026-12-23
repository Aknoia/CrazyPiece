package crazypiece.people;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import crazypiece.CrazyPiece;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** I personaggi con cui si parla: chi sono, che cosa offrono e chi li può raggiungere. */
public final class People {
    /** Quanto vicino bisogna stare per parlare. */
    public static final double REACH = 6;

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CrazyPiece.ID);
    public static final DeferredHolder<EntityType<?>, EntityType<Resident>> RESIDENT = TYPES.register("resident",
            () -> EntityType.Builder.of(Resident::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10)
                    .fireImmune().build("resident"));
    /** Una specie per ogni tipo di combattente. */
    public static final Map<Fighter.Kind, DeferredHolder<EntityType<?>, EntityType<Fighter>>> FIGHTERS = new EnumMap<>(Fighter.Kind.class);
    public static final DeferredHolder<EntityType<?>, EntityType<Bullet>> BULLET = TYPES.register("bullet",
            () -> EntityType.Builder.<Bullet>of(Bullet::new, MobCategory.MISC).sized(0.15f, 0.15f).clientTrackingRange(4).updateInterval(10).build("bullet"));
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);
    /** Lo usano solo i combattenti: in mano a un giocatore non spara. */
    public static final DeferredItem<Item> RIFLE = ITEMS.registerSimpleItem("rifle", new Item.Properties().stacksTo(1));

    static {
        for (Fighter.Kind kind : Fighter.Kind.values()) {
            FIGHTERS.put(kind, TYPES.register(kind.id(), () -> EntityType.Builder.<Fighter>of((type, level) -> new Fighter(type, level, kind), MobCategory.MISC)
                    .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8).build(kind.id())));
        }
    }

    private static final Map<Job, List<Talk>> TALKS = new EnumMap<>(Job.class);

    private People() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        TYPES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(RESIDENT.get(), Mob.createMobAttributes().build());
            FIGHTERS.forEach((kind, type) -> event.put(type.get(), kind.attributes()));
        });
        gameBus.addListener(VillagePeople::hideFromWanted);
        gameBus.addListener((ModifyCustomSpawnersEvent event) -> {
            if (event.getLevel().dimension() != Level.OVERWORLD) return;
            event.addCustomSpawner(new VillagePeople());
            event.addCustomSpawner(new Patrols());
        });
    }

    public static void addTalk(Job job, Talk talk) {
        TALKS.computeIfAbsent(job, key -> new ArrayList<>()).add(talk);
    }

    private static List<Talk> talks(Resident resident) {
        return TALKS.getOrDefault(resident.job(), List.of());
    }

    static List<Choice> choices(ServerPlayer player, Resident resident) {
        return talks(resident).stream().flatMap(talk -> talk.choices(player, resident).stream()).toList();
    }

    /** Fa ciò che quella scelta promette. Si ricalcola adesso: fra il disegno del pulsante e il clic può essere cambiato tutto. */
    public static void choose(ServerPlayer player, Resident resident, String id) {
        choices(player, resident).stream().filter(choice -> choice.id().equals(id) && choice.locked().isEmpty()).findFirst().ifPresent(choice -> choice.action().run());
    }

    public static List<Good> goods(ServerPlayer player, Resident resident) {
        return talks(resident).stream().flatMap(talk -> talk.goods(player, resident).stream()).toList();
    }

    /** Il personaggio con quell'id, solo se il giocatore gli può parlare. Ogni richiesta del client passa da qui. */
    public static Optional<Resident> near(ServerPlayer player, int id) {
        return player.level().getEntity(id) instanceof Resident resident && resident.isAlive() && player.isAlive() && !player.isSpectator()
                && player.distanceToSqr(resident) <= REACH * REACH ? Optional.of(resident) : Optional.empty();
    }

    /** @param opening vero apre la schermata; falso aggiorna quella già aperta */
    public static void show(ServerPlayer player, Resident resident, boolean opening) {
        Component greeting = talks(resident).stream().flatMap(talk -> talk.greeting(player, resident).stream()).findFirst()
                .orElseGet(() -> resident.job().shown().greeting());
        var lines = choices(player, resident).stream()
                .map(choice -> new ResidentView.Line(choice.id(), choice.about(), choice.button(), choice.locked(), choice.hold())).toList();
        PacketDistributor.sendToPlayer(player, new ResidentView(resident.getId(), opening, greeting, goods(player, resident), lines));
    }

    /** {@code personaggio <lavoro>}: ne mette uno dove ti trovi. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("personaggio").then(Commands.argument("lavoro", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(Arrays.stream(Job.values()).map(Job::getSerializedName), builder))
                .executes(context -> {
                    String name = StringArgumentType.getString(context, "lavoro");
                    var job = Arrays.stream(Job.values()).filter(each -> each.getSerializedName().equals(name)).findFirst();
                    if (job.isEmpty()) {
                        context.getSource().sendFailure(Component.translatable("message.crazypiece.no_job", name));
                        return 0;
                    }
                    var source = context.getSource();
                    Resident.place(source.getLevel(), job.get(), source.getPosition(), source.getRotation().y);
                    source.sendSuccess(() -> job.get().title(), true);
                    return 1;
                }));
    }
}
