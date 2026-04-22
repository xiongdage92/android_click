# android_click (AutoClicker)

## 📌 Project Purpose / 项目目的
An Android auto-clicker application that utilizes AccessibilityService and WindowManager to provide automated clicking functionality with a floating control panel.
一个利用无障碍服务 (AccessibilityService) 和悬浮窗 (WindowManager) 提供自动连点功能的 Android 应用。

---

## 🧱 Project Structure / 项目结构
- `app/src/main/java/com/example/autoclicker/`: Contains the core Kotlin source files. (包含核心 Kotlin 源码文件)
  - `AutoClickAccessibilityService.kt`: Handles the accessibility gesture dispatching. (处理无障碍手势分发)
  - `FloatingWindowManager.kt`: Manages the floating reticle and control panel. (管理悬浮靶心和控制面板)
  - `MainActivity.kt`: Main entry point for the application. (应用主入口)
  - `PermissionManager.kt`: Handles necessary permissions like Overlay and Accessibility. (处理悬浮窗和无障碍等必要权限)

---

## ⚙️ Core Logic / 核心逻辑
The app uses an `AccessibilityService` to dispatch touch gestures (`GestureDescription`) to simulate human taps. It uses a `WindowManager` to draw a floating target reticle and a control panel over other apps. The clicking mechanism includes random coordinate and interval offsets to emulate natural behavior.
该应用使用 `AccessibilityService` 分发触摸手势（`GestureDescription`）以模拟人类点击。它使用 `WindowManager` 在其他应用上层绘制悬浮靶心和控制面板。点击机制包含随机坐标和时间间隔偏移，以模拟自然的行为。

---

## 🚀 Usage / 使用方式
1. Grant the required "Display over other apps" and "Accessibility" permissions. (授予必要的“悬浮窗”和“无障碍”权限。)
2. Open the app to launch the floating control panel and reticle. (打开应用以启动悬浮控制面板和靶心。)
3. Drag the reticle to the target location on the screen. (将靶心拖动到屏幕上的目标位置。)
4. Use the control panel to set the click speed and press "Start" to begin auto-clicking. (使用控制面板设置点击速度，然后点击“开始”进行自动连点。)

---

## 📦 Build APK / 打包 APK
To build an installable APK file for Android devices, you can use Gradle:
要构建适用于 Android 设备的可安装 APK 文件，你可以使用 Gradle：

1. Open a terminal in the project root directory. (在项目根目录打开终端。)
2. Run the following command to build a debug APK: (运行以下命令构建测试版 APK：)
   ```bash
   ./gradlew assembleDebug
   ```
3. The generated APK will be located at: (生成的 APK 将位于以下路径：)
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 📄 License / 许可证
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
本项目基于 MIT 许可证开源。详情请参阅 [LICENSE](LICENSE) 文件。