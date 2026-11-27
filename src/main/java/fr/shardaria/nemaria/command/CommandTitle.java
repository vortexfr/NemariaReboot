package fr.shardaria.nemaria.command;

import fr.shardaria.nemaria.network.PacketTitle;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IChatComponent;

import java.util.List;

/**
 * Vanilla /title command:
 * /title <player> title|subtitle|actionbar|times|clear|reset ...
 */
public class CommandTitle extends CommandBase {

    @Override
    public String getCommandName() {
        return "title";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/title <player> <title|subtitle|actionbar|times|clear|reset> ...";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        EntityPlayerMP target = getPlayer(sender, args[0]);
        String action = args[1].toLowerCase();

        if ("clear".equals(action)) {
            PacketTitle.clear(target);
            func_152373_a(sender, this, "Title cleared for " + target.getCommandSenderName());
        } else if ("reset".equals(action)) {
            PacketTitle.reset(target);
            func_152373_a(sender, this, "Title reset for " + target.getCommandSenderName());
        } else if ("times".equals(action)) {
            if (args.length != 5) {
                throw new WrongUsageException("/title <player> times <fadeIn> <stay> <fadeOut>");
            }
            int fadeIn = parseIntWithMin(sender, args[2], 0);
            int stay = parseIntWithMin(sender, args[3], 0);
            int fadeOut = parseIntWithMin(sender, args[4], 0);
            PacketTitle.sendTimes(target, fadeIn, stay, fadeOut);
            func_152373_a(sender, this, "Title times updated for " + target.getCommandSenderName());
        } else if ("title".equals(action) || "subtitle".equals(action) || "actionbar".equals(action)) {
            if (args.length < 3) {
                throw new WrongUsageException("/title <player> " + action + " <text>");
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                if (i > 2) sb.append(' ');
                sb.append(args[i]);
            }
            String raw = sb.toString();
            String formatted = parseText(raw);
            if ("title".equals(action)) {
                PacketTitle.sendTitle(target, formatted);
            } else if ("subtitle".equals(action)) {
                PacketTitle.sendSubtitle(target, formatted);
            } else {
                PacketTitle.sendActionBar(target, formatted);
            }
            func_152373_a(sender, this, "Title displayed for " + target.getCommandSenderName());
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static String parseText(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
                IChatComponent comp = IChatComponent.Serializer.func_150699_a(trimmed);
                if (comp != null) {
                    return comp.getFormattedText();
                }
            } catch (Exception ignored) {
                // Fall back to plain text
            }
        }
        return raw.replace('&', '\u00a7');
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
        }
        if (args.length == 2) {
            return getListOfStringsMatchingLastWord(args, "title", "subtitle", "actionbar", "times", "clear", "reset");
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }
}
