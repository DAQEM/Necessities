package com.daqem.necessities.command.teleportation.level.warp;

import java.util.ArrayList;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.command.Command;
import com.daqem.necessities.command.CommandManager;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;

public class DeleteWarpCommand implements Command {

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandManager.register(dispatcher, "delwarp", literal -> literal
                .requires(Necessities.API.requirePermission("command.delwarp"))
                .then(Commands.argument("warp", StringArgument.string())
                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> {
                            if (context.getSource().entity() instanceof NecessitiesServerPlayer serverPlayer) {
                                return SuggestionContext.suggest(serverPlayer.necessities$getLevelData().necessities$getWarps().stream().map(warp -> warp.name), builder);
                            }
                            return SuggestionContext.suggest(new ArrayList<>(), builder);
                        }))
                        .executes(context -> {
                            if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                                String warpName = StringArgument.getString(context, "warp");
                                serverPlayer.necessities$getLevelData().necessities$getWarp(warpName).ifPresentOrElse(warp -> {
                                    serverPlayer.necessities$getLevelData().necessities$removeWarp(warp.name);
                                    serverPlayer.necessities$sendSystemMessage(Necessities.prefixedTranslatable("commands.warp.delete", Necessities.colored(warp.name)), false);
                                }, () -> {
                                    serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.warp.not_found", Necessities.coloredFailure(warpName)));
                                });
                                return 1;
                            }
                            context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                            return 0;
                        })));
    }
}