package crazypiece.client.bounty;

import crazypiece.bounty.News;
import crazypiece.money.Belly;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

/** Il giornale si sfoglia come un libro: una notizia per pagina. */
public final class NewspaperView {
    private NewspaperView() {}

    public static void open(List<News> news) {
        List<Component> pages = news.isEmpty() ? List.of(text("quiet")) : news.stream().map(NewspaperView::page).toList();
        Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)) {
            /** Come le altre schermate della mod: leggere non ferma il mondo. */
            @Override
            public boolean isPauseScreen() {
                return false;
            }
        });
    }

    private static Component page(News news) {
        var page = Component.empty().append(text("day", news.day()).withStyle(ChatFormatting.DARK_GRAY)).append("\n\n")
                .append(text(news.first() ? "new" : "raised").withStyle(ChatFormatting.BOLD)).append("\n\n").append(news.name());
        if (!news.epithet().isEmpty()) page.append("\n").append(Component.translatable("item.crazypiece.poster.epithet", news.epithet()).withStyle(ChatFormatting.ITALIC));
        return page.append("\n\n").append(news.issuer().price(news.amount()).withStyle(ChatFormatting.DARK_RED));
    }

    private static MutableComponent text(String name, Object... arguments) {
        return Component.translatable("item.crazypiece.newspaper." + name, arguments);
    }
}
