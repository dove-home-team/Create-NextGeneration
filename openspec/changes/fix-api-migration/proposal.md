## 为什么

项目从 Create 1.18 迁移到 Create 1.20.1，存在大量 API 包路径变化和类重命名。当前代码无法编译，有 28 个编译错误需要修复。

## 变更内容

### Create Mod API 包路径迁移

| 旧路径 (1.18) | 新路径 (1.20.1) |
|--------------|-----------------|
| `com.simibubi.create.foundation.utility.Lang` | `net.createmod.catnip.lang.Lang` |
| `com.simibubi.create.foundation.utility.VecHelper` | `net.createmod.catnip.math.VecHelper` |
| `com.simibubi.create.foundation.utility.VoxelShaper` | `net.createmod.catnip.math.VoxelShaper` |
| `com.simibubi.create.foundation.utility.Couple` | `net.createmod.catnip.data.Couple` |
| `com.simibubi.create.content.equipment.goggles.IHaveGoggleInformation` | `com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation` |
| `com.simibubi.create.infrastructure.item.CreateCreativeModeTab` | **已移除** - 需直接继承 `CreativeModeTab` |

### Forge Capabilities 迁移

| 旧 API | 新 API |
|--------|--------|
| `CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY` | `ForgeCapabilities.FLUID_HANDLER` |
| `CapabilityItemHandler.ITEM_HANDLER_CAPABILITY` | `ForgeCapabilities.ITEM_HANDLER` |
| `org.jetbrains.annotations.NotNull` | 移除或使用 Forge 的 `@MethodsReturnNonnullByDefault` |

### Minecraft API 变更

| 旧 API | 新 API |
|--------|--------|
| `net.minecraft.world.level.material.MaterialColor` | `net.minecraft.world.level.material.MapColor` |

### Registrate 静态导入修复

- `CNGBlockEntityTypes`: 移除 `import static com.simibubi.create.Create.REGISTRATE`
- 使用 `CreateNextGeneration.registrate()` 代替

### 过时 API (警告，暂不阻塞)

- `FMLJavaModLoadingContext.get()` → 应使用构造函数注入
- `ModLoadingContext.get()` → 应使用构造函数注入

## 功能 (Capabilities)

### 新增功能

无新增功能 - 这是一个修复/迁移变更。

### 修改功能

- `large-basin`: 修复 LargeBasinBlock 和 LargeBasinBlockEntity 的 API 导入

## 影响

### 受影响的文件

1. `src/main/java/io/github/dovehome/create/next/generation/blockentity/LargeBasinBlockEntity.java`
   - VecHelper, Couple, IHaveGoggleInformation, CapabilityFluidHandler, @NotNull

2. `src/main/java/io/github/dovehome/create/next/generation/block/LargeBasinBlock.java`
   - Lang.asId()

3. `src/main/java/io/github/dovehome/create/next/generation/CNGBlockEntityTypes.java`
   - REGISTRATE 静态导入

4. `src/main/java/io/github/dovehome/create/next/generation/CNGBlocks.java`
   - REGISTRATE 静态导入, MaterialColor

5. `src/main/java/io/github/dovehome/create/next/generation/CNGShapes.java`
   - VoxelShaper

6. `src/main/java/io/github/dovehome/create/next/generation/item/CNGCreativeModeTab.java`
   - CreateCreativeModeTab 不存在

7. `src/main/java/io/github/dovehome/create/next/generation/CreateNextGeneration.java`
   - 过时 API 警告

8. `src/main/java/io/github/dovehome/create/next/generation/CreateNextGenerationClient.java`
   - 过时 API 警告

9. `src/main/java/io/github/dovehome/create/next/generation/particles/CNGParticleTypes.java`
   - 过时 API 警告
