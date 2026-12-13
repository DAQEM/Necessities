package com.daqem.necessities.command.teleportation.player.tpa;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.command.Command;
import com.daqem.necessities.command.CommandManager;
import com.daqem.necessities.config.NecessitiesConfig;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

public class TPACommand implements Command {

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandManager.register(dispatcher, "tpa", literal -> literal
                .requires(Necessities.API.requirePermission("command.tpa", PermissionLevel.ALL))
                .then(Commands.argument("player", StringArgument.string())
                        .suggests(SuggestionProviders.serverOnly((server, context, builder) ->
                                SuggestionContext.suggest(
                                        server.getPlayerList().getPlayers().stream()
                                                .filter(player -> player != context.getSource().entity())
                                                .map(player -> player.getGameProfile().name()), builder)))
                        .executes(context -> {
                            if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                                String playerName = StringArgument.getString(context, "player");
                                ServerPlayer target = context.getSource().getServer().getPlayerList().getPlayers().stream()
                                        .filter(player -> player != context.getSource().getPlayer())
                                        .filter(player -> player.getGameProfile().name().equals(playerName)).findFirst().orElse(null);
                                if (target instanceof NecessitiesServerPlayer targetServerPlayer) {
                                    Integer cooldown = NecessitiesConfig.tpaCooldown.get();
                                    if (cooldown > 0) {
                                        long cooldownTime = serverPlayer.necessities$getTeleportCooldown("tpa");
                                        if (System.currentTimeMillis() < cooldownTime) {
                                            long secondsLeft = (cooldownTime - System.currentTimeMillis()) / 1000;
                                            serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("teleport.cooldown", secondsLeft));
                                            return 0;
                                        }
                                        serverPlayer.necessities$setTeleportCooldown("tpa", cooldown);
                                    }

                                    serverPlayer.necessities$sendTPARequest(targetServerPlayer, false);
                                    return 1;
                                } else {
                                    serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.tpa.player_not_found", Necessities.coloredFailure(playerName)));
                                    return 0;
                                }
                            }
                            context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                            return 0;
                        }))
                .executes(context -> {
                    if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                        serverPlayer.necessities$acceptTPARequest();
                        return 1;
                    }
                    context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                    return 0;
                })
        );
    }
}
