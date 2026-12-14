package com.aknoia.crazypiece.command.sub;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;

import com.aknoia.crazypiece.command.CommandUtils;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Debug command {@code /onepiecemod dumpNBT <player>}: saves the player's whole NBT to
 * {@code <game dir>/onepiecemod_dumps/} as readable SNBT and as compressed binary NBT.
 */
public class NbtDumpCommand {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String DUMP_DIR = "onepiecemod_dumps";

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("dumpNBT")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> dump(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                );
    }

    private static int dump(CommandSourceStack source, ServerPlayer player) {
        try {
            // The player's whole NBT (inventory, position, effects, ...)
            CompoundTag tag = player.saveWithoutId(new CompoundTag());

            Path dir = FMLPaths.GAMEDIR.get().resolve(DUMP_DIR);
            Files.createDirectories(dir);

            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String base = player.getGameProfile().getName() + "_" + time;

            // 1) Readable SNBT
            Path snbt = dir.resolve(base + ".snbt");
            Files.writeString(snbt, tag.toString());

            // 2) Compressed binary NBT (can be opened with NBTExplorer)
            Path dat = dir.resolve(base + ".dat");
            NbtIo.writeCompressed(tag, dat.toFile());

            source.sendSuccess(() -> Component.translatable("command.crazypiece.dump_nbt.saved",
                    player.getName().getString(), snbt.toAbsolutePath().toString()), true);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.translatable("command.crazypiece.dump_nbt.failed", String.valueOf(e.getMessage())));
            LOGGER.error("NBT dump failed", e);
            return 0;
        }
    }
}
