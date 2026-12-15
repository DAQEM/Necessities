package com.daqem.necessities.command.teleportation.level.spawn;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.command.Command;
import com.daqem.necessities.command.CommandManager;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class SetSpawnCommand implements Command {

    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandManager.register(dispatcher, "setspawn", literal -> literal
                .requires(Necessities.API.requirePermission("command.setspawn"))
                .executes(context -> {
                    if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                        serverPlayer.necessities$getLevelData().necessities$setSpawnPosition(serverPlayer.necessities$getPosition());
                        // The world spawn can only be in the overworld.
                        ServerLevel level = context.getSource().getLevel();
                        if (level.dimension() == Level.OVERWORLD) {
                            ServerPlayer player = context.getSource().getPlayer();
                            level.setDefaultSpawnPos(player.blockPosition(), player.getYRot());
                        }
                        serverPlayer.necessities$sendSystemMessage(Necessities.prefixedTranslatable("commands.spawn.set"), false);
                        return 1;
                    } else {
                        context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                        return 0;
                    }
                }));
    }
}
