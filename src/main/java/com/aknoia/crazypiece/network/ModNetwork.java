package com.aknoia.crazypiece.network;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.network.packets.PacketBattleMode;
import com.aknoia.crazypiece.network.packets.PacketChooseRace;
import com.aknoia.crazypiece.network.packets.PacketKillRewardNotification;
import com.aknoia.crazypiece.network.packets.PacketReleaseAbility;
import com.aknoia.crazypiece.network.packets.PacketRequestHaki;
import com.aknoia.crazypiece.network.packets.PacketRequestTechniques;
import com.aknoia.crazypiece.network.packets.PacketResetMMNMSelection;
import com.aknoia.crazypiece.network.packets.PacketSetFaction;
import com.aknoia.crazypiece.network.packets.PacketSetHotbarSlot;
import com.aknoia.crazypiece.network.packets.PacketStartRaid;
import com.aknoia.crazypiece.network.packets.PacketSummonBoss;
import com.aknoia.crazypiece.network.packets.PacketSyncCooldown;
import com.aknoia.crazypiece.network.packets.PacketSyncHaki;
import com.aknoia.crazypiece.network.packets.PacketSyncHotbar;
import com.aknoia.crazypiece.network.packets.PacketSyncSkillNodes;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;
import com.aknoia.crazypiece.network.packets.PacketSyncTechniques;
import com.aknoia.crazypiece.network.packets.PacketTechniqueKey;
import com.aknoia.crazypiece.network.packets.PacketUpgradeStat;
import com.aknoia.crazypiece.network.packets.PacketUseAbility;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * The CrazyPiece {@link SimpleChannel}: packet registration and send helpers. Every handler is
 * registered with {@code consumerMainThread}, so it already runs on the main thread.
 */
public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(CrazyPiece.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(PacketSyncStats.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncStats::toBytes)
                .decoder(PacketSyncStats::new)
                .consumerMainThread(PacketSyncStats::handle)
                .add();

        CHANNEL.messageBuilder(PacketUpgradeStat.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketUpgradeStat::toBytes)
                .decoder(PacketUpgradeStat::new)
                .consumerMainThread(PacketUpgradeStat::handle)
                .add();

        CHANNEL.messageBuilder(PacketResetMMNMSelection.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketResetMMNMSelection::toBytes)
                .decoder(PacketResetMMNMSelection::new)
                .consumerMainThread(PacketResetMMNMSelection::handle)
                .add();

        CHANNEL.messageBuilder(PacketSyncSkillNodes.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncSkillNodes::encode)
                .decoder(PacketSyncSkillNodes::decode)
                .consumerMainThread(PacketSyncSkillNodes::handle)
                .add();

        CHANNEL.messageBuilder(PacketKillRewardNotification.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketKillRewardNotification::toBytes)
                .decoder(PacketKillRewardNotification::new)
                .consumerMainThread(PacketKillRewardNotification::handle)
                .add();

        CHANNEL.messageBuilder(PacketStartRaid.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketStartRaid::encode)
                .decoder(PacketStartRaid::decode)
                .consumerMainThread(PacketStartRaid::handle)
                .add();
        CHANNEL.messageBuilder(PacketSummonBoss.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSummonBoss::encode)
                .decoder(PacketSummonBoss::decode)
                .consumerMainThread(PacketSummonBoss::handle)
                .add();

        CHANNEL.messageBuilder(PacketUseAbility.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketUseAbility::encode)
                .decoder(PacketUseAbility::decode)
                .consumerMainThread(PacketUseAbility::handle)
                .add();

        CHANNEL.messageBuilder(PacketSetHotbarSlot.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSetHotbarSlot::encode)
                .decoder(PacketSetHotbarSlot::decode)
                .consumerMainThread(PacketSetHotbarSlot::handle)
                .add();

        CHANNEL.messageBuilder(PacketSyncHotbar.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncHotbar::encode)
                .decoder(PacketSyncHotbar::decode)
                .consumerMainThread(PacketSyncHotbar::handle)
                .add();

        CHANNEL.messageBuilder(PacketSetFaction.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketSetFaction::encode)
                .decoder(PacketSetFaction::decode)
                .consumerMainThread(PacketSetFaction::handle)
                .add();

        CHANNEL.messageBuilder(PacketSyncCooldown.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncCooldown::encode)
                .decoder(PacketSyncCooldown::decode)
                .consumerMainThread(PacketSyncCooldown::handle)
                .add();

        CHANNEL.messageBuilder(PacketRequestTechniques.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketRequestTechniques::encode)
                .decoder(PacketRequestTechniques::decode)
                .consumerMainThread(PacketRequestTechniques::handle)
                .add();

        CHANNEL.messageBuilder(PacketSyncTechniques.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncTechniques::encode)
                .decoder(PacketSyncTechniques::decode)
                .consumerMainThread(PacketSyncTechniques::handle)
                .add();

        CHANNEL.messageBuilder(PacketReleaseAbility.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketReleaseAbility::encode)
                .decoder(PacketReleaseAbility::decode)
                .consumerMainThread(PacketReleaseAbility::handle)
                .add();

        CHANNEL.messageBuilder(PacketTechniqueKey.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketTechniqueKey::encode)
                .decoder(PacketTechniqueKey::decode)
                .consumerMainThread(PacketTechniqueKey::handle)
                .add();

        CHANNEL.messageBuilder(PacketChooseRace.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketChooseRace::encode)
                .decoder(PacketChooseRace::decode)
                .consumerMainThread(PacketChooseRace::handle)
                .add();

        CHANNEL.messageBuilder(PacketRequestHaki.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketRequestHaki::encode)
                .decoder(PacketRequestHaki::decode)
                .consumerMainThread(PacketRequestHaki::handle)
                .add();

        CHANNEL.messageBuilder(PacketSyncHaki.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketSyncHaki::encode)
                .decoder(PacketSyncHaki::decode)
                .consumerMainThread(PacketSyncHaki::handle)
                .add();

        CHANNEL.messageBuilder(PacketBattleMode.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketBattleMode::encode)
                .decoder(PacketBattleMode::decode)
                .consumerMainThread(PacketBattleMode::handle)
                .add();
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        CHANNEL.sendTo(message, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
