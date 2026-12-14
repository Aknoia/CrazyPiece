package com.aknoia.crazypiece.integration.mmnm;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.SharedStyle;
import com.aknoia.crazypiece.integration.minepiece.MinePieceStyle;
import com.aknoia.crazypiece.integration.tpp.TppRace;
import com.aknoia.crazypiece.integration.tpp.TppStyle;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRaceSync;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyStyle;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import xyz.pixelatedw.mineminenomi.api.WyRegistry;
import xyz.pixelatedw.mineminenomi.api.entities.charactercreator.CharacterCreatorSelectionInfo;
import xyz.pixelatedw.mineminenomi.api.entities.charactercreator.FightingStyle;
import xyz.pixelatedw.mineminenomi.api.events.entity.SetPlayerDetailsEvent;
import xyz.pixelatedw.mineminenomi.data.entity.stats.EntityStatsCapability;

/**
 * Copies the fighting style chosen in Mine Mine no Mi's character creation (which our selection
 * uses) to the other mods that have it, and adds the Musician to Mine Mine no Mi's styles.
 * <p>
 * This class imports MMNM classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.MINE_MINE_NO_MI)}.
 */
public final class MmnmStyleLink {
    /** After the styles of Mine Mine no Mi and of its addons. */
    private static final int MUSICIAN_ORDER = 1000;
    private static final ResourceLocation MUSICIAN_ICON =
            ResourceLocation.fromNamespaceAndPath(Mods.TRUE_PRIME_PIECE, "textures/screens/music1.png");

    private MmnmStyleLink() {}

    /** Registers the Musician, if True Prime Piece is there to give it its abilities. */
    public static void registerStyles(IEventBus modEventBus) {
        if (!Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return;
        DeferredRegister<FightingStyle> styles =
                DeferredRegister.create(WyRegistry.Keys.FIGHTING_STYLES, CrazyPiece.MODID);
        styles.register("musician", () -> new FightingStyle()
                .setBookDetails(new CharacterCreatorSelectionInfo(MUSICIAN_ICON, MUSICIAN_ORDER)));
        styles.register(modEventBus);
    }

    /** Fired on the server when a character creation is confirmed, from our screen or from MMNM's book. */
    @SubscribeEvent
    public static void onCharacterCreated(SetPlayerDetailsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String race = tppRace(player);
        if (race != null) TppRace.set(player, race);
        SharedStyle style = currentStyle(player);
        if (style != null && Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) TppStyle.set(player, style);

        if (!Mods.isLoaded(Mods.MINE_PIECE)) return;
        if (!setMinePieceStyle(player, style)) {
            player.sendSystemMessage(Component.translatable("message.crazypiece.style.minepiece_kept"));
        }
    }

    /**
     * MinePiece's (and Void Century's) style for the chosen one; Fighter for the styles MinePiece does
     * not have (Doctor, Musician, the addons' ones).
     *
     * @return false if the player keeps a different MinePiece character or a MinePiece fruit
     */
    private static boolean setMinePieceStyle(ServerPlayer player, @Nullable SharedStyle style) {
        SharedStyle minePiece = style != null && style.voidCenturyId() != null ? style : SharedStyle.FIGHTER;
        if (!MinePieceStyle.set(player, minePiece)) return false;
        if (Mods.isLoaded(Mods.VOID_CENTURY)) VoidCenturyStyle.set(player, minePiece.voidCenturyId());
        return true;
    }

    /**
     * Characters created before the styles and races were linked: gives them True Prime Piece's class
     * and race if they have none, and MinePiece's style if they have no MinePiece character and no
     * MinePiece fruit (choosing a style there resets both, so a player who has one is left alone).
     */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SharedStyle style = currentStyle(player);
        if (Mods.isLoaded(Mods.MINE_PIECE) && style != null && MinePieceStyle.hasNothing(player)) {
            setMinePieceStyle(player, style);
        }
        if (!Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return;
        // Also gives the starting items to those who have the class but never received them
        if (style != null && (!TppStyle.hasRole(player) || TppStyle.hasRole(player, style))) TppStyle.set(player, style);
        String race = tppRace(player);
        if (race != null && !TppRace.hasRace(player)) TppRace.set(player, race);
    }

    /** True Prime Piece's race for the race chosen in the character creation, or null if none was chosen or TPP is missing. */
    @Nullable
    private static String tppRace(ServerPlayer player) {
        if (!Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return null;
        String race = EntityStatsCapability.get(player).flatMap(stats -> stats.getRace())
                .map(r -> String.valueOf(r.getRegistryName())).orElse(null);
        return race == null ? null : TppRace.of(race, VoidCenturyRaceSync.getChosenRace(player));
    }

    @Nullable
    private static SharedStyle currentStyle(Player player) {
        FightingStyle style = EntityStatsCapability.get(player)
                .flatMap(stats -> stats.getFightingStyle()).orElse(null);
        return style == null ? null : SharedStyle.fromMmnmId(String.valueOf(style.getRegistryName()));
    }
}