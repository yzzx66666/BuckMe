# Buckme — 个人记账与储蓄目标管理 App

Buckme 是一款离线优先的 Android 个人记账应用。它用简单直观的方式记录日常收支，并通过
**五个阶段的小人角色**把存钱进度可视化 —— 从"穷光蛋"一路逆袭成"人生赢家"。

> 全部数据保存在本地 Room 数据库，无需注册、无需联网。

---

## 技术栈

| 领域 | 方案 |
| --- | --- |
| 语言 | Kotlin |
| UI | Jetpack Compose + Material 3（Buckme 紫色主题） |
| 架构 | MVVM（Repository + ViewModel + StateFlow） |
| 本地存储 | Room（KSP 注解处理） |
| 导航 | Navigation Compose |
| 异步 | Kotlin Coroutines / Flow |
| 播放视频 | VideoView + AndroidView |

### 版本

- AGP `9.4.1`，Gradle `9.6.0`，Kotlin `2.2.10`
- compileSdk / targetSdk `37`，minSdk `24`
- Compose BOM `2025.09.01`（解析为 material3 `1.4.0` + foundation `1.10.0`）
- Room `2.8.5`

---

## 功能

### 1. 启动流程
- 启动时播放 `res/raw/intro_video.mp4`（全屏、右上角"跳过"）。
- 播放结束或点击跳过 → 进入首页。
- **视频缺失时自动跳过**，不会崩溃。放入视频文件后即自动生效。

### 2. 首页
- **上部紫色渐变账户卡片**：Logo、账户名"活期账户"、余额。整卡可点击。
- 点击弹出 **BottomSheet 操作菜单**：
  - 记录支出 → 支出页面
  - 元交自己 → 收入页面
  - 查看交易 → 交易页面
- **下部淡紫色储蓄目标卡片**：动态小人、已存金额、距离目标差额、目标名称、
  进度条与百分比。整卡可点击 → 储蓄目标管理页面。

### 3. 收入（元交自己）/ 支出
- 分类：收入（工资/奖金/零花钱/兼职/其他）、支出（餐饮/交通/购物/娱乐/学习/生活/医疗/其他）。
- 金额校验：必须 > 0、最多两位小数（输入框实时过滤）。
- 可选择日期、填写备注。
- **支出超过余额时会弹窗二次确认**，但仍允许保存（不丢弃真实发生的支出）。

### 4. 交易记录
- 顶部统计：当前余额 / 总收入 / 总支出。
- 筛选：全部 / 收入 / 支出。
- 按时间倒序；收入绿色 `+`、支出红色 `-`。
- 删除需二次确认，删除后余额自动重算。
- 无记录时显示空状态。

### 5. 储蓄目标管理
- 修改目标名称、目标金额。
- 展示当前角色状态、进度条、完成百分比。
- **已存金额只读显示，实时跟随账户余额**（不可单独编辑）。

### 6. 设置
- Buckme Logo 与版本信息。
- 修改账户初始余额。
- 储蓄目标管理入口。
- 关于与数据说明。

---

## 小人角色系统

角色图由 `characters/mascot_five_stage_reference.webp` 加工而来，输出 5 张
**512×512 透明背景 PNG**（统一缩放，视觉中心一致）：

| 文件 | 进度区间 | 状态 |
| --- | --- | --- |
| `mascot_poor.png` | 0% ≤ p < 10% | 穷光蛋 |
| `mascot_struggling.png` | 10% ≤ p < 30% | 努力攒钱 |
| `mascot_neutral.png` | 30% ≤ p < 60% | 逐渐充实 |
| `mascot_near_goal.png` | 60% ≤ p < 100% | 接近目标 |
| `mascot_goal_reached.png` | p ≥ 100% | 目标达成 |

首页小人带轻微上下浮动动画；状态切换由数据驱动，无需手动干预。

---

## 核心业务规则

### 金额精度
所有金额以 **整数分（Long）** 存储，杜绝浮点误差。

```
$100.00  →  10000
```

### 账户余额（唯一数据源）
```
当前余额 = 初始余额 + Σ收入 − Σ支出
```
- 初始余额默认 `$100.00`（10000 分），可在设置中修改。
- 删除交易后余额自动重算。

### 储蓄进度
```
progress  = savedAmount / targetAmount * 100
remaining = max(targetAmount − savedAmount, 0)
surplus   = max(savedAmount − targetAmount, 0)
```
- 目标金额为 0 / 已存为负 → 进度按 0 处理，不会除零。
- 进度条最大显示 100%，超过部分显示为"超额完成金额"。

> **账户余额与储蓄已存金额是同一笔钱，共用一个数据源。**
> `已存金额 = 账户余额`（余额为负时按 0 计算）。
> 记录收入 → 余额增加 → 储蓄进度增加；记录支出 → 余额减少 → 储蓄进度减少。
> 储蓄页面不能再手改已存金额，只需设置**目标名称**与**目标金额**。

---

## 数据库

```
buckme_database
├── transactions        (id, amountInCents, transactionType, category, description, timestamp, createdAt)
├── savings_goals       (id, goalName, targetAmountInCents, savedAmountInCents, createdAt, updatedAt)
└── account_settings    (id, accountName, openingBalanceInCents, currencyCode)
```

首次创建数据库时通过 `RoomDatabase.Callback` 写入默认值：
账户余额 `$100.00`、目标"家庭储蓄" `$5,000.00`、已存 `$0.00`。

---

## 项目结构

```
app/src/main/java/com/example/buckme/
├── MainActivity.kt
├── data/
│   ├── entity/        TransactionEntity / SavingsGoalEntity / AccountSettingsEntity
│   ├── dao/           BuckMeDao
│   ├── database/      BuckMeDatabase（含默认数据回调）
│   └── repository/    BuckMeRepository（余额与进度聚合）
├── utils/
│   ├── AmountFormatter.kt   金额格式化 / 解析 / 日期
│   └── MascotUtils.kt       进度计算 + 阶段判定
├── viewmodel/
│   └── BuckMeViewModel.kt   HomeScreenUiState / TransactionScreenUiState
└── ui/
    ├── theme/         Color / Theme / Type
    ├── splash/        SplashVideoScreen
    ├── home/          HomeScreen / AccountActionBottomSheet
    ├── income/        IncomeScreen
    ├── expense/       ExpenseScreen
    ├── transaction/   TransactionScreen
    ├── goal/          SavingsGoalScreen
    ├── settings/      SettingsScreen
    └── navigation/    BuckMeAppNavigation
```

资源：`app/src/main/res/drawable-nodpi/`（Logo + 5 张小人）、`res/raw/intro_video.mp4`。

---

## 构建与运行

### 构建

```powershell
# Windows / PowerShell
$env:JAVA_HOME = 'D:\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

### 安装运行

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.buckme/.MainActivity
```

### 使用 Android Studio
直接打开项目 → `Run 'app'`。

---

## 添加启动视频

把视频放到：

```
app/src/main/res/raw/intro_video.mp4
```

文件名必须为 `intro_video.mp4`。若不存在，App 会直接进入首页。

---

## 已验证内容

**Gradle 构建**：`clean assembleDebug` 成功，无编译错误、无 Kotlin 警告。

**真机/模拟器运行**（Medium_Phone AVD, Android 37）逐步验证：

| 场景 | 结果 |
| --- | --- |
| 冷启动（无视频） | 直接进入首页，无崩溃 |
| 首页渲染 | 紫色渐变账户卡 `$100.00` + 储蓄已存 `$100.00`、进度 2.0%、`mascot_poor` |
| 账户卡片 → BottomSheet | 三个操作项正常弹出 |
| 收入 `$1,400` | 余额与储蓄同变 `$1,500.00`，进度 30.0%，小人切换为「逐渐充实」 |
| 支出 `$500` | 余额与储蓄同降 `$1,000.00`，进度 20.0%，小人降回「努力攒钱」 |
| 储蓄页 | 已存金额只读且跟随余额，可改目标名称与目标金额 |
| 支出超余额 `$999.99` | 触发余额不足确认弹窗 |
| 交易页 | 统计/筛选/列表均正确（收入绿色 +$250.50） |
| 删除交易记录 | 余额与储蓄进度同步重算 |
| 收入/支出筛选 | 过滤正确，空状态显示正常 |
| 设置页 | Logo、版本、初始余额、目标入口正常 |

**业务逻辑校验**：金额格式化/解析、阶段阈值（含 9.99% / 10.00% / 99.99% 边界）、
剩余/超额计算、零目标除零保护、余额公式与删除后重算 —— 共 34 项断言全部通过。

单元测试位于 `app/src/test/java/com/example/buckme/ExampleUnitTest.kt`，
运行方式：`gradlew :app:testDebugUnitTest`。

---

## 素材来源

- Logo：`brand/buckme_logo.png` → `res/drawable-nodpi/buckme_logo.png`
- 角色：`characters/mascot_five_stage_reference.webp` 抠图重制 → 5 张透明 PNG
- 原始素材保留在项目根目录 `assets_extracted/`，未被覆盖
