package com.aknoia.crazypiece.command.sub;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;

import com.aknoia.crazypiece.command.CommandUtils;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Debug command {@code /onepiecemod dumpHaki <player>}: finds every haki-related key or value in
 * the player's NBT (from any mod) and writes it to the log, to a file in the working directory
 * and (truncated) to chat.
 */
public class HakiDumpCommand {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int MAX_CHAT_LINES = 200;
    private static final int MAX_CHAT_LINE_LENGTH = 220;

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("dumpHaki")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> dumpHaki(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))
                );
    }

    private static int dumpHaki(CommandSourceStack source, ServerPlayer target) {
        CompoundTag nbt = target.saveWithoutId(new CompoundTag());

        List<String> hits = new ArrayList<>();
        collect(nbt, "", hits);

        // Full log (this is the purpose of the command)
        for (String line : hits) {
            LOGGER.info("HAKI [{}] {}", target.getGameProfile().getName(), line);
        }

        // Full dump to file, useful when nothing shows up in the matches
        try {
            Path file = Path.of("haki_dump_" + target.getGameProfile().getName() + ".txt");
            Files.writeString(file, hits.toString());
            source.sendSuccess(() -> Component.translatable("command.crazypiece.dump_haki.saved",
                    file.toAbsolutePath().toString()), false);
        } catch (Exception e) {
            LOGGER.error("Could not write the haki dump", e);
        }

        // Chat preview (limited)
        int shown = Math.min(hits.size(), MAX_CHAT_LINES);
        for (int i = 0; i < shown; i++) {
            String line = hits.get(i);
            source.sendSuccess(() -> Component.literal(line.length() > MAX_CHAT_LINE_LENGTH
                    ? line.substring(0, MAX_CHAT_LINE_LENGTH) + "..." : line), false);
        }
        if (hits.size() > shown) {
            int rest = hits.size() - shown;
            source.sendSuccess(() -> Component.translatable("command.crazypiece.dump_haki.more_lines", rest), false);
        }
        if (hits.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("command.crazypiece.dump_haki.no_matches"), false);
        }
        return hits.size();
    }

    private static boolean matches(String s) {
        String l = s.toLowerCase(Locale.ROOT);
        return l.contains("haki") || l.contains("haoshoku")
                || l.contains("busoshoku") || l.contains("kenbunshoku") || l.contains("infusion");
    }

    /** Searches both keys and string values (abilities are often listed as ids). */
    private static void collect(Tag tag, String path, List<String> out) {
        if (tag instanceof CompoundTag c) {
            for (String k : c.getAllKeys()) {
                String p = path + "/" + k;
                Tag child = c.get(k);

                if (matches(k)) {
                    out.add(p + " = " + child);
                } else if (child instanceof StringTag s && matches(s.getAsString())) {
                    // The matching string is in this compound: print the whole compound so the
                    // sibling fields are visible too (e.g. "Base" in attributes)
                    out.add(path + " -> " + c);
                }
                collect(child, p, out);
            }
        } else if (tag instanceof ListTag l) {
            for (int i = 0; i < l.size(); i++) {
                collect(l.get(i), path + "[" + i + "]", out);
            }
        }
    }
}
