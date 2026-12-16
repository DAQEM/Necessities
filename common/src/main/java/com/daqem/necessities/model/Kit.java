package com.daqem.necessities.model;

import com.daqem.necessities.Necessities;
import com.daqem.necessities.utils.StrictOptionalFieldCodec;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public record Kit(ResourceLocation id, List<ItemStack> items, long cooldown) {

    // The item registry returns air for an unknown ID, so ItemStack.CODEC would accept it.
    private static final Codec<Item> ITEM_CODEC = ResourceLocation.CODEC.comapFlatMap(
            id -> BuiltInRegistries.ITEM.getOptional(id)
                    .filter(item -> item != Items.AIR)
                    .map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown item " + id)),
            BuiltInRegistries.ITEM::getKey
    );

    // A JSON object, or a string with NBT as used in commands. Numbers without a suffix are integers in both.
    private static final Codec<CompoundTag> NBT_CODEC = ExtraCodecs.JSON.comapFlatMap(json -> {
        try {
            return DataResult.success(TagParser.parseTag(json.isJsonPrimitive() ? json.getAsString() : json.toString()));
        } catch (CommandSyntaxException e) {
            return DataResult.error(() -> "Invalid nbt: " + e.getMessage());
        }
    }, tag -> new JsonPrimitive(tag.toString()));

    // Kits of newer Minecraft versions would otherwise load without their enchantments, names, etc.
    private static final Codec<Object> COMPONENTS_CODEC = Codec.PASSTHROUGH.flatXmap(
            components -> DataResult.error(() -> "Items have no components in this Minecraft version, use nbt instead"),
            components -> DataResult.error(() -> "Items have no components in this Minecraft version")
    );

    private static final Codec<ItemStack> FULL_STACK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ITEM_CODEC.fieldOf("id").forGetter(ItemStack::getItem),
            StrictOptionalFieldCodec.of("count", ExtraCodecs.intRange(1, 99)).forGetter(stack -> Optional.of(stack.getCount())),
            StrictOptionalFieldCodec.of("nbt", NBT_CODEC).forGetter(stack -> Optional.ofNullable(stack.getTag())),
            StrictOptionalFieldCodec.of("components", COMPONENTS_CODEC).forGetter(stack -> Optional.empty())
    ).apply(instance, (item, count, nbt, components) -> {
        ItemStack stack = new ItemStack(item, count.orElse(1));
        nbt.ifPresent(stack::setTag);
        return stack;
    }));

    // An item can also be written as just its id. This comes first, because Codec.either only reports the error of the last one.
    private static final Codec<ItemStack> STACK_CODEC = Codec.either(ITEM_CODEC.xmap(ItemStack::new, ItemStack::getItem), FULL_STACK_CODEC)
            .xmap(either -> either.map(Function.identity(), Function.identity()), Either::right);

    public static final Codec<Kit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            STACK_CODEC.listOf().fieldOf("items").forGetter(Kit::items),
            StrictOptionalFieldCodec.of("cooldown", Codec.LONG).forGetter(kit -> Optional.of(kit.cooldown()))
    ).apply(instance, (items, cooldown) -> new Kit(null, items, cooldown.orElse(0L))));

    public List<ItemStack> createItems() {
        return items.stream().map(Kit::createItem).toList();
    }

    private static ItemStack createItem(ItemStack item) {
        if (item.getCount() > item.getMaxStackSize()) {
            Necessities.API.warn("Can't create kit item {}, its stack size is invalid", item);
            return ItemStack.EMPTY;
        }
        return item.copy();
    }

    public Kit withId(ResourceLocation id) {
        return new Kit(id, this.items, this.cooldown);
    }
}
