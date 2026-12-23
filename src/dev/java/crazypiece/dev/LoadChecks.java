package crazypiece.dev;

import crazypiece.fruit.bane.BaneFx;
import crazypiece.fruit.bara.BaraFx;
import crazypiece.fruit.beta.BetaFx;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import crazypiece.fruit.bomu.BomuFx;
import net.minecraft.client.CameraType;
import crazypiece.CrazyPiece;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.doku.DokuFx;
import crazypiece.fruit.doru.DoruFx;
import net.minecraft.world.entity.EntityType;
import crazypiece.people.Fighter;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import com.mojang.authlib.GameProfile;
import crazypiece.fruit.gasu.GasuFx;
import crazypiece.fruit.gomu.GomuFx;
import crazypiece.fruit.goro.GoroFx;
import crazypiece.haki.HakiFx;
import crazypiece.fruit.hie.HieFx;
import crazypiece.bounty.Issuer;
import net.minecraft.world.item.ItemStack;
import crazypiece.fruit.kira.KiraFx;
import crazypiece.fruit.kiro.KiroFx;
import crazypiece.fruit.leopard.LeopardFx;
import crazypiece.fruit.mera.MeraFx;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import crazypiece.fruit.moku.MokuFx;
import crazypiece.move.MoveUse;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import crazypiece.fruit.numa.NumaFx;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.ope.OpeFx;
import crazypiece.people.People;
import crazypiece.bounty.Poster;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import crazypiece.fruit.ope.Room;
import crazypiece.fruit.sube.SubeFx;
import crazypiece.fruit.suna.SunaFx;
import crazypiece.fruit.supa.SupaFx;
import crazypiece.fruit.toge.TogeFx;
import net.minecraft.world.phys.Vec3;
import crazypiece.fruit.yuki.YukiFx;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.UUID;

/**
 * Quanto pesa ogni effetto, con {@code gradlew runCheckLoad}. Da lanciare da solo e senza limite di fotogrammi: scrive nel
 * log il tempo per fotogramma di ogni effetto, visto da cinque blocchi. Con {@code -Pload=mera/hiken,mera/entei} prova solo
 * quelli, e dopo averli misurati li ripete al rallentatore salvando le immagini. Con {@code -Pload=ope/} misura una cartella,
 * con {@code states} ciò che la mod disegna da sé, come la Room e le forme.
 */
final class LoadChecks extends Checks {
    private static final List<String> ONLY = Arrays.stream(System.getProperty("crazypiece.load", "").split(","))
            .filter(name -> !name.isEmpty()).toList();
    private static final int SLOT = 34;
    /** Sotto i 60 fotogrammi al secondo l'occhio se ne accorge. */
    private static final double BUDGET = 1000 / 60.0;
    private static final Set<FxCue> HELD = Set.of(HakiFx.UNCONSCIOUS, HakiFx.EMISSION_CHARGE, HakiFx.CONQUEROR_CHARGE,
            HakiFx.KING_COAT, MeraFx.CHARGE, MeraFx.ENTEI_CHARGE, MeraFx.KYOKAEN, MeraFx.HIGAN,
            GoroFx.VARI_CHARGE, GoroFx.EL_THOR_CHARGE, GoroFx.AMARU,
            HieFx.ICE_AGE_CHARGE, HieFx.FROZEN, HieFx.FROZEN_BALL, HieFx.PARTISAN_CHARGE, HieFx.PHEASANT_BEAK_CHARGE,
            GomuFx.PISTOL_CHARGE, GomuFx.GATLING, GomuFx.BAZOOKA_CHARGE, GomuFx.FUSEN, GomuFx.GIGANT_PISTOL_CHARGE, GomuFx.KONG_GUN_CHARGE,
            GomuFx.GEAR_SECOND_AURA, GomuFx.GEAR_FOURTH_AURA,
            LeopardFx.POUNCE_CHARGE, LeopardFx.BITE, LeopardFx.TAIL_GRIP,
            OpeFx.ROOM_CHARGE, OpeFx.TAKT, OpeFx.GAMMA_KNIFE_CHARGE,
            KiraFx.BRILLIANT_PUNK_CHARGE,
            BomuFx.BREEZE_BREATH_BOMB, BomuFx.BLAST_FISTS,
            SupaFx.SPIDER, SupaFx.SPARKLING_DAISY_CHARGE, SupaFx.SPIRAL_HOLLOW, SupaFx.ATOMIC_SPURT_CHARGE,
            TogeFx.DOUBLE_STINGER, TogeFx.SEWING_STINGER, TogeFx.STINGER_HEDGEHOG, TogeFx.STINGER_FLAIL_CHARGE,
            BaneFx.SPRING_SNIPE_CHARGE, BaneFx.SPRING_HOPPER, BaneFx.SPRING_DEATH_KNOCK_CHARGE,
            KiroFx.CRESCENDO_STONE,
            BaraFx.BARA_FESTIVAL,
            GasuFx.KARAKUNI, GasuFx.BLUE_SWORD, GasuFx.MIOK_GAS_CHARGE, GasuFx.GASTILLE_CHARGE,
            MokuFx.WHITE_VINE, MokuFx.WHITE_LAUNCHER_CHARGE,
            YukiFx.KAMAKURA_JUSSOUSHI_CHARGE, YukiFx.SNOW_EMBRACE, YukiFx.MANNEN_YUKI_CHARGE,
            DoruFx.CANDLE_JACKET_CHARGE, DoruFx.DORU_BALL, DoruFx.WAXED, DoruFx.CANDLE_SERVICE_CHARGE,
            DokuFx.HYDRA_CHARGE, DokuFx.DOKU_FUGU, DokuFx.DOKU_GUMO, DokuFx.DEMON,
            SunaFx.DRY_HAND, SunaFx.SABLES_CHARGE, SunaFx.GROUND_DEATH_CHARGE, SunaFx.DESERT_GIRASOLE_CHARGE, SunaFx.SABLES_PESADO_CHARGE,
            BetaFx.BETA_METEORA_CHARGE, BetaFx.BETA_LAUNCHER,
            NumaFx.BOTTOMLESS_SWAMP_CHARGE, NumaFx.SWAMP_SWALLOW, NumaFx.NUMA_GATLING);

    private static final List<FxCue> LASTING = List.of(GasuFx.GAS_CLOUD, YukiFx.BLIZZARD, DokuFx.POOL, DokuFx.TEAR_GAS, SunaFx.STORM, SunaFx.QUICKSAND,
            SunaFx.BARREN, NumaFx.SWAMP);

    /** Li scrive il thread di disegno, li legge quello del server quando la finestra è chiusa. */
    private final List<Double> frames = new ArrayList<>();
    private volatile boolean measuring;
    private long last;

    LoadChecks() {
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre event) -> {
            long now = System.nanoTime();
            if (measuring) synchronized (frames) {
                frames.add((now - last) / 1e6);
            }
            last = now;
        });
    }

    @Override
    void planFirstRun() {
        then(1, this::prepare);
        measure("empty", SLOT, () -> {}, () -> {});
        measure("empty", SLOT, () -> {}, () -> {});
        if (!ONLY.isEmpty()) {
            List<FxCue> cues = Stream.of(HakiFx.ALL, MeraFx.ALL, GoroFx.ALL, HieFx.ALL, GomuFx.ALL, LeopardFx.ALL, OpeFx.ALL, SubeFx.ALL, KiraFx.ALL, BomuFx.ALL, SupaFx.ALL, TogeFx.ALL, BaneFx.ALL, KiroFx.ALL, BaraFx.ALL, GasuFx.ALL, MokuFx.ALL, YukiFx.ALL, DoruFx.ALL, DokuFx.ALL, SunaFx.ALL, BetaFx.ALL, NumaFx.ALL).flatMap(Arrays::stream)
                    .filter(cue -> ONLY.contains(cue.id().getPath())).toList();
            for (int pass = 0; pass < 2; pass++) cues.forEach(cue -> one(cue, ""));
            cues.forEach(this::replay);
            // Una cartella intera, come "ope/", si misura e basta.
            Stream.of(HakiFx.ALL, MeraFx.ALL, GoroFx.ALL, HieFx.ALL, GomuFx.ALL, LeopardFx.ALL, OpeFx.ALL, SubeFx.ALL, KiraFx.ALL, BomuFx.ALL, SupaFx.ALL, TogeFx.ALL, BaneFx.ALL, KiroFx.ALL, BaraFx.ALL, GasuFx.ALL, MokuFx.ALL, YukiFx.ALL, DoruFx.ALL, DokuFx.ALL, SunaFx.ALL, BetaFx.ALL, NumaFx.ALL).flatMap(Arrays::stream)
                    .filter(cue -> ONLY.contains(cue.id().getPath().replaceAll("/.*", "/"))).forEach(cue -> one(cue, ""));
            if (ONLY.contains("states")) states();
            if (ONLY.contains("zones")) zones();
            if (ONLY.contains("sculptures")) sculptures();
            if (ONLY.contains("posters")) posters();
            if (ONLY.contains("fighters")) fighters();
            end();
            return;
        }
        for (int pass = 1; pass <= 2; pass++) for (FxCue cue : HakiFx.ALL) one(cue, pass == 1 ? " (first)" : "");
        for (FxCue cue : MeraFx.ALL) one(cue, "");
        for (FxCue cue : GoroFx.ALL) one(cue, "");
        for (FxCue cue : HieFx.ALL) one(cue, "");
        for (FxCue cue : GomuFx.ALL) one(cue, "");
        for (FxCue cue : LeopardFx.ALL) one(cue, "");
        for (FxCue cue : OpeFx.ALL) one(cue, "");
        states();
        posters();
        fighters();
        for (FxCue cue : SubeFx.ALL) one(cue, "");
        for (FxCue cue : KiraFx.ALL) one(cue, "");
        for (FxCue cue : BomuFx.ALL) one(cue, "");
        for (FxCue cue : SupaFx.ALL) one(cue, "");
        for (FxCue cue : TogeFx.ALL) one(cue, "");
        for (FxCue cue : BaneFx.ALL) one(cue, "");
        for (FxCue cue : KiroFx.ALL) one(cue, "");
        for (FxCue cue : BaraFx.ALL) one(cue, "");
        for (FxCue cue : GasuFx.ALL) one(cue, "");
        for (FxCue cue : MokuFx.ALL) one(cue, "");
        for (FxCue cue : YukiFx.ALL) one(cue, "");
        for (FxCue cue : DoruFx.ALL) one(cue, "");
        for (FxCue cue : DokuFx.ALL) one(cue, "");
        for (FxCue cue : SunaFx.ALL) one(cue, "");
        for (FxCue cue : BetaFx.ALL) one(cue, "");
        for (FxCue cue : NumaFx.ALL) one(cue, "");
        zones();
        crowd("20 fainted", 20, HakiFx.UNCONSCIOUS, FxSlot.STATUS);
        crowd("4 coated kings", 4, HakiFx.KING_COAT, FxSlot.AURA);
        end();
    }

    /** Ciò che resta acceso a lungo e non è un effetto di Photon: lo disegna la mod. */
    private void states() {
        then(1, () -> {
            prepare(DevilFruit.OPE);
            camera(CameraType.THIRD_PERSON_BACK);
            MoveUse.press(player, move("room"));
        });
        then(34, () -> MoveUse.release(player));
        measure("state room", SLOT, () -> {}, () -> {
            check("the Room was open while measured: " + Room.of(player), Room.of(player) != null);
            var room = move("room");
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("cooldowns")));
            MoveUse.press(player, room);
            MoveUse.release(player);
        });
        for (Form form : new Form[]{Form.GEAR_SECOND, Form.LEOPARD_HYBRID, Form.LEOPARD_BEAST, Form.KIRA_DIAMOND, Form.BOMU_FISTS, Form.TOGE_DOPED, Form.BANE_LOADED, Form.KIRO_LIGHT, Form.BARA_CAR, Form.DORU_CHAMPION, Form.DOKU_DEMON}) {
            measure("state " + form.name().toLowerCase(Locale.ROOT), SLOT, () -> Forms.set(player, form), () -> {
                check(form + " was on while measured", Forms.of(player) == form);
                Forms.set(player, Form.NONE);
            });
        }
        // Pezzi, aculei e lame si disegnano solo su un giocatore: su un mob si misurerebbe il niente.
        for (FxCue cue : new FxCue[]{BaraFx.BARA_FESTIVAL, TogeFx.STINGER_HEDGEHOG, TogeFx.SEWING_STINGER, SupaFx.SPIDER, SupaFx.SPARKLING_DAISY_CHARGE, BaneFx.SPRING_HOPPER}) {
            onPlayer(cue, CameraType.THIRD_PERSON_BACK);
        }
        onPlayer(BaraFx.BARA_FESTIVAL, CameraType.FIRST_PERSON);
        then(1, () -> camera(CameraType.THIRD_PERSON_BACK));
        for (FxCue cue : new FxCue[]{HieFx.ICE_SABER, SupaFx.SPAR_BREAK, SupaFx.ATOMIC_SPURT}) {
            measure("player " + cue.id().getPath(), SLOT, () -> Blows.burst(player, cue, null, 1), () -> {});
        }
        then(1, () -> camera(CameraType.FIRST_PERSON));
        measure("two big ones together", SLOT, () -> {
            burst(HieFx.ICE_AGE);
            burst(GoroFx.EL_THOR);
        }, () -> {});
        measure("empty", SLOT, () -> {}, () -> {});
    }

    /** Dieci giocatori in vista, prima con la skin e poi scolpiti, due volte: la differenza è il peso delle sculture. */
    private void sculptures() {
        var players = new ArrayList<FakePlayer>();
        then(2, () -> {
            prepare(DevilFruit.LEOPARD);
            for (int i = 0; i < 10; i++) {
                FakePlayer body = seenRival("Body" + i, 5);
                DevilFruits.stackOf(DevilFruit.LEOPARD).finishUsingItem(level, body);
                body.moveTo(FLOOR.getX() + 0.5 + (i % 5 - 2) * 2.2, FLOOR.getY() + 1, FLOOR.getZ() + 5.5 + i / 5 * 3, 180, 0);
                players.add(body);
            }
        });
        then(40, () -> {});
        for (int pass = 0; pass < 3; pass++) {
            measure("10 skins", 100, () -> {}, () -> {});
            for (Form form : new Form[]{Form.LEOPARD_HYBRID, Form.LEOPARD_BEAST}) {
                then(1, () -> players.forEach(body -> Forms.set(body, form)));
                then(40, () -> {});
                measure("10 " + form.name().toLowerCase(Locale.ROOT), 100, () -> {},
                        () -> check("all ten were leopards", players.stream().allMatch(body -> Forms.of(body) == form)));
            }
            if (pass == 0) {
                then(1, () -> record("dieci_leopardi"));
                then(4, () -> file("record", false));
            }
            then(1, () -> players.forEach(body -> Forms.set(body, Form.NONE)));
            then(40, () -> {});
        }
        then(1, () -> players.forEach(this::leaveSeen));
    }

    /** Venti nubi e pozze insieme, viste da fuori e da dentro. Ripartono ogni secondo, come fa una zona vera. */
    private void zones() {
        for (int nearest : new int[]{6, -8}) {
            then(1, () -> prepare());
            measure("20 zones, " + (nearest > 0 ? "from outside" : "from inside"), 80, () -> Ongoing.start(age -> {
                if (age % 20 == 0) for (int i = 0; i < 20; i++) {
                    Vec3 at = Vec3.atBottomCenterOf(FLOOR).add((i % 5 - 2) * 4, 1.05, nearest + i / 5 * 4);
                    Fx.burst(level, LASTING.get(i % LASTING.size()), new FxAnchor.Point(at, 0, 0), null, 1);
                }
                return age >= 60;
            }), () -> {});
            then(40, () -> {});
        }
    }

    /** Cinquanta manifesti su un muro, tutti in vista e abbastanza vicini da averci le scritte. */
    private void posters() {
        BlockPos corner = FLOOR.offset(-5, 1, 7);
        Runnable wall = () -> fill(corner.south(), corner.offset(9, 4, 1), Blocks.STONE.defaultBlockState());
        then(1, () -> {
            prepare();
            wall.run();
        });
        measure("bare wall", 80, () -> {}, () -> {});
        then(1, () -> BlockPos.betweenClosed(corner, corner.offset(9, 4, 0)).forEach(at -> {
            level.setBlockAndUpdate(at, Poster.BLOCK.get().defaultBlockState());
            var stack = new ItemStack(Poster.ITEM.get());
            var profile = new GameProfile(UUID.nameUUIDFromBytes(at.toShortString().getBytes()), "Wanted_" + at.getX() + "_" + at.getY());
            stack.set(Poster.COMPONENT.get(), new Poster(profile, "", 30_000_000L + at.getX(), Issuer.WORLD_GOVERNMENT));
            level.getBlockEntity(at).applyComponentsFromItemStack(stack);
            level.sendBlockUpdated(at, level.getBlockState(at), level.getBlockState(at), 3);
        }));
        then(20, () -> {});
        measure("50 posters", 80, () -> {}, () -> record("manifesti_50"));
        then(4, () -> {
            file("record", false);
            fill(corner, corner.offset(9, 4, 1), Blocks.AIR.defaultBlockState());
        });
        then(5, () -> wall.run());
        measure("bare wall", 80, () -> {}, () -> {});
        then(1, () -> fill(corner, corner.offset(9, 4, 1), Blocks.AIR.defaultBlockState()));
    }

    /** Venti combattenti che si muovono, fra due giri con venti zombi: pesano poco se fanno come loro. */
    private void fighters() {
        moving("20 zombies", () -> EntityType.ZOMBIE);
        moving("20 fighters", () -> People.FIGHTERS.get(Fighter.Kind.MARINE_SOLDIER).get());
        moving("20 zombies again", () -> EntityType.ZOMBIE);
    }

    private void moving(String name, Supplier<EntityType<? extends Mob>> type) {
        var mobs = new ArrayList<Mob>();
        then(2, () -> {
            prepare();
            level.setDayTime(18000);
            for (int i = 0; i < 20; i++) {
                Mob mob = spawn(type.get(), 6 + i / 5 * 2);
                mob.moveTo(mob.getX() + (i % 5 - 2) * 1.8, mob.getY(), mob.getZ());
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.PATROL, null);
                mob.setNoAi(false);
                mobs.add(mob);
            }
        });
        // Prima misura buttata: il primo fotogramma carica i vestiti.
        then(20, () -> {});
        measure(name, 100, () -> {}, () -> {
            check(name + " were there while measured", mobs.stream().filter(Mob::isAlive).count() == 20);
            mobs.forEach(Mob::discard);
        });
    }

    /** Prima la misura, poi le immagini: salvarle durante la misura la falserebbe. */
    private void onPlayer(FxCue cue, CameraType view) {
        String name = "player " + cue.id().getPath() + (view.isFirstPerson() ? " first person" : "");
        then(4, () -> {
            prepare();
            camera(view);
        });
        measure(name, SLOT, () -> Fx.hold(player, FxSlot.MOVE, cue, FxPhase.LOOP, 1), () -> {
            check(name + " was on while measured", FxHolds.shows(player, FxSlot.MOVE, cue));
            record(name.replace('/', '_').replace(' ', '_'));
        });
        then(5, () -> {
            file("record", false);
            Fx.release(player, FxSlot.MOVE);
        });
    }

    private void end() {
        then(5, this::finish);
    }

    /** Quanto basta per vedere anche lo scoppio di ciò che vola a lungo. */
    private static int slot(FxCue cue) {
        return SLOT + cue.travelTicks();
    }

    private void replay(FxCue cue) {
        then(40, () -> {
            level.getServer().tickRateManager().setTickRate(8);
            record(cue.id().getPath().replace('/', '_'));
            if (HELD.contains(cue)) Fx.hold(player, FxSlot.MOVE, cue, FxPhase.LOOP, 1);
            else burst(cue);
        });
        then(slot(cue), () -> {
            file("record", false);
            Fx.release(player, FxSlot.MOVE);
            level.getServer().tickRateManager().setTickRate(20);
        });
    }

    private void burst(FxCue cue) {
        Vec3 from = Vec3.atBottomCenterOf(FLOOR).add(0, 2.6, 5);
        Fx.burst(level, cue, new FxAnchor.Point(from, 0, 0), from.add(0, 0, 4), 1);
    }

    private void one(FxCue cue, String note) {
        if (HELD.contains(cue)) {
            Mob[] mob = new Mob[1];
            measure(cue.id().getPath() + note, slot(cue), () -> {
                mob[0] = spawn(5);
                Fx.hold(mob[0], FxSlot.MOVE, cue, FxPhase.LOOP, 1);
            }, () -> mob[0].discard());
        } else {
            measure(cue.id().getPath() + note, slot(cue), () -> burst(cue), () -> {});
        }
    }

    private void crowd(String name, int count, FxCue cue, FxSlot slot) {
        List<Mob> mobs = new ArrayList<>();
        measure(name, SLOT, () -> {
            for (int i = 0; i < count; i++) {
                Mob mob = spawn(4 + i / 5 * 2);
                mob.moveTo(mob.getX() + (i % 5 - 2) * 1.8, mob.getY(), mob.getZ());
                Fx.hold(mob, slot, cue, FxPhase.LOOP, 1);
                mobs.add(mob);
            }
        }, () -> mobs.forEach(Mob::discard));
    }

    private void measure(String name, int ticks, Runnable start, Runnable end) {
        then(6, () -> {
            synchronized (frames) {
                frames.clear();
            }
            measuring = true;
            start.run();
        });
        then(ticks, () -> {
            measuring = false;
            end.run();
            double[] sorted;
            synchronized (frames) {
                sorted = frames.stream().mapToDouble(Double::doubleValue).sorted().toArray();
            }
            // Il peggiore di tutti può essere del sistema: conta anche quanti fotogrammi restano sopra il limite.
            LOGGER.info("LOAD {} | mean {} | p95 {} | worst {} | slow {} of {}", name, ms(Arrays.stream(sorted).average().orElse(0)),
                    ms(sorted[(int) (sorted.length * 0.95)]), ms(sorted[sorted.length - 1]),
                    Arrays.stream(sorted).filter(frame -> frame > BUDGET).count(), sorted.length);
        });
    }

    private static String ms(double value) {
        return "%.1f".formatted(value);
    }

    @Override
    void planSecondRun() {
        planFirstRun();
    }
}
