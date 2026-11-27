package fr.shardaria.nemaria.command;

import fr.shardaria.nemaria.world.WorldBorderData;
import fr.shardaria.nemaria.world.WorldBorderManager;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import fr.shardaria.nemaria.world.WorldBorderData;
import fr.shardaria.nemaria.world.WorldBorderManager;

public class CommandWorldBorder extends CommandBase {

    @Override
    public String getCommandName() {
        return "worldborder";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/worldborder <set|center|add|damage|warning|get> ...";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        World world = sender.getEntityWorld();
        WorldBorderData data = WorldBorderData.get(world);
        long now = System.currentTimeMillis();
        String sub = args[0].toLowerCase();

        switch (sub) {
            case "get":
                sender.addChatMessage(
                    new ChatComponentText(
                        String.format(
                            "World border is currently %.1f blocks wide (center: %.1f, %.1f).",
                            data.getCurrentSize(now),
                            data.centerX,
                            data.centerZ)));
                return;
            case "set":
                if (args.length < 2) {
                    throw new WrongUsageException("/worldborder set <sizeInBlocks> [timeInSeconds]");
                }
                double newSize = parseDoubleBounded(sender, args[1], 1.0D, 60000000.0D);
                long timeMs = args.length >= 3 ? parseIntWithMin(sender, args[2], 0) * 1000L : 0L;
                if (timeMs > 0L) {
                    data.setTransition(data.getCurrentSize(now), newSize, timeMs);
                } else {
                    data.setTransition(newSize);
                }
                WorldBorderManager.syncToAll(world);
                func_152373_a(sender, this, "Set world border to " + newSize + " blocks.");
                return;
            case "add":
                if (args.length < 2) {
                    throw new WrongUsageException("/worldborder add <sizeInBlocks> [timeInSeconds]");
                }
                double cur = data.getCurrentSize(now);
                double target = Math.max(1.0D, Math.min(60000000.0D, cur + parseDouble(sender, args[1])));
                long addMs = args.length >= 3 ? parseIntWithMin(sender, args[2], 0) * 1000L : 0L;
                if (addMs > 0L) {
                    data.setTransition(cur, target, addMs);
                } else {
                    data.setTransition(target);
                }
                WorldBorderManager.syncToAll(world);
                func_152373_a(sender, this, "Changed world border to " + target + " blocks.");
                return;
            case "center":
                if (args.length < 3) {
                    throw new WrongUsageException("/worldborder center <x> <z>");
                }
                data.centerX = func_110666_a(sender, data.centerX, args[1]);
                data.centerZ = func_110666_a(sender, data.centerZ, args[2]);
                data.markDirty();
                WorldBorderManager.syncToAll(world);
                func_152373_a(
                    sender,
                    this,
                    String.format("Set world border center to %.1f, %.1f.", data.centerX, data.centerZ));
                return;
            case "damage":
                if (args.length < 3) {
                    throw new WrongUsageException("/worldborder damage <amount|buffer> <value>");
                }
                if ("amount".equalsIgnoreCase(args[1])) {
                    data.damageAmount = parseDoubleWithMin(sender, args[2], 0.0D);
                    data.markDirty();
                    func_152373_a(sender, this, "Set world border damage amount to " + data.damageAmount);
                    return;
                }
                if ("buffer".equalsIgnoreCase(args[1])) {
                    data.damageBuffer = parseDoubleWithMin(sender, args[2], 0.0D);
                    data.markDirty();
                    func_152373_a(sender, this, "Set world border damage buffer to " + data.damageBuffer);
                    return;
                }
                throw new WrongUsageException("/worldborder damage <amount|buffer> <value>");
            case "warning":
                if (args.length < 3) {
                    throw new WrongUsageException("/worldborder warning <time|distance> <value>");
                }
                if ("time".equalsIgnoreCase(args[1])) {
                    data.warningTime = parseIntWithMin(sender, args[2], 0);
                    data.markDirty();
                    WorldBorderManager.syncToAll(world);
                    func_152373_a(sender, this, "Set world border warning time to " + data.warningTime + "s");
                    return;
                }
                if ("distance".equalsIgnoreCase(args[1])) {
                    data.warningBlocks = parseIntWithMin(sender, args[2], 0);
                    data.markDirty();
                    WorldBorderManager.syncToAll(world);
                    func_152373_a(sender, this, "Set world border warning distance to " + data.warningBlocks);
                    return;
                }
                throw new WrongUsageException("/worldborder warning <time|distance> <value>");
            default:
                throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "set", "center", "add", "damage", "warning", "get");
        }
        if (args.length == 2 && "damage".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, "amount", "buffer");
        }
        if (args.length == 2 && "warning".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, "time", "distance");
        }
        return null;
    }
}
