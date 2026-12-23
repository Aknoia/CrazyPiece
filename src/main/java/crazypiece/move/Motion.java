package crazypiece.move;

import crazypiece.combat.Helpless;
import net.minecraft.world.entity.MoverType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Un modo diverso di muoversi: scivolare, planare, rotolare. In Minecraft il passo di un giocatore lo decide il suo client,
 * quindi la regola gira lì e deve bastarle ciò che il client sa: la forma e gli effetti accesi.
 */
public final class Motion {
    /** Un tick di movimento, al posto di quello normale. */
    @FunctionalInterface
    public interface Way {
        /** @param wish dove vuole andare, da fermo a 1, già girato secondo lo sguardo */
        void travel(Player who, Vec3 wish);
    }

    private record Rule(Predicate<Player> when, Way way) {}

    private static final List<Rule> RULES = new ArrayList<>();

    private Motion() {}

    public static void when(Predicate<Player> when, Way way) {
        RULES.add(new Rule(when, way));
    }

    /** @return vero se a muoverlo è stata una di queste regole */
    public static boolean travel(Player who, Vec3 input) {
        if (!who.isLocalPlayer() || who.getAbilities().flying || who.isPassenger() || who.isInWater() || who.isInLava()
                || who.isFallFlying() || Helpless.is(who)) return false;
        for (Rule rule : RULES) {
            if (!rule.when.test(who)) continue;
            Vec3 wish = new Vec3(input.x, 0, input.z).yRot(-who.getYRot() * Mth.DEG_TO_RAD);
            rule.way.travel(who, wish.length() > 1 ? wish.normalize() : wish);
            return true;
        }
        return false;
    }

    /** Fermo dov'è: può solo cadere. */
    public static void stay(Player who, Vec3 wish) {
        who.setDeltaMovement(0, Math.max(who.getDeltaMovement().y - 0.08, -3), 0);
        who.move(MoverType.SELF, who.getDeltaMovement());
    }
}
