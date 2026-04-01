package io.github.dovehome.create.next.generation.item.filter.attribute;

import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class DurabilityPercentAttribute implements ItemAttribute {
    private ComparisonOperator comparison;
    private int remainingPercent;

    public DurabilityPercentAttribute(ComparisonOperator comparison, int remainingPercent) {
        this.comparison = comparison;
        this.remainingPercent = Mth.clamp(remainingPercent, 0, 100);
    }

    public static int getRemainingPercent(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) {
            return 0;
        }
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        return Mth.clamp(Math.round(remaining * 100f / stack.getMaxDamage()), 0, 100);
    }

    public ComparisonOperator getComparison() {
        return comparison;
    }

    public int getRemainingPercent() {
        return remainingPercent;
    }

    @Override
    public boolean appliesTo(ItemStack stack, Level level) {
        return stack.isDamageableItem() && comparison.test(getRemainingPercent(stack), remainingPercent);
    }

    @Override
    public ItemAttributeType getType() {
        return CNGItemAttributeTypes.REMAINING_DURABILITY;
    }

    @Override
    public void save(CompoundTag nbt) {
        nbt.putString("comparison", comparison.getSerializedName());
        nbt.putInt("remainingPercent", remainingPercent);
    }

    @Override
    public void load(CompoundTag nbt) {
        comparison = ComparisonOperator.bySerializedName(nbt.getString("comparison"));
        remainingPercent = Mth.clamp(nbt.getInt("remainingPercent"), 0, 100);
    }

    @Override
    public String getTranslationKey() {
        return "cng_remaining_durability";
    }

    @Override
    public Object[] getTranslationParameters() {
        return new Object[] {comparison.getSymbol(), remainingPercent};
    }

    public static class Type implements ItemAttributeType {
        @Override
        public ItemAttribute createAttribute() {
            return new DurabilityPercentAttribute(ComparisonOperator.EXACTLY, 100);
        }

        @Override
        public List<ItemAttribute> getAllAttributes(ItemStack stack, Level level) {
            if (!stack.isDamageableItem()) {
                return List.of();
            }

            int remainingPercent = getRemainingPercent(stack);
            List<ItemAttribute> attributes = new ArrayList<>();
            attributes.add(new DurabilityPercentAttribute(ComparisonOperator.AT_LEAST, remainingPercent));
            attributes.add(new DurabilityPercentAttribute(ComparisonOperator.EXACTLY, remainingPercent));
            attributes.add(new DurabilityPercentAttribute(ComparisonOperator.AT_MOST, remainingPercent));
            return attributes;
        }
    }
}