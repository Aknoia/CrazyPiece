package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.MmnmAbilities;
import com.aknoia.crazypiece.integration.tpp.TPPAbilityProvider;
import com.aknoia.crazypiece.integration.tpp.TppAbilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. The client sends only the id of the ability selected in the CrazyPiece
 * hotbar; the namespace of the id tells which mod it belongs to, and that mod's adapter checks
 * that the player has unlocked it before using it.
 * <p>
 * No class of the other mods is referenced here, so the packet can be registered even when
 * they are not installed.
 */
public record PacketUseAbility(String abilityId) {

    private static final int MAX_ID_LENGTH = 128;

    public static void encode(PacketUseAbility packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.abilityId, MAX_ID_LENGTH);
    }

    public static PacketUseAbility decode(FriendlyByteBuf buf) {
        return new PacketUseAbility(buf.readUtf(MAX_ID_LENGTH));
    }

    public static void handle(PacketUseAbility packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender == null || sender.isSpectator()) return;
        String id = packet.abilityId();
        if (id.startsWith(TPPAbilityProvider.SOURCE + ":")) {
            if (Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) TppAbilities.useAbility(sender, id);
        } else if (id.startsWith(MinePieceAbilityProvider.SOURCE + ":")) {
            if (Mods.isLoaded(Mods.MINE_PIECE)) MinePieceAbilities.useAbility(sender, id);
        } else if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
            MmnmAbilities.useAbility(sender, id);
        }
    }
}
