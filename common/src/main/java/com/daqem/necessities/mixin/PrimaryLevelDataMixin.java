package com.daqem.necessities.mixin;

import com.daqem.necessities.level.storage.NecessitiesLevelData;
import com.daqem.necessities.model.Position;
import com.daqem.necessities.model.Warp;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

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
}
