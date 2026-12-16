package com.daqem.necessities.utils;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * {@link Codec#optionalFieldOf(String)} treats an invalid value as a missing one in this Minecraft version. This codec
 * returns an error instead, like newer versions do.
 */
public class StrictOptionalFieldCodec<A> extends MapCodec<Optional<A>> {

    private final String name;
    private final Codec<A> codec;

    private StrictOptionalFieldCodec(String name, Codec<A> codec) {
        this.name = name;
        this.codec = codec;
    }

    public static <A> MapCodec<Optional<A>> of(String name, Codec<A> codec) {
        return new StrictOptionalFieldCodec<>(name, codec);
    }

    @Override
    public <T> DataResult<Optional<A>> decode(DynamicOps<T> ops, MapLike<T> input) {
        T value = input.get(this.name);
        return value == null ? DataResult.success(Optional.empty()) : this.codec.parse(ops, value).map(Optional::of);
    }

    @Override
    public <T> RecordBuilder<T> encode(Optional<A> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        return input.isPresent() ? prefix.add(this.name, this.codec.encodeStart(ops, input.get())) : prefix;
    }

    @Override
    public <T> Stream<T> keys(DynamicOps<T> ops) {
        return Stream.of(ops.createString(this.name));
    }
}
