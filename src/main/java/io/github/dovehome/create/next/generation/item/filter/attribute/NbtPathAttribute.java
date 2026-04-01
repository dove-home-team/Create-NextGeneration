package io.github.dovehome.create.next.generation.item.filter.attribute;

import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class NbtPathAttribute implements ItemAttribute {
    private static final Set<String> SKIPPED_ROOT_KEYS = Set.of("Damage", "Enchantments", "StoredEnchantments");

    private String path;
    private Tag expectedValue;

    public NbtPathAttribute(String path, Tag expectedValue) {
        this.path = path;
        this.expectedValue = expectedValue;
    }

    public String getPath() {
        return path;
    }

    public Tag getExpectedValue() {
        return expectedValue;
    }

    @Override
    public boolean appliesTo(ItemStack stack, Level level) {
        if (expectedValue == null || !stack.hasTag()) {
            return false;
        }
        Tag actualValue = findTagAtPath(stack.getTag(), path);
        return actualValue != null && actualValue.equals(expectedValue);
    }

    @Override
    public ItemAttributeType getType() {
        return CNGItemAttributeTypes.NBT_VALUE;
    }

    @Override
    public void save(CompoundTag nbt) {
        nbt.putString("path", path);
        if (expectedValue != null) {
            nbt.put("value", expectedValue.copy());
        }
    }

    @Override
    public void load(CompoundTag nbt) {
        path = nbt.getString("path");
        expectedValue = nbt.contains("value") ? nbt.get("value").copy() : null;
    }

    @Override
    public String getTranslationKey() {
        return "cng_nbt_value";
    }

    @Override
    public Object[] getTranslationParameters() {
        return new Object[] {path, describeValue(expectedValue)};
    }

    private static List<ItemAttribute> collectLeafAttributes(CompoundTag rootTag) {
        List<ItemAttribute> attributes = new ArrayList<>();
        collectLeafAttributes(rootTag, "", attributes);
        return attributes;
    }

    private static void collectLeafAttributes(Tag tag, String currentPath, List<ItemAttribute> attributes) {
        if (tag instanceof CompoundTag compoundTag) {
            for (String key : new TreeSet<>(compoundTag.getAllKeys())) {
                if (currentPath.isEmpty() && SKIPPED_ROOT_KEYS.contains(key)) {
                    continue;
                }
                Tag child = compoundTag.get(key);
                if (child == null) {
                    continue;
                }
                String childPath = currentPath.isEmpty() ? key : currentPath + "." + key;
                collectLeafAttributes(child, childPath, attributes);
            }
            return;
        }

        if (tag instanceof ListTag listTag) {
            for (int i = 0; i < listTag.size(); i++) {
                collectLeafAttributes(listTag.get(i), currentPath + "[" + i + "]", attributes);
            }
            return;
        }

        if (!currentPath.isEmpty()) {
            attributes.add(new NbtPathAttribute(currentPath, tag.copy()));
        }
    }

    private static Tag findTagAtPath(CompoundTag rootTag, String path) {
        Tag current = rootTag;
        int cursor = 0;
        while (cursor < path.length()) {
            int nextCursor = findNextSeparator(path, cursor);
            String segment = path.substring(cursor, nextCursor);
            current = descendSegment(current, segment);
            if (current == null) {
                return null;
            }
            cursor = nextCursor + 1;
        }
        return current;
    }

    private static int findNextSeparator(String path, int start) {
        int depth = 0;
        for (int i = start; i < path.length(); i++) {
            char character = path.charAt(i);
            if (character == '[') {
                depth++;
            } else if (character == ']') {
                depth--;
            } else if (character == '.' && depth == 0) {
                return i;
            }
        }
        return path.length();
    }

    private static Tag descendSegment(Tag current, String segment) {
        if (current == null) {
            return null;
        }

        int keyEnd = segment.indexOf('[');
        String key = keyEnd == -1 ? segment : segment.substring(0, keyEnd);
        Tag resolved = current;

        if (!key.isEmpty()) {
            if (!(resolved instanceof CompoundTag compoundTag)) {
                return null;
            }
            resolved = compoundTag.get(key);
        }

        int cursor = keyEnd;
        while (cursor != -1 && cursor < segment.length()) {
            int close = segment.indexOf(']', cursor);
            if (close == -1 || !(resolved instanceof ListTag listTag)) {
                return null;
            }
            int index;
            try {
                index = Integer.parseInt(segment.substring(cursor + 1, close));
            } catch (NumberFormatException exception) {
                return null;
            }
            if (index < 0 || index >= listTag.size()) {
                return null;
            }
            resolved = listTag.get(index);
            cursor = segment.indexOf('[', close);
        }

        return resolved;
    }

    private static String describeValue(Tag tag) {
        if (tag == null) {
            return "";
        }

        String value = tag instanceof StringTag stringTag ? stringTag.getAsString() : tag.getAsString();
        if (value.length() > 48) {
            return value.substring(0, 45) + "...";
        }
        return value;
    }

    public static class Type implements ItemAttributeType {
        @Override
        public ItemAttribute createAttribute() {
            return new NbtPathAttribute("", StringTag.valueOf(""));
        }

        @Override
        public List<ItemAttribute> getAllAttributes(ItemStack stack, Level level) {
            if (!stack.hasTag()) {
                return List.of();
            }
            return collectLeafAttributes(stack.getTag());
        }
    }
}