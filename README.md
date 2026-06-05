# 电车里程 (MotoKm)

记录多台电动车累计里程，并在每次充满电后按「满电续航」做剩余续航倒计时；剩余里程低于设定阈值时发送系统通知。

## 功能说明

- **多台车**：命名、增删改查，点击车辆卡片切换首页展示车辆
- **里程**：累计总里程；本周期已行驶 = 当前总里程 − 上次充满电时总里程
- **满电续航**：可设置满电预计公里数；点「记录本次充满电」重置倒计时起点
- **提醒**：设置「剩余 ≤ N 公里」时发送 App 通知（每充电周期仅提醒一次）
- **恢复初始化**：设置页清空全部数据，操作前二次确认

## 环境要求

- Android Studio Ladybug (2024.2) 或更新版本
- 或 IntelliJ IDEA（建议 Ultimate + Android 插件）
- JDK 17
- Android SDK 35（可在 SDK Manager 中安装）
- 真机或模拟器 API 26+

## 如何启动

### 方式一：Android Studio（推荐）

1. 打开 Android Studio → **File → Open**，选择本项目根目录 `motoKm`
2. 等待 Gradle Sync 完成（首次会下载依赖，需联网）
3. 若没有 `local.properties`，Android Studio 会自动生成并写入 `sdk.dir`
4. 连接手机并开启 USB 调试，或创建 AVD 模拟器
5. 顶部选择 **app** 运行配置，点击 **Run ▶**（或 `Shift+F10`）

### 方式二：命令行

```powershell
cd d:\code\ai\motoKm

# 首次若没有 gradlew，在已安装 Gradle 的机器上执行：
# gradle wrapper

.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

安装后，在桌面找到 **电车里程** 图标启动。

## 如何调试

### Logcat

1. Android Studio 底部 **Logcat**
2. 设备选你的手机/模拟器，包名过滤：`com.motokm.app`
3. 常用：更新里程、充满电、触发通知时观察是否有权限或崩溃日志

### 断点调试

1. 在 Kotlin 源码行号左侧单击打断点（例如 `MotoKmViewModel.checkAndNotify`、`ReminderNotifier.maybeNotify`）
2. 点击 **Debug 🐞**（`Shift+F9`）而非 Run
3. 在 App 中操作（改里程、设阈值），程序会在断点处暂停

### 在 IntelliJ IDEA 中调试

1. 打开 IDEA → **File -> Open**，选择项目目录 `motoKm`
2. 首次导入后等待 Gradle Sync，确保右侧 Gradle 面板能看到 `:app`
3. 打开 **Run -> Edit Configurations...**，新增 **Android App** 配置
4. `Module` 选择 `app`，`Deploy` 选择默认 APK
5. 连接真机或启动模拟器后，点击 **Debug**（小甲虫图标）
6. 在这些位置打断点验证核心逻辑：
   - `MotoKmViewModel.checkAndNotify`（通知触发判断）
   - `MotoKmViewModel.recognizeMileageFromImage`（图片识别流程）
   - `OdometerOcr.extractMileageKm`（里程提取规则）
7. 调试面板中常用：
   - **Step Over (F8)**：逐行执行
   - **Step Into (F7)**：进入函数
   - **Resume (F9)**：继续运行到下一个断点
8. 看日志可打开 **Logcat**（Android 视图）或 `adb logcat`，并过滤包名 `com.motokm.app`

### 测试续航提醒

1. **设置** 页点击「申请通知权限」并允许
2. 添加车辆：满电续航 `80`，提前提醒 `10`
3. **首页** →「记录本次充满电」
4. 「增加本次行驶里程」输入 `75`（剩余约 5 km，应触发通知）
5. 若未弹出：下拉通知栏查看；确认未在本周期内已提醒过（再次提醒需先「充满电」重置）

### 数据库（可选）

数据在 Room 数据库 `motokm.db`。可用 Android Studio **App Inspection → Database Inspector** 查看 `vehicles` 表（需 Debug 包且 API 26+）。

## 项目结构

```
app/src/main/java/com/motokm/app/
  data/          Room 实体、DAO、Repository
  domain/        续航统计计算
  notification/  通知渠道与发送
  ui/            Compose 界面与 ViewModel
  MainActivity.kt
```

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- Room + Coroutines + Flow
- Android 13+ 通知运行时权限
