package com.daqem.necessities.model;

import com.daqem.necessities.Necessities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record Kit(ResourceLocation id, List<ItemStack> items, long cooldown) {

    // An item can also be written as just its id.
    private static final Codec<ItemStack> ITEM_CODEC = Codec.withAlternative(ItemStack.CODEC, ItemStack.SIMPLE_ITEM_CODEC);

    public static final Codec<Kit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ITEM_CODEC.listOf().fieldOf("items").forGetter(Kit::items),
            Codec.LONG.optionalFieldOf("cooldown", 0L).forGetter(Kit::cooldown)
    ).apply(instance, (items, cooldown) -> new Kit(null, items, cooldown)));

    public List<ItemStack> createItems() {
        return items.stream().map(Kit::createItem).toList();
    }

    private static ItemStack createItem(ItemStack item) {
        if (item.getCount() > item.getMaxStackSize() || ItemStack.validateComponents(item.getComponents()).isError()) {
            Necessities.API.warn("Can't create kit item {}, its stack size or components are invalid", item);
            return ItemStack.EMPTY;
        }
        return item.copy();
    }

    public Kit withId(ResourceLocation id) {
        return new Kit(id, this.items, this.cooldown);
    }
}