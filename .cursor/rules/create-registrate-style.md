# Create & Registrate 代码风格指南

> 适用于 Minecraft 1.20.1 Forge 模组开发，基于 Create mod 源码分析

---

## 一、命名约定

### 1.1 常量命名

| 类型 | 约定 | 示例 |
|------|------|------|
| **方块常量** | 全大写下划线分隔 | `SCHEMATICANNON`, `FLUID_TANK`, `SHAFT` |
| **BlockEntity 常量** | 全大写下划线分隔 | `SCHEMATICANNON`, `BRACKETED_KINETIC` |
| **物品常量** | 全大写下划线分隔 | `CARDBOARD`, `BAR_OF_CHOCOLATE` |
| **注册名（资源名）** | 小写下划线分隔 | `schematicannon`, `fluid_tank`, `shaft` |

### 1.2 类命名

| 类型 | 约定 | 示例 |
|------|------|------|
| **方块类** | PascalCase + `Block` 后缀 | `SchematicannonBlock`, `FluidTankBlock` |
| **BlockEntity 类** | PascalCase + `BlockEntity` 后缀 | `SchematicannonBlockEntity` |
| **BlockEntity 渲染器** | + `Renderer` 后缀 | `SchematicannonRenderer` |
| **BlockEntity 视觉效果** | + `Visual` 后缀 | `SchematicannonVisual` |
| **生成器类** | + `Generator` 后缀 | `BeltGenerator`, `ChainDriveGenerator` |
| **工具类** | 功能描述 + `Gen` / `Helper` | `TagGen`, `BlockStateGen` |

### 1.3 包结构

```
io.github.dovehome.create.next.generation/
├── AllBlocks.java                    # 主方块注册类
├── AllBlockEntityTypes.java          # BlockEntity 注册类
├── AllItems.java                     # 物品注册类
├── AllCreativeModeTabs.java          # 创造模式标签页
├── content/                          # 内容模块（按功能分类）
│   ├── fluids/                       # 流体相关
│   ├── kinetics/                     # 动力学相关
│   ├── logistics/                    # 物流相关
│   └── decoration/                   # 装饰相关
└── foundation/                       # 基础设施
    └── data/                         # 数据生成工具
        ├── CreateRegistrate.java     # 自定义 Registrate
        ├── TagGen.java               # 标签生成工具
        └── BuilderTransformers.java  # 可复用构建器
```

---

## 二、Registrate 方块注册模式 ⭐重要

### 2.1 基本结构

```java
public class AllBlocks {
    // 使用 Create 自定义的 CreateRegistrate（或标准 Registrate）
    private static final CreateRegistrate REGISTRATE = Create.registrate();

    static {
        // 设置默认创造模式标签页
        REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
    }

    // 方块常量声明
    public static final BlockEntry<YourBlock> YOUR_BLOCK = REGISTRATE
        .block("your_block", YourBlock::new)
        // ... 链式配置
        .register();

    // 必须调用此方法以确保类被加载
    public static void register() {}
}
```

### 2.2 简单方块注册模板

```java
// 最简单的方块注册
public static final BlockEntry<Block> SIMPLE_BLOCK = REGISTRATE
    .block("simple_block", Block::new)
    .initialProperties(() -> Blocks.STONE)           // 基于现有方块属性
    .simpleItem()                                      // 简单物品
    .register();
```

### 2.3 标准方块注册模板（推荐）

```java
public static final BlockEntry<SchematicTableBlock> SCHEMATIC_TABLE =
    REGISTRATE.block("schematic_table", SchematicTableBlock::new)
        .initialProperties(() -> Blocks.LECTERN)                    // 初始属性
        .properties(p -> p                                           // 额外属性
            .mapColor(MapColor.PODZOL)
            .forceSolidOn())
        .transform(axeOrPickaxe())                                   // 挖掘工具标签
        .blockstate((ctx, prov) -> prov.horizontalBlock(             // 方块状态
            ctx.getEntry(),
            prov.models().getExistingFile(ctx.getId()),
            0))
        .simpleItem()                                                // 物品
        .register();
```

### 2.4 带自定义物品的方块注册

```java
public static final BlockEntry<CogWheelBlock> COGWHEEL = REGISTRATE
    .block("cogwheel", CogWheelBlock::small)
    .initialProperties(SharedProperties::stone)
    .properties(p -> p.sound(SoundType.WOOD).mapColor(MapColor.DIRT))
    .transform(axeOrPickaxe())
    .blockstate(BlockStateGen.axisBlockProvider(false))
    .item(CogwheelBlockItem::new)      // 自定义 BlockItem 类
    .build()
    .register();
```

### 2.5 带自定义模型/状态的方块注册

```java
public static final BlockEntry<ClutchBlock> CLUTCH = REGISTRATE
    .block("clutch", ClutchBlock::new)
    .initialProperties(SharedProperties::stone)
    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
    .addLayer(() -> RenderType::cutoutMipped)           // 渲染层
    .transform(axeOrPickaxe())
    .blockstate((c, p) -> BlockStateGen.axisBlock(c, p, AssetLookup.forPowered(c, p)))
    .item()
    .transform(customItemModel())
    .register();
```

### 2.6 使用 BuilderTransformers 复用配置

```java
// 定义可复用的配置
public static <B extends EncasedShaftBlock, P> NonNullUnaryOperator<BlockBuilder<B, P>> encasedShaft(
    String casing, Supplier<CTSpriteShiftEntry> casingShift) {
    return builder -> encasedBase(builder, () -> AllBlocks.SHAFT.get())
        .onRegister(CreateRegistrate.connectedTextures(...))
        .blockstate((c, p) -> axisBlock(c, p, ...))
        .item()
        .model(AssetLookup.customBlockItemModel("encased_shaft", "item_" + casing))
        .build();
}

// 使用
public static final BlockEntry<EncasedShaftBlock> ANDESITE_ENCASED_SHAFT =
    REGISTRATE.block("andesite_encased_shaft", p -> new EncasedShaftBlock(p, ...))
        .transform(BuilderTransformers.encasedShaft("andesite", ...))
        .register();
```

---

## 三、BlockEntity 注册模式

### 3.1 基本 BlockEntity 注册

```java
public class AllBlockEntityTypes {
    private static final CreateRegistrate REGISTRATE = Create.registrate();

    public static final BlockEntityEntry<SchematicannonBlockEntity> SCHEMATICANNON = REGISTRATE
        .blockEntity("schematicannon", SchematicannonBlockEntity::new)
        .visual(() -> SchematicannonVisual::new)           // Flywheel 视觉（可选）
        .validBlocks(AllBlocks.SCHEMATICANNON)             // 关联方块
        .renderer(() -> SchematicannonRenderer::new)       // 渲染器（可选）
        .register();

    public static void register() {}
}
```

### 3.2 多方块关联同一 BlockEntity

```java
public static final BlockEntityEntry<BracketedKineticBlockEntity> BRACKETED_KINETIC = REGISTRATE
    .blockEntity("simple_kinetic", BracketedKineticBlockEntity::new)
    .visual(() -> BracketedKineticBlockEntityVisual::create, false)
    .validBlocks(AllBlocks.SHAFT, AllBlocks.COGWHEEL, AllBlocks.LARGE_COGWHEEL)  // 多个方块
    .renderer(() -> BracketedKineticBlockEntityRenderer::new)
    .register();
```

### 3.3 延迟方块关联（动态加载）

```java
public static final BlockEntityEntry<TrackBlockEntity> TRACK = REGISTRATE
    .blockEntity("track", TrackBlockEntity::new)
    .validBlocksDeferred(TrackMaterial::allBlocks)   // 延迟加载
    .register();
```

---

## 四、链式配置方法详解

### 4.1 属性配置方法

| 方法 | 用途 | 示例 |
|------|------|------|
| `.initialProperties(Supplier)` | 基于现有方块的初始属性 | `.initialProperties(() -> Blocks.STONE)` |
| `.properties(Function)` | 添加/修改属性 | `.properties(p -> p.strength(2.0f))` |
| `.transform(Function)` | 应用可复用的配置 | `.transform(pickaxeOnly())` |
| `.addLayer(Supplier)` | 设置渲染层 | `.addLayer(() -> RenderType::cutoutMipped)` |

### 4.2 常用属性设置

```java
.properties(p -> p
    .mapColor(MapColor.METAL)           // 地图颜色
    .strength(3.0f, 3.0f)               // 硬度、爆炸抗性
    .sound(SoundType.METAL)             // 声音
    .noOcclusion()                       // 无遮挡（透明）
    .forceSolidOn()                      // 强制固体
    .forceSolidOff()                     // 强制非固体
    .requiresCorrectToolForDrops()       // 需要正确工具才能掉落
)
```

### 4.3 挖掘工具标签（TagGen 工具）

```java
// 在 TagGen.java 中定义
public static <T extends Block, P> NonNullFunction<BlockBuilder<T, P>, BlockBuilder<T, P>> axeOrPickaxe() {
    return b -> b.tag(BlockTags.MINEABLE_WITH_AXE)
                 .tag(BlockTags.MINEABLE_WITH_PICKAXE);
}

public static <T extends Block, P> NonNullFunction<BlockBuilder<T, P>, BlockBuilder<T, P>> pickaxeOnly() {
    return b -> b.tag(BlockTags.MINEABLE_WITH_PICKAXE);
}

public static <T extends Block, P> NonNullFunction<BlockBuilder<T, P>, BlockBuilder<T, P>> axeOnly() {
    return b -> b.tag(BlockTags.MINEABLE_WITH_AXE);
}

// 使用
.transform(axeOrPickaxe())
.transform(pickaxeOnly())
```

### 4.4 物品创建方法

| 方法 | 用途 | 示例 |
|------|------|------|
| `.simpleItem()` | 创建默认 BlockItem | 最简单的方式 |
| `.item()` | 开始物品配置链 | 需要自定义时使用 |
| `.item(CustomItem::new)` | 使用自定义 BlockItem 类 | 需要特殊行为时 |
| `.item().build()` | 完成物品配置 | 返回方块构建器 |

---

## 五、创造模式标签页

### 5.1 创建标签页

```java
public class AllCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Create.ID);

    public static final RegistryObject<CreativeModeTab> BASE_CREATIVE_TAB = REGISTER.register("base",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.create.base"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> AllBlocks.COGWHEEL.asStack())
            .displayItems(new RegistrateDisplayItemsGenerator(true, BASE_CREATIVE_TAB))
            .build());

    public static void register() {
        REGISTER.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
```

### 5.2 设置标签页

```java
// 在 AllBlocks 中设置默认标签页
static {
    REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
}

// 或者针对特定方块设置不同标签页
public static final BlockEntry<?> PALETTE_BLOCK = REGISTRATE
    .block("palette_block", Block::new)
    .creativeTab(AllCreativeModeTabs.PALETTES_CREATIVE_TAB)  // 不同标签页
    .register();
```

---

## 六、Create 特有接口与工具

### 6.1 IBE 接口（BlockEntity 关联）

```java
// 方块实现 IBE<T> 接口
public class FluidVaultBlock extends Block implements IBE<FluidVaultBlockEntity> {

    @Override
    public Class<FluidVaultBlockEntity> getBlockEntityClass() {
        return FluidVaultBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidVaultBlockEntity> getBlockEntityType() {
        return AllBlockEntityTypes.FLUID_VAULT.get();
    }
}
```

### 6.2 IWrenchable 接口（扳手交互）

```java
public class YourBlock extends Block implements IWrenchable {
    // 自动支持 Create 扳手的拆卸/旋转功能
}
```

### 6.3 SharedProperties（通用属性预设）

```java
// 常用属性预设
public class SharedProperties {
    public static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(3.0f, 3.0f);
    }

    public static BlockBehaviour.Properties softMetal() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(1.5f, 6.0f);
    }
}

// 使用
.initialProperties(SharedProperties::stone)
```

---

## 七、迁移指南：从 DeferredRegister 到 Registrate

### 7.1 当前项目的写法（DeferredRegister）

```java
// 当前 CNGBlocks.java
public enum CNGBlocks {
    fluid_vault_block("fluid_vault_block", FluidVaultBlock::new);

    private static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, CreateNextGeneration.MODID);

    public final RegistryObject<Block> block;

    CNGBlocks(String registerName, Function<BlockBehaviour.Properties, ? extends Block> factory) {
        this.block = BLOCKS.register(registerName, () -> factory.apply(BlockBehaviour.Properties.of()));
    }
}
```

### 7.2 推荐的 Registrate 写法

```java
// 推荐 AllBlocks.java
public class AllBlocks {
    private static final CreateRegistrate REGISTRATE = CreateNextGeneration.registrate();

    static {
        REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB);
    }

    public static final BlockEntry<FluidVaultBlock> FLUID_VAULT = REGISTRATE
        .block("fluid_vault", FluidVaultBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.strength(5.0f, 6.0f))
        .transform(pickaxeOnly())
        .blockstate((ctx, prov) -> prov.simpleBlock(ctx.getEntry(), prov.models()
            .getExistingFile(ctx.getId())))
        .simpleItem()
        .register();

    public static void register() {}
}
```

---

## 八、最佳实践清单

### 注册相关

- [ ] 使用 `BlockEntry<T>` 而不是 `RegistryObject<Block>`
- [ ] 所有注册常量声明为 `public static final`
- [ ] 使用 `.register()` 结束链式调用
- [ ] 在类末尾添加 `public static void register() {}` 确保类加载

### 命名相关

- [ ] Java 常量使用 `SCREAMING_SNAKE_CASE`
- [ ] 资源名使用 `lowercase_snake_case`
- [ ] 类名使用 `PascalCase` 并添加适当后缀

### 代码组织

- [ ] 将可复用配置提取到 `BuilderTransformers`
- [ ] 将工具标签配置提取到 `TagGen`
- [ ] 使用 `SharedProperties` 提供常用属性预设

### 功能完整

- [ ] 方块注册时设置适当的挖掘工具标签
- [ ] 实现必要的 Create 接口（`IWrenchable`, `IBE<T>` 等）
- [ ] BlockEntity 与方块正确关联
- [ ] 设置创造模式标签页

---

## 九、常见问题

### Q1: 为什么要使用 Registrate 而不是 DeferredRegister？

Registrate 提供：
- 链式 API，代码更简洁
- 自动生成模型、状态、语言文件
- 内置数据生成支持
- 更好的类型安全

### Q2: `.transform()` 是什么？

`transform()` 接收一个函数，将当前构建器传入并返回处理后的构建器。用于复用配置逻辑：

```java
// 等价于
BlockBuilder builder = REGISTRATE.block("name", Block::new);
builder = pickaxeOnly().apply(builder);
```

### Q3: 如何处理复杂的多状态方块？

使用自定义 `BlockStateGenerator`：

```java
.blockstate(new BeltGenerator()::generate)
// 或
.blockstate((ctx, prov) -> {
    // 手动生成状态和模型
})
```

---

## 十、参考资源

- Create 源码：`d:\mc-dev\Create`（1.20.1 分支）
- Registrate 文档：https://github.com/Registrate/Registrate
- Create Wiki：https://createmod.net/

---

*此文档基于 Create mod 1.20.1 版本源码分析生成，供 AI Agent 开发参考*
