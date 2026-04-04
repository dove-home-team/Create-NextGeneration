package io.github.dovehome.create.next.generation.client;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SpriteShifter;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.resources.ResourceLocation;

public class CNGSpriteShifts {
    public static void init() {
    }

    private static SpriteShiftEntry get(ResourceLocation originalLocation, String targetLocation) {
        return SpriteShifter.get(originalLocation, new ResourceLocation(CreateNextGeneration.MODID, targetLocation));
    }

    private static SpriteShiftEntry getBurnerFlame(String targetLocation) {
        return get(Create.asResource("block/blaze_burner_flame"), targetLocation);
    }

    private static Couple<CTSpriteShiftEntry> fluidVault(String name) {
        String prefixed = "block/debug/fluid_vault_" + name;
        return Couple.createWithContext(medium -> CTSpriteShifter.getCT(AllCTTypes.RECTANGLE,
            new ResourceLocation(CreateNextGeneration.MODID, prefixed + "_small"),
            new ResourceLocation(CreateNextGeneration.MODID, prefixed + (medium ? "_medium" : "_large"))));
    }

    public static final SpriteShiftEntry HOT_HEATED_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_hot_heated_scroll");
    public static final SpriteShiftEntry OVERLOAD_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_overload_scroll");
    public static final SpriteShiftEntry COLLAPSE_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_collapse_scroll");
    public static final SpriteShiftEntry DRAGON_BREATH_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_dragon_breath_scroll");
    public static final SpriteShiftEntry GHOST_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_ghost_scroll");
    public static final SpriteShiftEntry GENTLY_BURNER_FLAME = getBurnerFlame("block/blaze_burner_flame_gently_scroll");
    public static final Couple<CTSpriteShiftEntry> FLUID_VAULT_TOP = fluidVault("top");
    public static final Couple<CTSpriteShiftEntry> FLUID_VAULT_FRONT = fluidVault("front");
    public static final Couple<CTSpriteShiftEntry> FLUID_VAULT_SIDE = fluidVault("side");
    public static final Couple<CTSpriteShiftEntry> FLUID_VAULT_BOTTOM = fluidVault("bottom");



}
