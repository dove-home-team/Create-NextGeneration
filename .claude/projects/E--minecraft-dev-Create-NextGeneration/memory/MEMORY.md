# Create-NextGeneration 项目记忆

## 项目信息

- **项目**: Create-NextGeneration
- **平台**: Minecraft Forge 1.20.1 (正在从 1.18-forge 迁移)
- **依赖**: Create Mod

## 关键文档

### NeoForge/Forge 开发指南
- [neoforge-instructions.md](./neoforge-instructions.md) - NeoForge 1.20.1+ 开发指南，包含注册、方块、方块实体、Capabilities 等

## 项目结构

```
src/main/java/io/github/dovehome/create/next/generation/
├── blockies/           # 方块相关
│   ├── CNGBlocks.java  # 方块注册
│   ├── CNGShapes.java  # 碰撞箱定义
│   └── tile/           # 方块实体
│       ├── CNGBlockEntityTypes.java
│       ├── LargeBasinBlockEntity.java
│       └── behaviour/  # 自定义行为
├── mixin/              # Mixin 类
├── utility/            # 工具类
├── particles/          # 粒子效果
├── config/             # 配置
└── CreateNextGeneration.java  # 主类
```

## 已完成的功能

### Large Basin (大型搅拌盆)
- 支持 1x1, 2x2, 3x3 多方块结构
- 流体和物品存储
- 与 Mechanical Mixer 交互
- 多方块连接使用 Create API 的 ConnectivityHandler

## API 参考

### Create Mod 包结构 (1.20.1)
```
com.simibubi.create.api.connectivity.ConnectivityHandler
com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation
com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer
net.createmod.catnip.math.VecHelper
com.simibubi.create.foundation.utility.CreateLang
```

### Forge Capabilities (1.20.1)
```
ForgeCapabilities.ITEM_HANDLER
ForgeCapabilities.FLUID_HANDLER
```

## 注意事项

1. **Mixins**: 所有新 mixin 必须在 `createnextgeneration.mixins.json` 中注册
2. **Registrate**: 方块和物品注册使用 CreateRegistrate
3. **包路径**: 注意 1.18 和 1.20.1 之间的包路径变化

---

*最后更新: 2026-03-03*
