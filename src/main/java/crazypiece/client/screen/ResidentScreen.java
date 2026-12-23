package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.ResidentView;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Un personaggio con cui si parla: la stessa cornice, senza linguette, con lui sulla pedana. */
public final class ResidentScreen extends FrameScreen {
    private final Resident resident;
    private final ResidentPage page;
    private final int color;

    private ResidentScreen(Resident resident, ResidentView view) {
        super(resident.shownJob().title());
        this.resident = resident;
        this.page = new ResidentPage(resident, view);
        this.color = switch (resident.shownJob()) {
            case MERCHANT, REVOLUTIONARY_CONTACT -> 0xFF4FD6C2;
            case MARINE_OFFICE -> 0xFF6BA6FF;
            case PIRATE_RECRUITER -> 0xFFFF6A5E;
            case HUNTER_RECRUITER -> 0xFFD0A468;
            case CROSS_GUILD_CONTACT -> 0xFFB98AE8;
        };
    }

    public static void receive(ResidentView view) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ResidentScreen open && open.resident.getId() == view.resident()) open.page.update(view);
        else if (view.opening() && minecraft.level.getEntity(view.resident()) instanceof Resident resident) {
            minecraft.setScreen(new ResidentScreen(resident, view));
        }
    }

    @Override
    int accent() {
        return color;
    }

    @Override
    Page page() {
        return page;
    }

    @Override
    int addTop() {
        return headerTop() + (compact() ? 27 : 34);
    }

    /** Se lui sparisce o ci si allontana, il server non risponderebbe più. */
    @Override
    public void tick() {
        if (resident.isRemoved() || !minecraft.player.isAlive() || minecraft.player.distanceTo(resident) > People.REACH + 1) {
            onClose();
            return;
        }
        super.tick();
        page.refresh();
    }

    @Override
    void drawHeader(Brush brush) {
        int accent = brush.accent();
        int y = headerTop();
        int plate = 22 + 2 * font.width(Brush.upper(title));
        brush.plate(new Area(-8, y, plate + 8, compact() ? 20 : 26), 5, accent, Ink.mix(Ink.PANEL, accent, 0.22f));
        brush.title(title, 13, y + (compact() ? 3 : 5), Ink.TEXT);
        drawChip(brush, width - margin(), Component.translatable("screen.crazypiece.belly"), Belly.number(Wallet.of(minecraft.player)));
    }
}
