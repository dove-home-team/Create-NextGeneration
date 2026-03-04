# NeoForge 1.20.1+ 开发指南

本文档总结了 NeoForge 开发的关键概念和最佳实践，适用于 Create-NextGeneration 项目的后续开发。

## 官方文档链接

- **主文档**: https://docs.neoforged.net/
- **入门指南**: https://docs.neoforged.net/docs/gettingstarted/
- **方块**: https://docs.neoforged.net/docs/blocks/
- **方块实体**: https://docs.neoforged.net/docs/blockentities/
- **物品**: https://docs.neoforged.net/docs/items/
- **Capabilities**: https://docs.neoforged.net/docs/datastorage/capabilities/
- **注册表**: https://docs.neoforged.net/docs/concepts/registries/
- **资源文件**: https://docs.neoforged.net/docs/resources/

## 前置要求

- **Java 21** - NeoForge 1.21+ 要求 Java 21
- **Gradle** - 使用项目提供的 Gradle Wrapper
- **IDE** - IntelliJ IDEA 或 Eclipse（推荐 IntelliJ）

---

## 1. 注册系统 (Registries)

### 1.1 使用 DeferredRegister

```java
// 创建 DeferredRegister
public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(
    BuiltInRegistries.BLOCKS,
    "yourmodid"
);

// 注册方块
public static final DeferredHolder<Block, MyBlock> MY_BLOCK = BLOCKS.register(
    "my_block",
    () -> new MyBlock(BlockBehaviour.Properties.of()
        .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("yourmodid", "my_block")))
        .destroyTime(2.0f)
        .explosionResistance(10.0f)
    )
);

// 在模组构造函数中注册
public MyMod(IEventBus modBus) {
    BLOCKS.register(modBus);
}
```

### 1.2 专用 DeferredRegister

```java
// 方块专用
public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("yourmodid");

// 物品专用
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("yourmodid");

// 简化注册
public static final DeferredBlock<Block> EXAMPLE = BLOCKS.registerSimpleBlock(
    "example",
    props -> props.destroyTime(1.0f)
);
```

---

## 2. 方块 (Blocks)

### 2.1 基本方块属性

```java
BlockBehaviour.Properties.of()
    .setId(ResourceKey.create(Registries.BLOCK, registryName)) // 必须设置
    .destroyTime(2.0f)           // 破坏时间（石头1.5，泥土0.5，黑曜石50）
    .explosionResistance(10.0f)  // 爆炸抗性
    .sound(SoundType.STONE)      // 声音类型
    .lightLevel(state -> 7)      // 光照等级 (0-15)
    .friction(0.6f)              // 摩擦力（默认0.6，冰0.98）
    .randomTicks()               // 启用随机 tick
```

### 2.2 自定义方块类

```java
public class MyBlock extends Block implements EntityBlock {
    public MyBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MyBlockEntity(pos, state);
    }

    // 放置时的行为
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
    }

    // 移除时的行为
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            level.removeBlockEntity(pos);
        }
    }
}
```

### 2.3 BlockItem 注册

方块和物品分别注册，BlockItem 用于背包中的物品形式：

```java
// 注册 BlockItem
public static final DeferredItem<BlockItem> MY_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
    MY_BLOCK // 使用方块的 registry name
);
```

---

## 3. 方块实体 (Block Entities)

### 3.1 创建方块实体

```java
public class MyBlockEntity extends BlockEntity {
    public MyBlockEntity(BlockPos pos, BlockState state) {
        super(MyBlockEntityTypes.MY_BLOCK_ENTITY.get(), pos, state);
    }
}
```

### 3.2 注册方块实体类型

```java
public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
    DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "yourmodid");

public static final Supplier<BlockEntityType<MyBlockEntity>> MY_BLOCK_ENTITY =
    BLOCK_ENTITY_TYPES.register("my_block_entity",
        () -> new BlockEntityType<>(
            MyBlockEntity::new,
            false,  // 是否仅 OP 可以加载 NBT
            MY_BLOCK.get()  // 可关联的方块
        )
    );
```

### 3.3 数据存储

```java
public class MyBlockEntity extends BlockEntity {
    private int value;

    // 读取数据
    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.value = input.getIntOr("value", 0);
    }

    // 保存数据
    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("value", this.value);
    }

    // 修改数据后必须调用
    public void setValue(int value) {
        this.value = value;
        setChanged(); // 标记需要保存
    }
}
```

### 3.4 Ticking

```java
// 在方块类中
public class MyBlock extends Block implements EntityBlock {
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == MY_BLOCK_ENTITY.get() ? (BlockEntityTicker<T>) MyBlockEntity::tick : null;
    }
}

// 在方块实体类中
public class MyBlockEntity extends BlockEntity {
    public static void tick(Level level, BlockPos pos, BlockState state, MyBlockEntity be) {
        // 每 tick 执行的逻辑
        // 注意性能优化，避免复杂计算
    }
}
```

### 3.5 数据同步

```java
public class MyBlockEntity extends BlockEntity {
    // Chunk 加载时同步
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);
    }

    // Block 更新时同步
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // 触发同步（服务器端）
    public void sync() {
        level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 16);
    }
}
```

---

## 4. Capabilities

### 4.1 NeoForge 提供的 Capabilities

- **IItemHandler** - 物品库存
  - `Capabilities.ItemHandler.BLOCK` - 方块自动化库存
  - `Capabilities.ItemHandler.ENTITY` - 实体库存
  - `Capabilities.ItemHandler.ITEM` - 物品栈库存

- **IFluidHandler** - 流体库存
  - `Capabilities.FluidHandler.BLOCK` - 方块流体库存
  - `Capabilities.FluidHandler.ENTITY` - 实体流体库存
  - `Capabilities.FluidHandler.ITEM` - 物品栈流体库存

- **IEnergyStorage** - 能量容器
  - `Capabilities.EnergyStorage.BLOCK`
  - `Capabilities.EnergyStorage.ENTITY`
  - `Capabilities.EnergyStorage.ITEM`

### 4.2 查询 Capability

```java
// 查询方块的 Capability
IItemHandler handler = level.getCapability(
    Capabilities.ItemHandler.BLOCK,
    pos,
    Direction.NORTH  // 上下文参数，通常为方向
);
if (handler != null) {
    // 使用 handler
}
```

### 4.3 注册 Capability Provider

```java
@SubscribeEvent
public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
        Capabilities.ItemHandler.BLOCK,
        MY_BLOCK_ENTITY_TYPE,
        (be, side) -> be.getItemHandler()
    );

    event.registerBlockEntity(
        Capabilities.FluidHandler.BLOCK,
        MY_BLOCK_ENTITY_TYPE,
        (be, side) -> be.getFluidHandler()
    );
}
```

### 4.4 Capability 缓存（性能优化）

```java
private BlockCapabilityCache<IItemHandler, @Nullable Direction> capCache;

// 在某个初始化方法中
this.capCache = BlockCapabilityCache.create(
    Capabilities.ItemHandler.BLOCK,
    level,
    pos,
    Direction.NORTH,
    () -> !this.isRemoved(),  // 有效性检查
    () -> onCapInvalidate()    // 失效监听器
);

// 使用
IItemHandler handler = this.capCache.getCapability();
```

### 4.5 失效通知

```java
// 当 capability 变化、出现或消失时必须调用
level.invalidateCapabilities(pos);
```

---

## 5. 资源文件

### 5.1 资源结构

```
src/main/resources/
├── assets/yourmodid/
│   ├── blockstates/          # 方块状态
│   ├── models/
│   │   ├── block/            # 方块模型
│   │   └── item/             # 物品模型
│   ├── textures/
│   │   ├── block/            # 方块纹理
│   │   └── item/             # 物品纹理
│   ├── lang/
│   │   └── en_us.json        # 语言文件
│   └── sounds/               # 音效
└── data/yourmodid/
    ├── loot_tables/          # 战利品表
    ├── recipes/              # 配方
    ├── tags/                 # 标签
    └── worldgen/             # 世界生成
```

### 5.2 数据生成 (Datagen)

```java
@SubscribeEvent
public static void gatherData(GatherDataEvent.Client event) {
    event.createProvider(MyRecipeProvider.Runner::new);
    event.createProvider(MyLanguageProvider::new);
    // ...
}
```

---

## 6. Mixin 注意事项

### 6.1 Mixin 配置

```json
{
    "required": true,
    "minVersion": "0.8",
    "package": "com.example.mymod.mixin",
    "compatibilityLevel": "JAVA_17",
    "refmap": "mymod.refmap.json",
    "mixins": [
        "MyMixin"
    ],
    "injectors": {
        "defaultRequire": 1
    }
}
```

### 6.2 Mixin 目标查找

- 使用 `@Mixin(value = TargetClass.class, remap = false)` 避免重映射问题
- 使用 `@Accessor` 访问私有字段
- 使用 `@Invoker` 调用私有方法

---

## 7. 从 Forge 1.18/1.20.1 迁移到 NeoForge

### 7.1 API 变化

| Forge 1.20.1 | NeoForge 1.21+ |
|--------------|----------------|
| `Capability<T>` | `BlockCapability<T, C>` |
| `LazyOptional<T>` | 直接返回对象或 `null` |
| `CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY` | `Capabilities.FluidHandler.BLOCK` |
| `CapabilityItemHandler.ITEM_HANDLER_CAPABILITY` | `Capabilities.ItemHandler.BLOCK` |
| `CompoundTag` (NBT) | `ValueInput`/`ValueOutput` |
| `Block#onRemove` | `BlockBehaviour#onRemove` |

### 7.2 包结构变化

```
com.simibubi.create.foundation.utility.VecHelper  →  net.createmod.catnip.math.VecHelper
com.simibubi.create.foundation.utility.Lang      →  com.simibubi.create.foundation.utility.CreateLang
```

---

## 8. 常见问题和最佳实践

### 8.1 性能优化

- 使用 `BlockCapabilityCache` 缓存频繁查询的 capabilities
- 在 tick 方法中避免复杂计算，使用缓存或每隔 N ticks 计算
- 数据变化时调用 `setChanged()`

### 8.2 安全检查

```java
// Capability 查询后的安全检查
IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
if (handler != null) {
    // 安全使用
}

// BlockEntity 可能已被销毁
if (level.getBlockEntity(pos) instanceof MyBlockEntity be) {
    // 安全使用
}
```

### 8.3 端侧分离

- 客户端代码只在物理客户端运行
- 服务器代码在专用服务器运行
- 使用 `DistExecutor` 或 `@OnlyIn` 注解时需谨慎

---

## 更新日志

- **2026-03-03**: 初始版本，基于 NeoForge 1.21.11 文档
