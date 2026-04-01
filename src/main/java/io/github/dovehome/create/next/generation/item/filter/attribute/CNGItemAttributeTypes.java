package io.github.dovehome.create.next.generation.item.filter.attribute;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class CNGItemAttributeTypes {
    public static final ItemAttributeType REMAINING_DURABILITY = register("remaining_durability",
        new DurabilityPercentAttribute.Type());
    public static final ItemAttributeType NBT_VALUE = register("nbt_value", new NbtPathAttribute.Type());
    public static final ItemAttributeType ENCHANTMENT_LEVEL = register("enchantment_level",
        new EnchantmentLevelAttribute.Type());

    private static ItemAttributeType register(String path, ItemAttributeType type) {
        return Registry.register(CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE,
            new ResourceLocation(CreateNextGeneration.MODID, path), type);
    }

    public static void init() {
    }
}