#!/bin/bash
# Android SDK 镜像源配置脚本

# 创建配置目录（如果不存在）
mkdir -p ~/.android

# 配置 repositories.cfg 文件
cat > ~/.android/repositories.cfg << 'EOF'
### Android SDK Repository Configuration
# 阿里云镜像（推荐，速度快）
https://mirrors.aliyun.com/android/repository/repository-11.xml
https://mirrors.aliyun.com/android/repository/addon.xml
https://mirrors.aliyun.com/android/repository/addon-6.xml

# 腾讯云镜像（备用）
# https://mirrors.cloud.tencent.com/android/repository/repository-11.xml

# 华为云镜像（备用）
# https://mirrors.huaweicloud.com/android/repository/repository-11.xml
EOF

echo "✅ Android SDK 镜像源配置完成！"
echo ""
echo "配置的镜像源："
echo "  - 阿里云镜像（主要）"
echo "  - 腾讯云镜像（备用，已注释）"
echo "  - 华为云镜像（备用，已注释）"
echo ""
echo "📝 下一步操作："
echo "  1. 如果当前正在下载，可以取消下载"
echo "  2. 重新打开 Android Studio 的 SDK Manager"
echo "  3. 重新下载 Build-Tools，速度会快很多"
echo ""
echo "或者在 Android Studio 中手动配置："
echo "  Preferences → Appearance & Behavior → System Settings → Android SDK"
echo "  → SDK Update Sites → 添加镜像源"

