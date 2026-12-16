package com.daqem.necessities.mixin;

import com.daqem.necessities.level.storage.NecessitiesLevelData;
import com.daqem.necessities.model.Position;
import com.daqem.necessities.model.Warp;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelVersion;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(PrimaryLevelData.class)
public abstract class PrimaryLevelDataMixin implements ServerLevelData, WorldData, NecessitiesLevelData {

    @Unique
    private Position necessities$spawnPosition = Position.ZERO;

    @Unique
    private Map<String, Warp> necessities$Warps = new HashMap<>();

    @Override
    public Position necessities$getSpawnPosition() {
        // A new world has no spawn position of its own until it is set or saved.
        if (necessities$spawnPosition.equals(Position.ZERO)) {
            return Position.fromRespawnData(this);
        }
        return necessities$spawnPosition;
    }

    @Override
    public void necessities$setSpawnPosition(Position position) {
        necessities$spawnPosition = position;
    }

    @Override
    public List<Warp> necessities$getWarps() {
        return new ArrayList<>(necessities$Warps.values());
    }

    @Override
    public void necessities$setWarps(List<Warp> warps) {
        necessities$Warps = warps.stream().collect(Collectors.toMap(warp -> warp.name, warp -> warp));
    }

    @Override
    public void necessities$addWarp(Warp warp) {
        necessities$Warps.put(warp.name, warp);
    }

    @Override
    public void necessities$removeWarp(String name) {
        necessities$Warps.remove(name);
    }

    @Override
    public Optional<Warp> necessities$getWarp(String name) {
        return necessities$Warps.containsKey(name) ? Optional.of(necessities$Warps.get(name)) : Optional.empty();
    }

    // Only fired when creating a new world.
    @Inject(method = "<init>(Lnet/minecraft/world/level/LevelSettings;Lnet/minecraft/world/level/levelgen/WorldOptions;Lnet/minecraft/world/level/storage/PrimaryLevelData$SpecialWorldProperty;Lcom/mojang/serialization/Lifecycle;)V", at = @At("RETURN"))
    private void init(CallbackInfo ci) {
        necessities$spawnPosition = Position.ZERO;
        necessities$Warps = new HashMap<>();
    }

    @Inject(method = "parse", at = @At("RETURN"))
    private static <T> void parse(Dynamic<T> input, DataFixer fixerUpper, int playerDataVersion, @Nullable CompoundTag loadedPlayerTag, LevelSettings settings, LevelVersion levelVersion, PrimaryLevelData.SpecialWorldProperty specialWorldProperty, WorldOptions worldOptions, Lifecycle worldGenSettingsLifecycle, CallbackInfoReturnable<PrimaryLevelData> cir) {
        OptionalDynamic<T> necessities = input.get("Necessities");

        Position necessities$spawnPosition = Position.deserialize(necessities.get("Spawn").orElseEmptyMap());

        if (necessities$spawnPosition.equals(Position.ZERO)) {
            necessities$spawnPosition = Position.fromRespawnData(cir.getReturnValue());
        }

        List<Warp> necessities$Warps = necessities.get("Warps").asStream().map(Warp::deserialize)
                .collect(Collectors.toList());

        if (cir.getReturnValue() instanceof NecessitiesLevelData data) {
            data.necessities$setSpawnPosition(necessities$spawnPosition);
            data.necessities$setWarps(necessities$Warps);
        }
    }

    @Inject(method = "setTagData", at = @At("HEAD"))
    private void setTagData(RegistryAccess registry, CompoundTag tag, CompoundTag playerTag, CallbackInfo ci) {
        CompoundTag necessitiesTag = new CompoundTag();

        if (this.necessities$spawnPosition.equals(Position.ZERO)) {
            this.necessities$spawnPosition = Position.fromRespawnData(this);
        }

        necessitiesTag.put("Spawn", necessities$spawnPosition.serialize());
        necessitiesTag.put("Warps", necessities$Warps.values().stream().map(Warp::serialize)
                .collect(Collectors.toCollection(ListTag::new)));

        tag.put("Necessities", necessitiesTag);
    }
}
