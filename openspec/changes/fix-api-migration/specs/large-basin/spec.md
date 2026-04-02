## 修改需求

### 需求:LargeBasinBlockEntity API 兼容性
LargeBasinBlockEntity 必须使用 Create 1.20.1 的正确 API 路径，以确保编译通过和运行时兼容。

#### 场景:导入路径正确
- **当** 编译 LargeBasinBlockEntity.java
- **那么** 所有导入必须指向 Create 1.20.1 的有效 API 路径

#### 场景:Capability 查询正确
- **当** 调用 getCapability 方法
- **那么** 必须使用 ForgeCapabilities.FLUID_HANDLER 和 ForgeCapabilities.ITEM_HANDLER

### 需求:LargeBasinBlock 枚举序列化
LargeBasinBlock.Shape 枚举必须正确实现 getSerializedName 方法。

#### 场景:枚举名称转换
- **当** 调用 Shape.getSerializedName()
- **那么** 返回枚举常量的 kebab-case 名称

### 需求:CNGCreativeModeTab 功能保持
CNGCreativeModeTab 必须继续作为有效的创造模式标签页工作。

#### 场景:标签页注册
- **当** 模组加载时
- **那么** CNGCreativeModeTab 必须成功注册并显示在创造模式菜单中

#### 场景:图标显示
- **当** 玩家打开创造模式标签页
- **那么** 标签页必须显示正确的图标 (EMPTY_BLAZE_BURNER)

### 需求:CNGShapes 碰撞箱定义
CNGShapes 必须使用正确的 VoxelShaper API 定义方块形状。

#### 场景:形状创建
- **当** 调用 CNGShapes 中的静态形状常量
- **那么** 返回有效的 VoxelShape 或 VoxelShaper 对象
