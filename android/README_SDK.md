# Android SDK 加速配置

## 关于 SDK XML 版本警告

显示的警告信息：
```
This version only understands SDK XML versions up to 3 but an SDK XML file of version 4 was encountered.
```

这是正常的警告，通常可以忽略。这是因为 Android Studio 和命令行工具版本略有差异，不影响使用。

## 加速 Android SDK 下载

### 方法一：在 Android Studio 中配置镜像源

1. 打开 Android Studio
2. 进入 `Preferences` (macOS) 或 `Settings` (Windows/Linux)
3. 导航到 `Appearance & Behavior` → `System Settings` → `Android SDK`
4. 点击 `SDK Update Sites` 标签
5. 添加或修改镜像源：

   **阿里云镜像：**
   - 名称：`Aliyun`
   - URL：`https://mirrors.aliyun.com/android/repository/repository-11.xml`

   **腾讯云镜像：**
   - 名称：`Tencent`
   - URL：`https://mirrors.cloud.tencent.com/android/repository/repository-11.xml`

   **华为云镜像：**
   - 名称：`Huawei`
   - URL：`https://mirrors.huaweicloud.com/android/repository/repository-11.xml`

### 方法二：修改全局配置文件（更彻底）

编辑 `~/.android/repositories.cfg` 文件（如果不存在则创建）：

```ini
### Android SDK Repository Configuration
# 阿里云镜像
https://mirrors.aliyun.com/android/repository/addon.xml
https://mirrors.aliyun.com/android/repository/addon-6.xml
https://mirrors.aliyun.com/android/repository/repository-11.xml
https://mirrors.aliyun.com/android/repository/repository-12.xml
```

### 方法三：临时使用镜像（命令行）

如果通过命令行安装，可以设置环境变量：

```bash
export ANDROID_SDK_REPOSITORY_URL=https://mirrors.aliyun.com/android/repository
```

### 当前下载状态

目前正在安装 `Android SDK Build-Tools 34`，这是构建 Android 应用所必需的。

**如果下载很慢，可以：**
1. 使用上述方法配置镜像源后，取消当前下载
2. 重新打开 Android Studio 的 SDK Manager
3. 重新下载 Build-Tools

## 其他优化建议

1. **使用 VPN**：如果镜像源也不够快，可以使用 VPN
2. **手动下载**：从镜像站手动下载 Build-Tools 并放到 SDK 目录
3. **使用代理**：配置系统代理加速下载

## 验证配置

配置完成后，可以在 Android Studio 的 SDK Manager 中看到镜像源，下载速度应该会明显提升。

