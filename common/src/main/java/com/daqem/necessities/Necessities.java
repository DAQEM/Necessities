package com.daqem.necessities;
import java.util.List;

import com.daqem.necessities.level.storage.NecessitiesLevelData;
import com.daqem.necessities.model.Position;
import com.daqem.necessities.model.Warp;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import java.util.stream.Collectors;
import com.daqem.necessities.level.NecessitiesServerPlayer;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.Knot;
import com.daqem.necessities.config.NecessitiesConfig;
import com.daqem.necessities.data.KitManager;
import com.daqem.necessities.event.PlayerDeathEvent;
import com.daqem.necessities.event.RegisterCommandsEvent;
import com.daqem.necessities.networking.NecessitiesNetworking;
import com.daqem.necessities.utils.ChatFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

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
        Knot.Events.Player.PLAYER_CLONE.register((previous, player, wasDeath) -> {
            if (player instanceof NecessitiesServerPlayer data) data.necessities$copyFrom(previous);
        });
        Knot.Events.Player.SAVE_DATA.register((player, tag) -> {
            if (player instanceof NecessitiesServerPlayer data) data.necessities$save(tag);
        });
        Knot.Events.Player.LOAD_DATA.register((player, tag) -> {
            if (player instanceof NecessitiesServerPlayer data) data.necessities$load(tag);
        });
        Knot.Events.Server.Tick.SERVER_PLAYER_PRE.register(player -> {
            if (player instanceof NecessitiesServerPlayer data) data.necessities$tick();
        });
        Knot.Events.Player.DISPLAY_NAME.register((player, name) -> {
            if (player instanceof NecessitiesServerPlayer data && data.necessities$hasNick()) {
                name.setValue(data.necessities$getName());
            }
        });
        Knot.Events.Player.TAB_LIST_NAME.register((player, name) -> {
            if (player instanceof NecessitiesServerPlayer data && data.necessities$hasNick()) {
                name.setValue(ChatFormatter.format(data.necessities$getNick()));
            }
        });
        Knot.Events.Player.IS_INVULNERABLE_TO.register((player, source) ->
                player instanceof NecessitiesServerPlayer data && data.necessities$hasGodMode()
                        ? EventResult.INTERRUPT_TRUE : EventResult.PASS);
        Knot.Events.Server.LEVEL_DATA_LOAD.register((levelData, input) -> {
            OptionalDynamic<?> necessities = input.get("Necessities");

            Position necessities$spawnPosition = Position.deserialize(necessities.get("Spawn").orElseEmptyMap());

            if (necessities$spawnPosition.equals(Position.ZERO)) {
                necessities$spawnPosition = Position.fromRespawnData(levelData);
            }

            List<Warp> necessities$Warps = necessities.get("Warps").asStream().map(Warp::deserialize)
                    .collect(Collectors.toList());

            if (levelData instanceof NecessitiesLevelData data) {
                data.necessities$setSpawnPosition(necessities$spawnPosition);
                data.necessities$setWarps(necessities$Warps);
            }
        });
        Knot.Events.Server.LEVEL_DATA_SAVE.register((levelData, registry, tag) -> {
            if (!(levelData instanceof NecessitiesLevelData data)) return;
            CompoundTag necessitiesTag = new CompoundTag();

            Position spawn = data.necessities$getSpawnPosition();
            data.necessities$setSpawnPosition(spawn);
            necessitiesTag.put("Spawn", spawn.serialize());
            necessitiesTag.put("Warps", data.necessities$getWarps().stream().map(Warp::serialize)
                    .collect(Collectors.toCollection(ListTag::new)));
            tag.put("Necessities", necessitiesTag);
        });
        RegisterCommandsEvent.registerEvent();
        PlayerDeathEvent.registerEvent();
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