package io.github.dovehome.create.next.generation.item.filter;

import com.simibubi.create.content.logistics.filter.AttributeFilterMenu;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.item.CNGItems;
import io.github.dovehome.create.next.generation.item.filter.attribute.ComparisonOperator;
import io.github.dovehome.create.next.generation.item.filter.attribute.DurabilityPercentAttribute;
import io.github.dovehome.create.next.generation.item.filter.attribute.EnchantmentLevelAttribute;
import io.github.dovehome.create.next.generation.item.filter.attribute.NbtPathAttribute;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class SmartFilterGameTests {
    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void smartFilterMatchesRemainingDurabilityComparison(GameTestHelper helper) {
        ItemStack filter = createFilter(
            new DurabilityPercentAttribute(ComparisonOperator.AT_LEAST, 80));

        ItemStack passing = new ItemStack(Items.DIAMOND_PICKAXE);
        passing.setDamageValue(200);

        ItemStack failing = new ItemStack(Items.DIAMOND_PICKAXE);
        failing.setDamageValue(900);

        FilterItemStack wrapper = FilterItemStack.of(filter);
        helper.assertTrue(wrapper.test(helper.getLevel(), passing),
            "Expected the smart filter to accept items whose remaining durability is at least the configured percentage");
        helper.assertTrue(!wrapper.test(helper.getLevel(), failing),
            "Expected the smart filter to reject items whose remaining durability is below the configured percentage");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void smartFilterMatchesEnchantmentLevelComparison(GameTestHelper helper) {
        ItemStack filter = createFilter(
            new EnchantmentLevelAttribute(Enchantments.SHARPNESS, ComparisonOperator.AT_LEAST, 4));

        ItemStack passing = new ItemStack(Items.DIAMOND_SWORD);
        passing.enchant(Enchantments.SHARPNESS, 5);

        ItemStack wrongLevel = new ItemStack(Items.DIAMOND_SWORD);
        wrongLevel.enchant(Enchantments.SHARPNESS, 3);

        ItemStack wrongEnchant = new ItemStack(Items.DIAMOND_SWORD);
        wrongEnchant.enchant(Enchantments.SMITE, 5);

        FilterItemStack wrapper = FilterItemStack.of(filter);
        helper.assertTrue(wrapper.test(helper.getLevel(), passing),
            "Expected the smart filter to accept items that meet the configured enchantment level comparison");
        helper.assertTrue(!wrapper.test(helper.getLevel(), wrongLevel),
            "Expected the smart filter to reject items with the right enchantment but an insufficient level");
        helper.assertTrue(!wrapper.test(helper.getLevel(), wrongEnchant),
            "Expected the smart filter to reject items that only match a different enchantment");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void smartFilterMatchesNestedNbtPath(GameTestHelper helper) {
        ItemStack filter = createFilter(new NbtPathAttribute("Machine.Mode", StringTag.valueOf("ghost")));

        ItemStack passing = new ItemStack(Items.STICK);
        passing.getOrCreateTagElement("Machine")
            .putString("Mode", "ghost");

        ItemStack wrongValue = new ItemStack(Items.STICK);
        wrongValue.getOrCreateTagElement("Machine")
            .putString("Mode", "blazing");

        ItemStack missingPath = new ItemStack(Items.STICK);
        missingPath.getOrCreateTagElement("Machine")
            .putString("State", "ghost");

        FilterItemStack wrapper = FilterItemStack.of(filter);
        helper.assertTrue(wrapper.test(helper.getLevel(), passing),
            "Expected the smart filter to accept items whose nested NBT path matches the configured value");
        helper.assertTrue(!wrapper.test(helper.getLevel(), wrongValue),
            "Expected the smart filter to reject items whose nested NBT value differs from the configured value");
        helper.assertTrue(!wrapper.test(helper.getLevel(), missingPath),
            "Expected the smart filter to reject items that do not contain the configured NBT path");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void smartFilterMatchesIndexedNbtListPath(GameTestHelper helper) {
        ItemStack filter = createFilter(new NbtPathAttribute("Signals[1].Power", IntTag.valueOf(9)));

        ItemStack passing = new ItemStack(Items.STICK);
        CompoundTag firstSignal = new CompoundTag();
        firstSignal.putInt("Power", 3);
        CompoundTag secondSignal = new CompoundTag();
        secondSignal.putInt("Power", 9);
        ListTag signals = new ListTag();
        signals.add(firstSignal);
        signals.add(secondSignal);
        passing.getOrCreateTag().put("Signals", signals);

        ItemStack failing = new ItemStack(Items.STICK);
        CompoundTag onlySignal = new CompoundTag();
        onlySignal.putInt("Power", 9);
        ListTag shortSignals = new ListTag();
        shortSignals.add(onlySignal);
        failing.getOrCreateTag().put("Signals", shortSignals);

        FilterItemStack wrapper = FilterItemStack.of(filter);
        helper.assertTrue(wrapper.test(helper.getLevel(), passing),
            "Expected the smart filter to resolve indexed list paths in NBT comparisons");
        helper.assertTrue(!wrapper.test(helper.getLevel(), failing),
            "Expected the smart filter to reject items whose indexed list path is missing");
        helper.succeed();
    }

    private static ItemStack createFilter(ItemAttribute attribute) {
        ItemStack filter = CNGItems.SMART_FILTER.asStack();
        CompoundTag tag = filter.getOrCreateTag();
        tag.putInt("WhitelistMode", AttributeFilterMenu.WhitelistMode.WHITELIST_DISJ.ordinal());
        ListTag matchedAttributes = new ListTag();
        matchedAttributes.add(ItemAttribute.saveStatic(attribute));
        tag.put("MatchedAttributes", matchedAttributes);
        return filter;
    }
}