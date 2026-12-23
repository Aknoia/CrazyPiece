package crazypiece.client.screen;

import crazypiece.level.StatPoints;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Le sezioni della schermata, ognuna con il suo colore e le sue pagine. */
enum Section {
    CHARACTER(0xFF62E38C, new Entry("overview", OverviewPage::new), new Entry("stats", StatsPage::new)) {
        @Override
        boolean hasNews() {
            return StatPoints.free(Minecraft.getInstance().player) > 0;
        }
    },
    POWERS(0xFF45C8FF, new Entry("fruit", FruitPage::new), new Entry("moves", MovesPage::new), new Entry("haki", HakiPage::new)),
    FACTION(0xFFFF6A5E, new Entry("rank", RankPage::new), new Entry("crew", CrewPage::new), new Entry("bounty", BountyPage::new)),
    GUIDE(0xFFFFA84A, new Entry("keys", GuidePage::forKeys), new Entry("rules", GuidePage::forRules));

    /** Una pagina, che nasce quando la si apre. */
    record Entry(String name, Supplier<Page> open) {
        Component title() {
            return Component.translatable("screen.crazypiece.page." + name);
        }
    }

    final int color;
    final List<Entry> pages;

    Section(int color, Entry... pages) {
        this.color = color;
        this.pages = List.of(pages);
    }

    String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    Component title() {
        return Component.translatable("screen.crazypiece.section." + key());
    }

    Component summary() {
        return Component.translatable("screen.crazypiece.section." + key() + ".summary");
    }

    /** Vero se lì c'è qualcosa da fare. */
    boolean hasNews() {
        return false;
    }
}
