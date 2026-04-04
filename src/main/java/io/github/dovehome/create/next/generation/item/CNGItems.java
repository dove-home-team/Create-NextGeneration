package io.github.dovehome.create.next.generation.item;

import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.item.filter.SmartFilterItem;
import io.github.dovehome.create.next.generation.item.redstone.WirelessSignalFilterItem;

public class CNGItems {
    private static final CreateRegistrate REGISTRATE = CreateNextGeneration.registrate();

    public static final ItemEntry<SmartFilterItem> SMART_FILTER = REGISTRATE.item("smart_filter", SmartFilterItem::new)
        .lang("Smart Filter")
        .model(AssetLookup.existingItemModel())
        .register();

    public static final ItemEntry<WirelessSignalFilterItem> WIRELESS_SIGNAL_FILTER =
        REGISTRATE.item("wireless_signal_filter", WirelessSignalFilterItem::new)
            .lang("Wireless Signal Filter")
            .model(AssetLookup.existingItemModel())
            .register();

    public static void register() {
    }
}