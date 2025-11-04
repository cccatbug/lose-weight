# Gradle 下载问题解决方案

## 问题
Gradle 镜像源可能不稳定或不存在，导致下载失败。

## 解决方案

### 方案一：尝试不同的镜像源

当前配置使用的是华为云镜像。如果仍然失败，可以尝试：

1. **腾讯云镜像**（修改 `gradle-wrapper.properties`）：
   ```
   distributionUrl=https\://mirrors.cloud.tencent.com/gradle/gradle-8.2-bin.zip
   ```

2. **官方源**（如果有VPN）：
   ```
   distributionUrl=https\://services.gradle.org/distributions/gradle-8.2-bin.zip
   ```

### 方案二：手动下载 Gradle（推荐）

如果所有镜像都不可用，可以手动下载：

1. **下载 Gradle 8.2**：
   - 访问：https://services.gradle.org/distributions/gradle-8.2-bin.zip
   - 或使用 VPN 下载
   - 或从其他可用的镜像下载

2. **放置到正确位置**：
   ```bash
   # 创建目录
   mkdir -p ~/.gradle/wrapper/dists/gradle-8.2-bin/random-hash/
   
   # 将下载的 gradle-8.2-bin.zip 放到上述目录
   # random-hash 是一个随机字符串，Gradle 会自动生成
   ```

3. **或者直接解压到指定位置**：
   ```bash
   # 解压下载的 zip 文件到某个目录，比如：
   unzip gradle-8.2-bin.zip -d ~/gradle/
   
   # 然后在 Android Studio 中配置：
   # File → Settings → Build, Execution, Deployment → Gradle
   # 选择 "Use local gradle distribution"
   # 指定路径：~/gradle/gradle-8.2
   ```

### 方案三：在 Android Studio 中配置

1. 打开 Android Studio
2. 进入 `Preferences` (macOS) → `Build, Execution, Deployment` → `Gradle`
3. 选择 `Gradle distribution`：
   - 选择 `Local gradle distribution`
   - 如果已下载，指向解压后的目录
   - 或选择 `Gradle Wrapper` 并配置下载源

### 方案四：使用代理/VPN

如果有 VPN 或代理，可以：
1. 配置系统代理
2. 或使用 Android Studio 的代理设置
3. 然后使用官方源下载

## 当前配置

当前 `gradle-wrapper.properties` 使用的是华为云镜像。如果仍然失败，请尝试上述其他方案。

## 快速命令

如果需要手动下载并放置：

```bash
# 创建目录（Gradle 会自动生成 hash，这里先创建基础目录）
mkdir -p ~/.gradle/wrapper/dists/gradle-8.2-bin/

# 下载（如果有VPN或代理）
curl -L https://services.gradle.org/distributions/gradle-8.2-bin.zip -o ~/Downloads/gradle-8.2-bin.zip

# 然后解压到正确位置（需要先让 Android Studio 尝试下载一次，生成 hash 目录）
```

更简单的方法是直接解压到本地目录，然后在 Android Studio 中配置使用本地 Gradle。

