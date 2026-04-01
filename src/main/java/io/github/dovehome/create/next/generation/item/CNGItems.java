package io.github.dovehome.create.next.generation.item;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.item.filter.SmartFilterItem;

public class CNGItems {
    private static final CreateRegistrate REGISTRATE = CreateNextGeneration.registrate();

    public static final ItemEntry<SmartFilterItem> SMART_FILTER = REGISTRATE.item("smart_filter", SmartFilterItem::new)
        .lang("Smart Filter")
        .register();

    public static void register() {
    }
}