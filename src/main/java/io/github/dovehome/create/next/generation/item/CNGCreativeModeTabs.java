package io.github.dovehome.create.next.generation.item;

import com.simibubi.create.AllItems;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Comparator;

public class CNGCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateNextGeneration.MODID);

    public static final RegistryObject<CreativeModeTab> NEXT_GENERATION_TAB = REGISTER.register("next_generation",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.createnextgeneration"))
                    .icon(() -> new ItemStack(AllItems.EMPTY_BLAZE_BURNER.get()))
                                        .displayItems((parameters, output) -> ForgeRegistries.ITEMS.getValues()
                                                        .stream()
                                                        .filter(item -> {
                                                                var key = ForgeRegistries.ITEMS.getKey(item);
                                                                return key != null && CreateNextGeneration.MODID.equals(key.getNamespace());
                                                        })
                                                        .sorted(Comparator.comparing(item -> ForgeRegistries.ITEMS.getKey(item).getPath()))
                                                        .forEach(output::accept))
                    .build());
}
