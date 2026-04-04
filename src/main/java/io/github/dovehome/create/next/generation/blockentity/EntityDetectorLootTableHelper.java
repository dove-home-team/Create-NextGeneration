package io.github.dovehome.create.next.generation.blockentity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;

final class EntityDetectorLootTableHelper {
    private static final ConcurrentMap<ResourceLocation, Set<Item>> DROP_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentMap<ResourceLocation, List<ResourceLocation>> VARIANT_TABLE_CACHE = new ConcurrentHashMap<>();

    private EntityDetectorLootTableHelper() {
    }

    static Set<Item> getPotentialDrops(Level level, EntityType<?> entityType) {
        if (level.getServer() == null) {
            return Collections.emptySet();
        }

        ResourceLocation defaultLootTable = entityType.getDefaultLootTable();
        Set<Item> potentialDrops = new HashSet<>(getPotentialDrops(level, defaultLootTable));
        for (ResourceLocation variantLootTable : getVariantLootTables(level.getServer().getResourceManager(), defaultLootTable)) {
            potentialDrops.addAll(getPotentialDrops(level, variantLootTable));
        }
        return Set.copyOf(potentialDrops);
    }

    static List<ResourceLocation> getMatchingEntityTypes(Level level, Predicate<ItemStack> filterMatcher) {
        if (level.getServer() == null) {
            return Collections.emptyList();
        }

        List<ResourceLocation> matchingTypes = new ArrayList<>();
        for (EntityType<?> entityType : ForgeRegistries.ENTITY_TYPES.getValues()) {
            Entity entity = entityType.create(level);
            if (!(entity instanceof LivingEntity)) {
                continue;
            }

            Set<Item> potentialDrops = getPotentialDrops(level, entityType);
            boolean matches = false;
            for (Item item : potentialDrops) {
                if (filterMatcher.test(new ItemStack(item))) {
                    matches = true;
                    break;
                }
            }

            if (!matches) {
                continue;
            }

            ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
            if (typeId != null) {
                matchingTypes.add(typeId);
            }
        }

        matchingTypes.sort(Comparator.comparing(ResourceLocation::toString));
        return List.copyOf(matchingTypes);
    }

    private static Set<Item> getPotentialDrops(Level level, ResourceLocation lootTableId) {
        return DROP_CACHE.computeIfAbsent(lootTableId,
            id -> Collections.unmodifiableSet(loadLootTable(level.getServer().getResourceManager(), id, new HashSet<>())));
    }

    private static List<ResourceLocation> getVariantLootTables(ResourceManager resourceManager,
        ResourceLocation lootTableId) {
        return VARIANT_TABLE_CACHE.computeIfAbsent(lootTableId, id -> {
            String prefix = "loot_tables/" + id.getPath();
            Map<ResourceLocation, Resource> resources = resourceManager.listResources(prefix,
                resourceLocation -> resourceLocation.getNamespace().equals(id.getNamespace())
                    && resourceLocation.getPath().startsWith(prefix + "/")
                    && resourceLocation.getPath().endsWith(".json"));
            if (resources.isEmpty()) {
                return Collections.emptyList();
            }

            List<ResourceLocation> variantTables = new ArrayList<>(resources.size());
            for (ResourceLocation resourceLocation : resources.keySet()) {
                variantTables.add(toLootTableId(resourceLocation));
            }
            variantTables.sort(Comparator.comparing(ResourceLocation::toString));
            return List.copyOf(variantTables);
        });
    }

    private static ResourceLocation toLootTableId(ResourceLocation resourceLocation) {
        String path = resourceLocation.getPath();
        return new ResourceLocation(resourceLocation.getNamespace(),
            path.substring("loot_tables/".length(), path.length() - ".json".length()));
    }

    private static Set<Item> loadLootTable(ResourceManager resourceManager, ResourceLocation lootTableId,
        Set<ResourceLocation> visitedTables) {
        if (!visitedTables.add(lootTableId)) {
            return Collections.emptySet();
        }

        ResourceLocation resourcePath = new ResourceLocation(lootTableId.getNamespace(),
            "loot_tables/" + lootTableId.getPath() + ".json");
        Optional<Resource> resource = resourceManager.getResource(resourcePath);
        if (resource.isEmpty()) {
            return Collections.emptySet();
        }

        try (var reader = resource.get().openAsReader()) {
            JsonObject lootTableJson = JsonParser.parseReader(reader).getAsJsonObject();
            Set<Item> drops = new HashSet<>();
            collectEntries(resourceManager, lootTableJson, drops, visitedTables);
            return drops;
        } catch (IOException exception) {
            return Collections.emptySet();
        }
    }

    private static void collectEntries(ResourceManager resourceManager, JsonElement element, Set<Item> drops,
        Set<ResourceLocation> visitedTables) {
        if (element == null || element.isJsonNull()) {
            return;
        }

        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement child : array) {
                collectEntries(resourceManager, child, drops, visitedTables);
            }
            return;
        }

        if (!element.isJsonObject()) {
            return;
        }

        JsonObject object = element.getAsJsonObject();
        String type = object.has("type") ? object.get("type").getAsString() : "";
        if ((type.equals("minecraft:item") || type.equals("item")) && object.has("name")) {
            ResourceLocation itemId = ResourceLocation.tryParse(object.get("name").getAsString());
            if (itemId != null) {
                Item item = ForgeRegistries.ITEMS.getValue(itemId);
                if (item != null) {
                    drops.add(item);
                }
            }
        }

        if ((type.equals("minecraft:tag") || type.equals("tag")) && object.has("name")
            && ForgeRegistries.ITEMS.tags() != null) {
            ResourceLocation tagId = ResourceLocation.tryParse(object.get("name").getAsString());
            if (tagId != null) {
                for (Item item : ForgeRegistries.ITEMS.tags().getTag(ItemTags.create(tagId))) {
                    drops.add(item);
                }
            }
        }

        if ((type.equals("minecraft:loot_table") || type.equals("loot_table")) && object.has("name")) {
            ResourceLocation nestedTableId = ResourceLocation.tryParse(object.get("name").getAsString());
            if (nestedTableId != null) {
                drops.addAll(loadLootTable(resourceManager, nestedTableId, visitedTables));
            }
        }

        if (object.has("pools")) {
            collectEntries(resourceManager, object.get("pools"), drops, visitedTables);
        }
        if (object.has("entries")) {
            collectEntries(resourceManager, object.get("entries"), drops, visitedTables);
        }
        if (object.has("children")) {
            collectEntries(resourceManager, object.get("children"), drops, visitedTables);
        }
    }
}