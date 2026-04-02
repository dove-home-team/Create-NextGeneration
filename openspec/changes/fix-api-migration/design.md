## 上下文

Create-NextGeneration 项目是从 1.18 版本迁移到 1.20.1 的附属模组。Create Mod 在 1.20.1 版本中进行了大规模的重构，将许多工具类移动到了独立的 `catnip` 库中。

### 关键变化

1. **catnip 库抽象**: Create 1.20.1 将通用工具类提取到 `net.createmod.catnip` 包
2. **API 路径标准化**: `IHaveGoggleInformation` 移动到 `api` 子包
3. **创造模式标签页重构**: `CreateCreativeModeTab` 类被移除

## 目标 / 非目标

**目标：**
- 修复所有 28 个编译错误
- 更新所有导入路径到 Create 1.20.1 API
- 保持现有功能不变
- 移除不必要的依赖 (`org.jetbrains.annotations`)

**非目标：**
- 重构代码结构
- 添加新功能
- 修复过时 API 警告（仅记录，暂不处理）

## 决策

### 1. Lang.asId() 替换方案

**决策**: 使用 `net.createmod.catnip.lang.Lang.asId()`

**理由**: Create 1.20.1 中 `Lang.asId()` 是一个静态方法，位于 `net.createmod.catnip.lang.Lang` 类中。

```java
// 旧代码
import com.simibubi.create.foundation.utility.Lang;
return Lang.asId(name());

// 新代码
import net.createmod.catnip.lang.Lang;
return Lang.asId(name());
```

### 2. CNGCreativeModeTab 重写方案

**决策**: 直接继承 `CreativeModeTab` 而非 Create 的抽象类

**理由**: `CreateCreativeModeTab` 在 Create 1.20.1 中不存在。使用 Forge 原生 API 更稳定。

```java
// 旧代码
public class CNGCreativeModeTab extends CreateCreativeModeTab {
    public CNGCreativeModeTab() {
        super("next_generation");
    }
}

// 新代码
public class CNGCreativeModeTab extends CreativeModeTab {
    public CNGCreativeModeTab() {
        super(CreativeModeTab.row("next_generation"));
    }
}
```

### 3. REGISTRATE 静态导入修复

**决策**: 使用 `CreateNextGeneration.registrate()` 方法调用

**理由**: `Create.REGISTRATE` 是 Create 模组内部的静态变量，附属模组不应直接访问。使用项目自身的 registrate 实例更符合设计原则。

### 4. Capability 系统迁移

**决策**: 使用 `ForgeCapabilities` 类

**理由**: Forge 1.20.1 将 Capabilities 统一到 `ForgeCapabilities` 类中，这是官方推荐的方式。

```java
// 旧代码
CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY

// 新代码
ForgeCapabilities.FLUID_HANDLER
```

### 5. @NotNull 注解移除

**决策**: 移除 `org.jetbrains.annotations.NotNull`，依赖 Forge 的 nullability 约定

**理由**: Forge 模组通常使用 `@MethodsReturnNonnullByDefault` 包级注解，不需要单独的方法注解。

## 风险 / 权衡

| 风险 | 缓解措施 |
|------|----------|
| Create API 可能在未来版本再次变化 | 保持对 Create 源码的引用，便于追踪 API 变化 |
| CNGCreativeModeTab 的构造函数签名变化 | 参考 Create 1.20.1 的 AllCreativeModeTabs 实现 |
| VoxelShaper 的 API 可能略有不同 | 已验证 `forDirectional()` 方法签名不变 |

## 迁移计划

1. 按文件逐个修复导入
2. 修复后重新编译验证
3. 确保没有引入新的编译错误
