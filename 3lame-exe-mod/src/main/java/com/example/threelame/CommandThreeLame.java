package com.example.threelame;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

/** /threelame summon  -> spawns the stalker near you.   /threelame clue -> places a clue now. */
public class CommandThreeLame extends CommandBase {
    @Override
    public String getName() {
        return "threelame";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/threelame <summon|clue>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP p = getCommandSenderAsPlayer(sender);
        if ("summon".equalsIgnoreCase(args[0])) {
            StalkerDirector.spawnStalker(p.world, p);
        } else if ("clue".equalsIgnoreCase(args[0])) {
            StalkerDirector.placeClue(p.world, p);
        } else {
            throw new WrongUsageException(getUsage(sender));
        }
    }
}
