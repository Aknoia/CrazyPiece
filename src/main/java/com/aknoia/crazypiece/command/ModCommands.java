package com.aknoia.crazypiece.command;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.command.sub.BountyCommand;
import com.aknoia.crazypiece.command.sub.HakiDumpCommand;
import com.aknoia.crazypiece.command.sub.HelpCommand;
import com.aknoia.crazypiece.command.sub.LevelCommand;
import com.aknoia.crazypiece.command.sub.LoyaltyCommand;
import com.aknoia.crazypiece.command.sub.MultiplierCommand;
import com.aknoia.crazypiece.command.sub.NbtDumpCommand;
import com.aknoia.crazypiece.command.sub.PointsCommand;
import com.aknoia.crazypiece.command.sub.SelectionCommand;
import com.aknoia.crazypiece.command.sub.StatsCommand;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Registers the {@code /onepiecemod} command tree. Each sub-command lives in
 * {@code command.sub} and exposes a static {@code build()}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class ModCommands {
    /** Root literal typed by players: keep it stable. */
    public static final String ROOT = "onepiecemod";

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(ROOT)
                        .then(PointsCommand.build())
                        .then(StatsCommand.build())
                        .then(LevelCommand.build())
                        .then(BountyCommand.build())
                        .then(LoyaltyCommand.build())
                        .then(MultiplierCommand.build())
                        .then(SelectionCommand.build())
                        .then(HelpCommand.build())
                        .then(HakiDumpCommand.build())
                        .then(NbtDumpCommand.build())
        );
    }
}
