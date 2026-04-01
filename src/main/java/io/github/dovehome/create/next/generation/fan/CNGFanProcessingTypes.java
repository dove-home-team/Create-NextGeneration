package io.github.dovehome.create.next.generation.fan;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.data.HeatLevelEx;
import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import io.github.dovehome.create.next.generation.recipe.fan.BlazingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.DryingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.FreezingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.LingeringRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public final class CNGFanProcessingTypes {
    public static final DryingType DRYING = register("drying", new DryingType());
    public static final FreezingType FREEZING = register("freezing", new FreezingType());
    public static final BlazingType BLAZING = register("blazing", new BlazingType());
    public static final LingeringType LINGERING = register("lingering", new LingeringType());

    private CNGFanProcessingTypes() {
    }

    public static void init() {
    }

    private static <T extends FanProcessingType> T register(String path, T type) {
        return Registry.register(CreateBuiltInRegistries.FAN_PROCESSING_TYPE,
            new ResourceLocation(CreateNextGeneration.MODID, path), type);
    }

    @SuppressWarnings("unchecked")
    private static <W extends RecipeWrapper, R extends com.simibubi.create.content.processing.recipe.ProcessingRecipe<W>> Optional<R> findRecipe(
        Level level, ItemStack stack, CNGRecipeTypes recipeType, Supplier<W> wrapperFactory, Class<R> recipeClass) {
        W wrapper = wrapperFactory.get();
        wrapper.setItem(0, stack);
        Optional<R> directRecipe = (Optional<R>) level.getRecipeManager().getRecipeFor((RecipeType<R>) recipeType.getType(), wrapper, level);
        if (directRecipe.isPresent()) {
            return directRecipe;
        }
        return com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe.getRecipe(level, wrapper,
            (RecipeType<R>) recipeType.getType(), recipeClass);
    }

    private abstract static class AbstractProcessingType<W extends RecipeWrapper, R extends com.simibubi.create.content.processing.recipe.ProcessingRecipe<W>>
        implements FanProcessingType {
        protected abstract CNGRecipeTypes recipeType();

        protected abstract Supplier<W> wrapperFactory();

        protected abstract Class<R> recipeClass();

        private Optional<R> findRecipe(ItemStack stack, Level level) {
            return CNGFanProcessingTypes.findRecipe(level, stack, recipeType(), wrapperFactory(), recipeClass());
        }

        @Override
        public boolean canProcess(ItemStack stack, Level level) {
            return findRecipe(stack, level).isPresent();
        }

        @Override
        public List<ItemStack> process(ItemStack stack, Level level) {
            Optional<R> recipe = findRecipe(stack, level);
            return recipe.map(value -> RecipeApplier.applyRecipeOn(level, stack, value, true)).orElse(null);
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
        }
    }

    public static class DryingType extends AbstractProcessingType<DryingRecipe.DryingWrapper, DryingRecipe> {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            return true;
        }

        @Override
        public int getPriority() {
            return -100;
        }

        @Override
        protected CNGRecipeTypes recipeType() {
            return CNGRecipeTypes.DRYING;
        }

        @Override
        protected Supplier<DryingRecipe.DryingWrapper> wrapperFactory() {
            return DryingRecipe.DryingWrapper::new;
        }

        @Override
        protected Class<DryingRecipe> recipeClass() {
            return DryingRecipe.class;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(6) != 0) {
                return;
            }
            level.addParticle(ParticleTypes.CLOUD, pos.x, pos.y + 0.2f, pos.z, 0, 0.01f, 0);
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            particleAccess.setColor(0xDCC9A3);
            particleAccess.setAlpha(0.35f);
            if (random.nextFloat() < 1 / 16f) {
                particleAccess.spawnExtraParticle(ParticleTypes.CLOUD, 0.1f);
            }
        }
    }

    public static class FreezingType extends AbstractProcessingType<FreezingRecipe.FreezingWrapper, FreezingRecipe> {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            return level.getBlockState(pos).is(Blocks.POWDER_SNOW);
        }

        @Override
        public int getPriority() {
            return 250;
        }

        @Override
        protected CNGRecipeTypes recipeType() {
            return CNGRecipeTypes.FREEZING;
        }

        @Override
        protected Supplier<FreezingRecipe.FreezingWrapper> wrapperFactory() {
            return FreezingRecipe.FreezingWrapper::new;
        }

        @Override
        protected Class<FreezingRecipe> recipeClass() {
            return FreezingRecipe.class;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(4) != 0) {
                return;
            }
            level.addParticle(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 0.2f, pos.z, 0, 0.02f, 0);
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            particleAccess.setColor(0xD8F3FF);
            particleAccess.setAlpha(0.8f);
            if (random.nextFloat() < 1 / 8f) {
                particleAccess.spawnExtraParticle(ParticleTypes.SNOWFLAKE, 0.15f);
            }
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            if (entity instanceof LivingEntity livingEntity && !level.isClientSide) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 0, false, false));
            }
        }
    }

    public static class BlazingType extends AbstractProcessingType<BlazingRecipe.BlazingWrapper, BlazingRecipe> {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            if (!level.getBlockState(pos).hasProperty(BlazeBurnerBlock.HEAT_LEVEL)) {
                return false;
            }
            return level.getBlockState(pos).getValue(BlazeBurnerBlock.HEAT_LEVEL).isAtLeast(HeatLevelEx.HOT_HEATED);
        }

        @Override
        public int getPriority() {
            return 150;
        }

        @Override
        protected CNGRecipeTypes recipeType() {
            return CNGRecipeTypes.BLAZING;
        }

        @Override
        protected Supplier<BlazingRecipe.BlazingWrapper> wrapperFactory() {
            return BlazingRecipe.BlazingWrapper::new;
        }

        @Override
        protected Class<BlazingRecipe> recipeClass() {
            return BlazingRecipe.class;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(5) != 0) {
                return;
            }
            level.addParticle(ParticleTypes.FLAME, pos.x, pos.y + 0.25f, pos.z, 0, 0.03f, 0);
            if (level.random.nextBoolean()) {
                level.addParticle(ParticleTypes.SMOKE, pos.x, pos.y + 0.15f, pos.z, 0, 0.02f, 0);
            }
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            particleAccess.setColor(0xFF7A1A);
            particleAccess.setAlpha(0.65f);
            if (random.nextFloat() < 1 / 16f) {
                particleAccess.spawnExtraParticle(ParticleTypes.FLAME, 0.2f);
            }
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            if (!level.isClientSide && !entity.fireImmune()) {
                entity.setSecondsOnFire(4);
            }
        }
    }

    public static class LingeringType extends AbstractProcessingType<LingeringRecipe.LingeringWrapper, LingeringRecipe> {
        @Override
        public boolean isValidAt(Level level, BlockPos pos) {
            return !level.getEntitiesOfClass(AreaEffectCloud.class, new AABB(pos).inflate(0.5f)).isEmpty();
        }

        @Override
        public int getPriority() {
            return 400;
        }

        @Override
        protected CNGRecipeTypes recipeType() {
            return CNGRecipeTypes.LINGERING;
        }

        @Override
        protected Supplier<LingeringRecipe.LingeringWrapper> wrapperFactory() {
            return LingeringRecipe.LingeringWrapper::new;
        }

        @Override
        protected Class<LingeringRecipe> recipeClass() {
            return LingeringRecipe.class;
        }

        @Override
        public void spawnProcessingParticles(Level level, Vec3 pos) {
            if (level.random.nextInt(5) != 0) {
                return;
            }
            level.addParticle(ParticleTypes.ENTITY_EFFECT, pos.x, pos.y + 0.3f, pos.z, 0.4f, 0.0f, 0.8f);
        }

        @Override
        public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
            particleAccess.setColor(0x9E72FF);
            particleAccess.setAlpha(0.7f);
            if (random.nextFloat() < 1 / 12f) {
                particleAccess.spawnExtraParticle(ParticleTypes.ENTITY_EFFECT, 0.12f);
            }
        }
    }
}
