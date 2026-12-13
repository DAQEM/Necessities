package com.daqem.necessities.command.teleportation.player.home;

import java.util.ArrayList;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.command.Command;
import com.daqem.necessities.command.CommandManager;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.daqem.necessities.model.Home;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.permissions.PermissionLevel;

public class DeleteHomeCommand implements Command {

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
         CommandManager.register(dispatcher, "delhome", literal -> literal
                .requires(Necessities.API.requirePermission("command.delhome", PermissionLevel.ALL))
                .then(Commands.argument("home", StringArgument.string())
                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> {
                            if (context.getSource().entity() instanceof NecessitiesServerPlayer serverPlayer) {
                                return SuggestionContext.suggest(serverPlayer.necessities$getHomes().stream().map(home -> home.name), builder);
                            }
                            return SuggestionContext.suggest(new ArrayList<>(), builder);
                        }))
                        .executes(context -> {
                            if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                                String homeName = StringArgument.getString(context, "home");
                                serverPlayer.necessities$getHome(homeName).ifPresentOrElse(home -> {
                                    serverPlayer.necessities$removeHome(home.name);
                                    serverPlayer.necessities$sendSystemMessage(Necessities.prefixedTranslatable("commands.home.delete", Necessities.colored(home.name)), false);
                                }, () -> {
                                    serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.home.not_found", Necessities.coloredFailure(homeName)));
                                });
                                return 1;
                            }
                            context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                            return 0;
                        }))
                .executes(context -> {
                    if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                        if (serverPlayer.necessities$getHomes().isEmpty()) {
                            serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.home.no_homes"));
                            return 0;
                        } else if (serverPlayer.necessities$getHomes().size() == 1) {
                            Home home = serverPlayer.necessities$getHomes().getFirst();
                            serverPlayer.necessities$removeHome(home.name);
                            serverPlayer.necessities$sendSystemMessage(Necessities.prefixedTranslatable("commands.home.delete", Necessities.colored(home.name)), false);
                            return 1;
                        } else {
                            serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.home.multiple_homes.del"));
                            return 0;
                        }
                    }
                    context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                    return 0;
                }));
    }
}
