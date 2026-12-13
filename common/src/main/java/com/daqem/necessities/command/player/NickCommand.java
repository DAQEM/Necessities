package com.daqem.necessities.command.player;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.command.Command;
import com.daqem.necessities.command.CommandManager;
import com.daqem.necessities.config.NecessitiesConfig;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.server.permissions.PermissionLevel;

public class NickCommand implements Command {

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandManager.register(dispatcher, "nick", literal -> literal
                .requires(Necessities.API.requirePermission("command.nick", PermissionLevel.ALL))
                .then(Commands.argument("nickname", StringArgument.string())
                        .executes(context -> {
                            if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                                String nickname = StringArgument.getString(context, "nickname");
                                int maxLength = serverPlayer.necessities$getMaxNickLength();
                                if (nickname.length() > maxLength) {
                                    serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.nick.too_long", maxLength));
                                    return 0;
                                }
                                if (!NecessitiesConfig.allowColorsInNick.get()) {
                                    if (nickname.contains("&") || nickname.contains("§")) {
                                        serverPlayer.necessities$sendFailedSystemMessage(Necessities.prefixedFailureTranslatable("commands.nick.colors_disabled"));
                                        return 0;
                                    }
                                }
                                serverPlayer.necessities$setNick(nickname);
                                return 1;
                            }
                            context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                            return 0;
                        })
                )
                .executes(context -> {
                    if (context.getSource().getPlayer() instanceof NecessitiesServerPlayer serverPlayer) {
                        serverPlayer.necessities$removeNick();
                        return 1;
                    }
                    context.getSource().sendFailure(NEEDS_PLAYER_ERROR);
                    return 0;
                })
        );
    }
}
