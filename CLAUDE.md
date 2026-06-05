# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 提供在本仓库中工作时的指引。

## 项目概览

MotoKm（电车里程）是一个单模块 Android 应用，使用 Kotlin 编写。它用于记录多台电动车的累计里程，并在每次充满电后按「满电续航」做剩余续航倒计时；剩余里程低于设定阈值时发送系统通知。同时支持通过 ML Kit 对仪表盘照片进行 OCR 识别来自动提取里程。

## 构建与开发命令

项目使用 Gradle Wrapper，所有命令在仓库根目录执行。

```bash
# 构建 Debug APK
./gradlew.bat assembleDebug

# 安装 Debug 包到已连接的设备/模拟器
./gradlew.bat installDebug

# 清理构建产物
./gradlew.bat clean
```

当前未配置 lint 任务，也没有测试套件（不存在 `test/` 或 `androidTest/` 源码目录）。

**环境要求：** JDK 17、Android SDK 35、API 26+ 的真机或模拟器。推荐使用 Android Studio Ladybug (2024.2) 或更高版本。

**Maven 仓库：** `settings.gradle.kts` 使用阿里云镜像（`maven.aliyun.com`）作为主要仓库，`google()` 和 `mavenCentral()` 作为后备。

## 架构

应用采用单模块（`:app`）内的分层架构。

### 各层职责

| 层级 | 包路径 | 职责 |
|---|---|---|
| UI | `ui/screens/`、`ui/components/`、`ui/theme/` | Jetpack Compose 界面、弹窗、主题 |
| 表现层 | `ui/MotoKmViewModel.kt` | `AndroidViewModel`，暴露 `StateFlow`，编排数据与副作用 |
| 领域层 | `domain/VehicleStats.kt` | 纯 Kotlin 逻辑，计算已行驶距离、剩余续航、进度条、是否应提醒 |
| 数据层 | `data/AppDatabase.kt`、`data/VehicleDao.kt`、`data/VehicleEntity.kt`、`data/VehicleRepository.kt` | Room 数据库（支持 Flow）、Repository 模式 |
| 通知 | `notification/ReminderNotifier.kt` | 通知渠道创建与发送 |
| OCR | `ocr/OdometerOcr.kt` | ML Kit 文字识别封装 |

### 核心数据模型（`VehicleEntity`）

存储在 Room 表 `vehicles` 中：
- `totalMileageKm` — 累计总里程
- `lastFullChargeMileageKm` — 上次充满电时的总里程（倒计时的起点）
- `fullChargeRangeKm` — 满电预计续航
- `reminderOffsetKm` — 触发通知的剩余里程阈值
- `hasRemindedThisCycle` — 本充电周期是否已提醒（防止重复通知）
- `isSelected` — 当前在首页展示的车辆

### 数据流

1. `VehicleRepository` 通过 Room DAO 暴露 `Flow<List<VehicleEntity>>` 和 `Flow<VehicleEntity?>`。
2. `MotoKmViewModel` 将上述 Flow 合并为 `HomeUiState`（车辆列表、当前选中车辆、计算后的统计信息）。
3. UI 界面通过 `collectAsStateWithLifecycle()` 消费 `HomeUiState`。
4. 用户操作调用 ViewModel 方法，后者更新 Repository，触发 Flow 重新发射。

### 领域计算（`VehicleStats`）

`VehicleEntity.toStats()` 计算以下值：
- `drivenSinceChargeKm = totalMileageKm - lastFullChargeMileageKm`
- `remainingRangeKm = fullChargeRangeKm - drivenSinceChargeKm`
- `shouldRemind = remainingRangeKm <= reminderOffsetKm && !hasRemindedThisCycle`

通知在 `MotoKmViewModel.checkAndNotify()` 中触发：调用 `ReminderNotifier.maybeNotify()` 后，再调用 `repository.markReminded()` 设置去重标记。新的充电周期（执行「记录本次充满电」）会将 `hasRemindedThisCycle` 重置为 `false`。

### OCR 里程提取

`OdometerOcr` 使用 ML Kit 文字识别，配合正则 `(?i)(\d{1,8}(?:\.\d{1,2})?)\s*(?:km|公里)` 提取候选值。优先规则：整数位数更长（优先总里程表如 `000662` 而非行程小数如 `662.1`）→ 不含小数 → 数值更大。

### 导航

底部三个 Tab（首页、车辆、设置），使用 `androidx.navigation:navigation-compose`。车辆页支持内联添加和编辑车辆，NavHost 中没有独立的编辑页面路由。

## 值得注意的模式与约束

- **Edge-to-edge：** `MainActivity.onCreate()` 中调用了 `enableEdgeToEdge()`。
- **通知权限：** Android 13+ 通过 `ActivityResultContracts.RequestPermission()` 在运行时申请 `POST_NOTIFICATIONS` 权限。
- **ProGuard：** 规则极简，仅保留 `com.motokm.app.data.**` 下的 Room 实体。
- **删除车辆时的自动切换：** `VehicleRepository.deleteVehicle()` 会在删除当前选中车辆后，自动将第一项剩余车辆设为选中。
- **里程约束：** `updateTotalMileage` 会将新值强制不低于 `lastFullChargeMileageKm`（防止本周期已行驶距离为负）。
