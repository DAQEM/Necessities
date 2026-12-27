package com.daqem.necessities;

import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.necessities.config.NecessitiesConfig;
import com.daqem.necessities.data.KitManager;
import com.daqem.necessities.event.PlayerDeathEvent;
import com.daqem.necessities.event.RegisterCommandsEvent;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.daqem.necessities.level.storage.NecessitiesLevelData;
import com.daqem.necessities.model.Position;
import com.daqem.necessities.model.ServerPlayerData;
import com.daqem.necessities.model.Warp;
import com.daqem.necessities.networking.NecessitiesNetworking;
import com.daqem.necessities.utils.ChatFormatter;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.stream.Collectors;

public class Necessities {
    public static final String MOD_ID = "necessities";
    public static final Knot API = new Knot(MOD_ID);

    public static void init() {
        NecessitiesConfig.init();
        NecessitiesNetworking.init();
        registerEvents();
        Knot.RELOAD_REGISTRY.registerData(API.getId("kits"), new KitManager());
    }

    private static void registerEvents() {
        RegisterCommandsEvent.registerEvent();
        PlayerDeathEvent.registerEvent();

        Knot.Events.Player.GET_DISPLAY_NAME.register((player, displayName) -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer && serverPlayer.necessities$hasNick()) {
                displayName.setValue(serverPlayer.necessities$getName());
            }
        });

        Knot.Events.Player.GET_TAB_LIST_NAME.register((player, displayName) -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer && serverPlayer.necessities$hasNick()) {
                displayName.setValue(ChatFormatter.format(serverPlayer.necessities$getNick()));
            }
        });

        Knot.Events.Player.IS_INVULNERABLE.register((player, level, source) -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer && serverPlayer.necessities$hasGodMode()) {
                return EventResult.INTERRUPT_TRUE;
            }
            return EventResult.PASS;
        });

        Knot.Events.Player.PLAYER_CLONE.register((oldPlayer, newPlayer, wasDeath) -> {
            if (oldPlayer instanceof NecessitiesServerPlayer oldNsp && newPlayer instanceof NecessitiesServerPlayer newNsp) {
                newNsp.necessities$restoreFrom(oldNsp);
            }
        });

        Knot.Events.Player.SAVE_DATA.register((player, output) -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer) {
                output.store("Necessities", ServerPlayerData.CODEC, new ServerPlayerData(
                        serverPlayer.necessities$getHomes(),
                        serverPlayer.necessities$getLastPosition(),
                        serverPlayer.necessities$acceptsTPARequests(),
                        serverPlayer.necessities$getNonNullNick(),
                        serverPlayer.necessities$hasGodMode(),
                        serverPlayer.necessities$isVanished(),
                        serverPlayer.necessities$getLastRTPTime(),
                        serverPlayer.necessities$getKitCooldowns(),
                        serverPlayer.necessities$getTeleportCooldowns()
                ));
            }
        });

        Knot.Events.Player.LOAD_DATA.register((player, input) -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer) {
                input.read("Necessities", ServerPlayerData.CODEC).ifPresent(serverPlayer::necessities$loadData);
            }
        });

        Knot.Events.Server.Tick.SERVER_PLAYER_PRE.register(player -> {
            if (player instanceof NecessitiesServerPlayer serverPlayer) {
                serverPlayer.necessities$tick();
            }
        });

        Knot.Events.Server.LEVEL_DATA_LOAD.register((levelData, input) -> {
            OptionalDynamic<?> necessities = input.get("Necessities");

            Position spawnPosition = Position.deserialize(necessities.get("Spawn").orElseEmptyMap());
            if (spawnPosition.equals(Position.ZERO)) {
                spawnPosition = Position.fromRespawnData(levelData.getRespawnData());
            }

            List<Warp> warps = necessities.get("Warps").asStream().map(Warp::deserialize)
                    .collect(Collectors.toList());

            if (levelData instanceof NecessitiesLevelData data) {
                data.necessities$setSpawnPosition(spawnPosition);
                data.necessities$setWarps(warps);
            }
        });

        Knot.Events.Server.LEVEL_DATA_SAVE.register((levelData, tag) -> {
            if (levelData instanceof NecessitiesLevelData data) {
                CompoundTag necessitiesTag = new CompoundTag();

                Position spawnPosition = data.necessities$getSpawnPosition();
                if (spawnPosition.equals(Position.ZERO)) {
                    spawnPosition = Position.fromRespawnData(levelData.getRespawnData());
                    data.necessities$setSpawnPosition(spawnPosition);
                }

                necessitiesTag.put("Spawn", spawnPosition.serialize());
                necessitiesTag.put("Warps", data.necessities$getWarps().stream().map(Warp::serialize)
                        .collect(Collectors.toCollection(ListTag::new)));

                tag.put("Necessities", necessitiesTag);
            }
        });
    }

    public static MutableComponent prefixedTranslatable(String str) {
        return getPrefix().append(API.translatable(str));
    }

    public static MutableComponent prefixedTranslatable(String str, Object... args) {
        return getPrefix().append(API.translatable(str, args));
    }

    public static MutableComponent prefixedVanillaTranslatable(String str, Object... args) {
        return getPrefix().append(Component.translatable(str, args));
    }

    public static MutableComponent prefixedFailureTranslatable(String str) {
        return getFailurePrefix().append(API.translatable(str));
    }

    public static MutableComponent prefixedFailureTranslatable(String str, Object... args) {
        return getFailurePrefix().append(colored(API.translatable(str, args), 0xFF5555));
    }

    public static MutableComponent getPrefix(int color) {
        return colored(API.translatable("prefix.left_bracket"), 0xFFFFFF)
                .append(colored(
                        NecessitiesConfig.prefix.get().isEmpty() ?
                                API.translatable("prefix.name") :
                                ChatFormatter.format(NecessitiesConfig.prefix.get())
                        , color))
                .append(colored(API.translatable("prefix.right_bracket"), 0xFFFFFF))
                .append(API.translatable("prefix.space"));
    }

    public static MutableComponent getPrefix() {
        return getPrefix(NecessitiesConfig.primaryColor.get());
    }

    public static MutableComponent getFailurePrefix() {
        return getPrefix(0xFF5555);
    }

    public static MutableComponent colored(String str) {
        return Component.literal(str).withStyle(style -> style.withColor(NecessitiesConfig.primaryColor.get()));
    }

    public static MutableComponent colored(MutableComponent component) {
        return component.withStyle(style -> style.withColor(NecessitiesConfig.primaryColor.get()));
    }

    public static MutableComponent colored(MutableComponent component, int color) {
        return component.withStyle(style -> style.withColor(color));
    }

    public static MutableComponent coloredFailure(String str) {
        return Component.literal(str).withStyle(style -> style.withColor(0xFFFFFF));
    }

    public static MutableComponent coloredLiteral(String str) {
        return Component.literal(str).withStyle(style -> style.withColor(NecessitiesConfig.primaryColor.get()));
    }
}