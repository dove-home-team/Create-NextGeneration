package io.github.dovehome.create.next.generation.item.filter.attribute;

import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EnchantmentLevelAttribute implements ItemAttribute {
    private Enchantment enchantment;
    private ComparisonOperator comparison;
    private int level;

    public EnchantmentLevelAttribute(Enchantment enchantment, ComparisonOperator comparison, int level) {
        this.enchantment = enchantment;
        this.comparison = comparison;
        this.level = level;
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }

    public ComparisonOperator getComparison() {
        return comparison;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public boolean appliesTo(ItemStack stack, Level world) {
        if (enchantment == null) {
            return false;
        }
        int actualLevel = EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
        return actualLevel > 0 && comparison.test(actualLevel, level);
    }

    @Override
    public ItemAttributeType getType() {
        return CNGItemAttributeTypes.ENCHANTMENT_LEVEL;
    }

    @Override
    public void save(CompoundTag nbt) {
        if (enchantment != null) {
            ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
            if (id != null) {
                nbt.putString("enchantment", id.toString());
            }
        }
        nbt.putString("comparison", comparison.getSerializedName());
        nbt.putInt("level", level);
    }

    @Override
    public void load(CompoundTag nbt) {
        comparison = ComparisonOperator.bySerializedName(nbt.getString("comparison"));
        level = nbt.getInt("level");
        ResourceLocation id = ResourceLocation.tryParse(nbt.getString("enchantment"));
        enchantment = id == null ? null : ForgeRegistries.ENCHANTMENTS.getValue(id);
    }

    @Override
    public String getTranslationKey() {
        return "cng_enchantment_level";
    }

    @Override
    public Object[] getTranslationParameters() {
        String enchantmentName = enchantment == null ? "" : Component.translatable(enchantment.getDescriptionId()).getString();
        return new Object[] {enchantmentName, comparison.getSymbol(), level};
    }

    public static class Type implements ItemAttributeType {
        @Override
        public ItemAttribute createAttribute() {
            return new EnchantmentLevelAttribute(null, ComparisonOperator.EXACTLY, 1);
        }

        @Override
        public List<ItemAttribute> getAllAttributes(ItemStack stack, Level level) {
            Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
            if (enchantments.isEmpty()) {
                return List.of();
            }

            List<ItemAttribute> attributes = new ArrayList<>();
            for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
                attributes.add(new EnchantmentLevelAttribute(entry.getKey(), ComparisonOperator.AT_LEAST, entry.getValue()));
                attributes.add(new EnchantmentLevelAttribute(entry.getKey(), ComparisonOperator.EXACTLY, entry.getValue()));
                attributes.add(new EnchantmentLevelAttribute(entry.getKey(), ComparisonOperator.AT_MOST, entry.getValue()));
            }
            return attributes;
        }
    }
}