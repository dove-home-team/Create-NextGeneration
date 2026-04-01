package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.processing.sequenced.IAssemblyRecipe;
import io.github.dovehome.create.next.generation.recipe.CNGSequencedAssemblySubCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

@Mixin(value = SplashingRecipe.class, remap = false)
public abstract class MixinSplashingRecipe implements IAssemblyRecipe {
    @Override
    public void addAssemblyIngredients(List<Ingredient> list) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public Component getDescriptionForAssembly() {
        return Component.literal("Splash with Fan");
    }

    @Override
    public void addRequiredMachines(Set<ItemLike> list) {
        list.add(AllBlocks.ENCASED_FAN.get());
    }

    @Override
    public Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory() {
        return () -> CNGSequencedAssemblySubCategory.AssemblyFanProcessing::new;
    }
}