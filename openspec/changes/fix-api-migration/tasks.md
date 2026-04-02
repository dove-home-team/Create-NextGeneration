## 1. LargeBasinBlockEntity API 修复

- [x] 1.1 修复 VecHelper 导入: `com.simibubi.create.foundation.utility.VecHelper` → `net.createmod.catnip.math.VecHelper`
- [x] 1.2 修复 Couple 导入: `com.simibubi.create.foundation.utility.Couple` → `net.createmod.catnip.data.Couple`
- [x] 1.3 修复 IHaveGoggleInformation 导入: `com.simibubi.create.content.equipment.goggles.IHaveGoggleInformation` → `com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation`
- [x] 1.4 修复 CapabilityFluidHandler: `CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY` → `ForgeCapabilities.FLUID_HANDLER`
- [x] 1.5 移除 @NotNull 注解和 org.jetbrains.annotations 导入
- [x] 1.6 添加 ForgeCapabilities 导入

## 2. LargeBasinBlock API 修复

- [x] 2.1 修复 Lang 导入: `com.simibubi.create.foundation.utility.Lang` → `net.createmod.catnip.lang.Lang`

## 3. CNGBlockEntityTypes API 修复

- [x] 3.1 移除静态导入: `import static com.simibubi.create.Create.REGISTRATE`
- [x] 3.2 添加正确导入: `import static io.github.dovehome.create.next.generation.CreateNextGeneration.registrate`
- [x] 3.3 修复 REGISTRATE 引用使用 `CreateNextGeneration.registrate()`

## 4. CNGBlocks API 修复

- [x] 4.1 移除静态导入: `import static io.github.dovehome.create.next.generation.CreateNextGeneration.REGISTRATE`
- [x] 4.2 修复 MaterialColor: `net.minecraft.world.level.material.MaterialColor` → `net.minecraft.world.level.material.MapColor`
- [x] 4.3 使用 `CreateNextGeneration.registrate()` 方法调用

## 5. CNGShapes API 修复

- [x] 5.1 修复 VoxelShaper 导入: `com.simibubi.create.foundation.utility.VoxelShaper` → `net.createmod.catnip.math.VoxelShaper`

## 6. CNGCreativeModeTab 重写

- [x] 6.1 移除 CreateCreativeModeTab 导入
- [x] 6.2 重写类继承 `CreativeModeTab` 而非 `CreateCreativeModeTab`
- [x] 6.3 修复构造函数调用

## 7. CreateNextGeneration 过时 API 警告 (可选)

- [x] 7.1 记录 FMLJavaModLoadingContext.get() 过时警告
- [x] 7.2 记录 ModLoadingContext.get() 过时警告

## 8. 验证

- [x] 8.1 运行 `.\gradlew build` 验证编译通过
- [x] 8.2 确认没有新的编译错误
