package crazypiece.fruit;

import net.neoforged.neoforge.attachment.AttachmentType;
import crazypiece.fruit.bane.BaneBody;
import crazypiece.fruit.bane.BaneMoves;
import crazypiece.fruit.bara.BaraBody;
import crazypiece.fruit.bara.BaraMoves;
import crazypiece.fruit.beta.BetaBody;
import crazypiece.fruit.beta.BetaMoves;
import crazypiece.fruit.bomu.BomuBody;
import crazypiece.fruit.bomu.BomuMoves;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.registries.DeferredHolder;
import crazypiece.fruit.doku.DokuBody;
import crazypiece.fruit.doku.DokuMoves;
import crazypiece.fruit.doru.DoruBody;
import crazypiece.fruit.doru.DoruMoves;
import crazypiece.fruit.mera.FireBody;
import crazypiece.fruit.gasu.GasuBody;
import crazypiece.fruit.gasu.GasuMoves;
import crazypiece.fruit.gomu.GomuBody;
import crazypiece.fruit.gomu.GomuMoves;
import crazypiece.fruit.goro.GoroBody;
import crazypiece.fruit.goro.GoroMoves;
import crazypiece.fruit.hie.HieBody;
import crazypiece.fruit.hie.HieMoves;
import net.neoforged.bus.api.IEventBus;
import crazypiece.fruit.kira.KiraBody;
import crazypiece.fruit.kira.KiraMoves;
import crazypiece.fruit.kiro.KiroBody;
import crazypiece.fruit.kiro.KiroMoves;
import crazypiece.fruit.leopard.LeopardBody;
import crazypiece.fruit.leopard.LeopardMoves;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.fruit.mera.MeraMoves;
import crazypiece.fruit.moku.MokuBody;
import crazypiece.fruit.moku.MokuMoves;
import crazypiece.move.Move;
import crazypiece.move.MoveSource;
import crazypiece.move.Moves;
import org.jetbrains.annotations.Nullable;
import crazypiece.fruit.numa.NumaBody;
import crazypiece.fruit.numa.NumaMoves;
import crazypiece.fruit.ope.OpeBody;
import crazypiece.fruit.ope.OpeMoves;
import net.minecraft.world.entity.player.Player;
import crazypiece.data.SavedData;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import crazypiece.fruit.sube.SubeBody;
import crazypiece.fruit.sube.SubeMoves;
import crazypiece.fruit.suna.SunaBody;
import crazypiece.fruit.suna.SunaMoves;
import crazypiece.fruit.supa.SupaBody;
import crazypiece.fruit.supa.SupaMoves;
import crazypiece.fruit.toge.TogeBody;
import crazypiece.fruit.toge.TogeMoves;
import crazypiece.fruit.yuki.YukiBody;
import crazypiece.fruit.yuki.YukiMoves;

import java.util.function.Consumer;
import java.util.HashSet;
import java.util.List;

/** Il potere preso mangiando un frutto. Uno solo per giocatore, e resta dopo la morte. */
public enum DevilFruit implements StringRepresentable {
    MERA("mera", "mera_mera_no_mi", 0xFFFF8A3D, MeraMoves.ALL, FireBody::register),
    GORO("goro", "goro_goro_no_mi", 0xFF6FC8FF, GoroMoves.ALL, GoroBody::register),
    HIE("hie", "hie_hie_no_mi", 0xFFA9DDF0, HieMoves.ALL, HieBody::register),
    GOMU("gomu", "gomu_gomu_no_mi", 0xFFFF6B5E, GomuMoves.ALL, GomuBody::register),
    LEOPARD("leopard", "neko_neko_no_mi_leopard", 0xFFE3AE48, LeopardMoves.ALL, LeopardBody::register),
    OPE("ope", "ope_ope_no_mi", 0xFF5CC8E8, OpeMoves.ALL, OpeBody::register),
    SUBE("sube", "sube_sube_no_mi", 0xFFFFF1E0, SubeMoves.ALL, SubeBody::register),
    KIRA("kira", "kira_kira_no_mi", 0xFF7FE8D0, KiraMoves.ALL, KiraBody::register),
    BOMU("bomu", "bomu_bomu_no_mi", 0xFFF2E25C, BomuMoves.ALL, BomuBody::register),
    SUPA("supa", "supa_supa_no_mi", 0xFFAEB8C4, SupaMoves.ALL, SupaBody::register),
    TOGE("toge", "toge_toge_no_mi", 0xFF8BCF6B, TogeMoves.ALL, TogeBody::register),
    BANE("bane", "bane_bane_no_mi", 0xFFD98E5F, BaneMoves.ALL, BaneBody::register),
    KIRO("kiro", "kiro_kiro_no_mi", 0xFFFFB3C7, KiroMoves.ALL, KiroBody::register),
    BARA("bara", "bara_bara_no_mi", 0xFFB98CFF, BaraMoves.ALL, BaraBody::register),
    GASU("gasu", "gasu_gasu_no_mi", 0xFFB892D6, GasuMoves.ALL, GasuBody::register),
    MOKU("moku", "moku_moku_no_mi", 0xFFE8E8EC, MokuMoves.ALL, MokuBody::register),
    YUKI("yuki", "yuki_yuki_no_mi", 0xFFF4F8FF, YukiMoves.ALL, YukiBody::register),
    DORU("doru", "doru_doru_no_mi", 0xFFF5F0DC, DoruMoves.ALL, DoruBody::register),
    DOKU("doku", "doku_doku_no_mi", 0xFF8E3FB5, DokuMoves.ALL, DokuBody::register),
    SUNA("suna", "suna_suna_no_mi", 0xFFD9B36C, SunaMoves.ALL, SunaBody::register),
    BETA("beta", "beta_beta_no_mi", 0xFFC9CF7A, BetaMoves.ALL, BetaBody::register),
    NUMA("numa", "numa_numa_no_mi", 0xFF4A3B2A, NumaMoves.ALL, NumaBody::register);

    private static final Codec<DevilFruit> CODEC = StringRepresentable.fromEnum(DevilFruit::values);
    private static final StreamCodec<ByteBuf, DevilFruit> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> values()[id], DevilFruit::ordinal);

    /** Chi non ha mangiato nulla non ha il dato: si passa sempre dai metodi qui sotto, mai dal valore iniziale. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<DevilFruit>> POWER =
            SavedData.register("devil_fruit", () -> MERA, CODEC, STREAM_CODEC);

    private final String name;
    private final String item;
    private final int color;
    private final List<Move> moves;
    private final Consumer<IEventBus> body;

    /**
     * @param color del suo nome e delle sue mosse nell'interfaccia; si deve leggere sul fondo scuro dei pannelli
     * @param moves sempre tutte: una forma cambia ciò che fanno, non le nasconde
     * @param body  ascolta gli eventi del gioco per ciò che il corpo fa da solo, senza una mossa
     */
    DevilFruit(String name, String item, int color, List<Move> moves, Consumer<IEventBus> body) {
        this.name = name;
        this.item = item;
        this.color = color;
        this.moves = moves;
        this.body = body;
    }

    public List<Move> moves() {
        return moves;
    }

    public int color() {
        return color;
    }

    /** Il nome dell'oggetto da mangiare. */
    String item() {
        return item;
    }

    /** Il frutto è un'origine di mosse: il mare le spegne. */
    static void register(IEventBus gameBus) {
        var names = new HashSet<String>();
        for (DevilFruit fruit : values()) {
            fruit.body.accept(gameBus);
            for (Move move : fruit.moves) {
                if (!names.add(move.name())) throw new IllegalStateException("Two moves are called " + move.name());
            }
        }
        Moves.addSource(new MoveSource() {
            @Override
            public List<Move> movesOf(LivingEntity owner) {
                DevilFruit fruit = of(owner);
                return fruit == null ? List.of() : fruit.moves;
            }

            @Override
            public boolean isBlocked(LivingEntity owner) {
                return !isActive(owner) || of(owner) == NUMA && NumaBody.isShutIn(owner);
            }
        });
    }

    /** Sul client si conosce solo il frutto del proprio giocatore. */
    public static @Nullable DevilFruit of(LivingEntity owner) {
        return owner.getExistingData(POWER).orElse(null);
    }

    /** Vero se il potere c'è e niente lo spegne. */
    public static boolean isActive(LivingEntity owner) {
        return of(owner) != null && !Sea.weakens(owner);
    }

    void giveTo(Player player) {
        player.setData(POWER, this);
    }

    public static void removeFrom(Player player) {
        player.removeData(POWER);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
