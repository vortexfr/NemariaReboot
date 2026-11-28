package fr.shardaria.nemaria.command;

import fr.shardaria.nemaria.world.biome.BiomeMangroveSwamp;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.List;

/**
 * Modern /locate command for finding structures & modern biomes (e.g. Village, Mangrove_Swamp, Stronghold, etc.)
 * with clickable teleport coordinates.
 */
public class CommandLocate extends CommandBase {

    @Override
    public String getCommandName() {
        return "locate";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/locate <Village|Stronghold|Mineshaft|Temple|Monument|Fortress|Mangrove_Swamp>";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        String target = args[0];
        World world = sender.getEntityWorld();
        ChunkCoordinates pos = sender.getPlayerCoordinates();

        if ("mangrove_swamp".equalsIgnoreCase(target) || "mangrove".equalsIgnoreCase(target)) {
            locateBiome(sender, world, pos, "Mangrove Swamp");
            return;
        }
        if ("pale_garden".equalsIgnoreCase(target) || "pale".equalsIgnoreCase(target)) {
            locateBiome(sender, world, pos, "Pale Garden");
            return;
        }

        String structureName = mapStructureName(target);
        if (structureName == null) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        ChunkPosition found = world.findClosestStructure(structureName, pos.posX, pos.posY, pos.posZ);
        if (found == null) {
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not find any " + target + " nearby."));
            return;
        }

        sendFoundMessage(sender, target, found.chunkPosX, found.chunkPosY > 0 ? found.chunkPosY : 80, found.chunkPosZ, pos);
    }

    private void locateBiome(ICommandSender sender, World world, ChunkCoordinates origin, String biomeName) {
        int step = 32;
        int maxRadius = 4000;
        for (int r = step; r <= maxRadius; r += step) {
            for (int dx = -r; dx <= r; dx += step) {
                for (int dz = -r; dz <= r; dz += step) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    int bx = origin.posX + dx;
                    int bz = origin.posZ + dz;
                    BiomeGenBase b = world.getBiomeGenForCoords(bx, bz);
                    if (b != null && biomeName.equalsIgnoreCase(b.biomeName)) {
                        sendFoundMessage(sender, biomeName, bx, 70, bz, origin);
                        return;
                    }
                }
            }
        }
        sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Could not find " + biomeName + " within " + maxRadius + " blocks."));
    }

    private void sendFoundMessage(ICommandSender sender, String label, int x, int y, int z, ChunkCoordinates origin) {
        int dx = x - origin.posX;
        int dz = z - origin.posZ;
        int dist = (int) Math.sqrt(dx * dx + dz * dz);

        ChatComponentText msg = new ChatComponentText("The nearest " + label + " is at ");
        ChatComponentText coords = new ChatComponentText(EnumChatFormatting.GREEN + "[" + x + ", ~, " + z + "]");
        ChatStyle style = new ChatStyle();
        style.setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + x + " " + y + " " + z));
        style.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Click to teleport")));
        coords.setChatStyle(style);
        msg.appendSibling(coords);
        msg.appendSibling(new ChatComponentText(" (" + dist + " blocks away)"));
        sender.addChatMessage(msg);
    }

    private static String mapStructureName(String name) {
        switch (name.toLowerCase()) {
            case "village": return "Village";
            case "stronghold": return "Stronghold";
            case "mineshaft": return "Mineshaft";
            case "temple":
            case "desert_pyramid":
            case "jungle_pyramid":
            case "swamp_hut": return "Temple";
            case "fortress":
            case "nether_fortress": return "Fortress";
            case "monument":
            case "ocean_monument": return "Monument";
            default: return null;
        }
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args,
                    "Village", "Mangrove_Swamp", "Pale_Garden", "Stronghold", "Mineshaft", "Temple", "Monument", "Fortress");
        }
        return null;
    }
}
