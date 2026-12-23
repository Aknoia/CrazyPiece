package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Una ciurma. I membri stanno in ordine di ingresso, e il primo è sempre il capitano: così ce n'è uno solo, e se esce lo
 * diventa da sé chi c'è da più tempo.
 *
 * @param flag     lo stendardo con cui è nata
 * @param friendly vero se fra compagni ci si può ferire
 */
public record Crew(UUID id, String name, ItemStack flag, boolean friendly, List<Member> members) {
    /** @param role scritto dal capitano; vuoto se non ne ha uno */
    public record Member(UUID who, String name, String role) {
        private static final Codec<Member> CODEC = RecordCodecBuilder.create(member -> member.group(
                UUIDUtil.CODEC.fieldOf("who").forGetter(Member::who),
                Codec.STRING.fieldOf("name").forGetter(Member::name),
                Codec.STRING.optionalFieldOf("role", "").forGetter(Member::role)).apply(member, Member::new));
    }

    public static final int MOST = 10;
    static final Codec<Crew> CODEC = RecordCodecBuilder.create(crew -> crew.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(Crew::id),
            Codec.STRING.fieldOf("name").forGetter(Crew::name),
            ItemStack.CODEC.fieldOf("flag").forGetter(Crew::flag),
            Codec.BOOL.optionalFieldOf("friendly_fire", false).forGetter(Crew::friendly),
            Member.CODEC.listOf(1, MOST).fieldOf("members").forGetter(Crew::members)).apply(crew, Crew::new));

    public Member captain() {
        return members.getFirst();
    }

    public boolean has(UUID who) {
        return members.stream().anyMatch(member -> member.who.equals(who));
    }

    public boolean isCaptain(UUID who) {
        return captain().who.equals(who);
    }

    public boolean isFull() {
        return members.size() >= MOST;
    }

    Crew with(Member joining) {
        var more = new ArrayList<>(members);
        more.add(joining);
        return new Crew(id, name, flag, friendly, List.copyOf(more));
    }

    /** Può restare vuota: allora non va tenuta. */
    Crew without(Predicate<Member> leaving) {
        return new Crew(id, name, flag, friendly, members.stream().filter(leaving.negate()).toList());
    }

    Crew change(UnaryOperator<Member> change) {
        return new Crew(id, name, flag, friendly, members.stream().map(change).toList());
    }

    Crew withFriendlyFire(boolean allowed) {
        return new Crew(id, name, flag, allowed, members);
    }
}
