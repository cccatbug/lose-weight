#!/bin/bash
# Gradle 手动下载脚本

echo "📥 Gradle 8.2 手动下载脚本"
echo ""

# 检查是否已下载
if [ -f ~/Downloads/gradle-8.2-bin.zip ]; then
    echo "✅ 发现已下载的文件：~/Downloads/gradle-8.2-bin.zip"
    read -p "是否使用已下载的文件？(y/n): " use_existing
    if [ "$use_existing" = "y" ] || [ "$use_existing" = "Y" ]; then
        GRADLE_FILE=~/Downloads/gradle-8.2-bin.zip
    else
        echo "开始下载..."
        GRADLE_FILE=~/Downloads/gradle-8.2-bin.zip
        curl -L https://services.gradle.org/distributions/gradle-8.2-bin.zip -o "$GRADLE_FILE" --progress-bar
    fi
else
    echo "开始下载 Gradle 8.2..."
    echo "如果下载很慢，建议："
    echo "  1. 使用 VPN 或代理"
    echo "  2. 或从浏览器手动下载：https://services.gradle.org/distributions/gradle-8.2-bin.zip"
    echo ""
    GRADLE_FILE=~/Downloads/gradle-8.2-bin.zip
    curl -L https://services.gradle.org/distributions/gradle-8.2-bin.zip -o "$GRADLE_FILE" --progress-bar
fi

if [ -f "$GRADLE_FILE" ]; then
    echo ""
    echo "✅ 下载完成：$GRADLE_FILE"
    echo ""
    echo "📝 下一步操作："
    echo ""
    echo "方法一：让 Android Studio 自动使用（推荐）"
    echo "  1. Android Studio 会尝试下载 Gradle"
    echo "  2. 下载会在 ~/.gradle/wrapper/dists/gradle-8.2-bin/ 目录创建子目录"
    echo "  3. 将下载的文件复制到该子目录："
    echo "     cp ~/Downloads/gradle-8.2-bin.zip ~/.gradle/wrapper/dists/gradle-8.2-bin/[hash]/gradle-8.2-bin.zip"
    echo ""
    echo "方法二：解压并配置为本地 Gradle"
    echo "  1. 解压下载的文件："
    echo "     unzip ~/Downloads/gradle-8.2-bin.zip -d ~/gradle/"
    echo "  2. 在 Android Studio 中："
    echo "     Preferences → Build, Execution, Deployment → Gradle"
    echo "     选择 'Use local gradle distribution'"
    echo "     指定路径：~/gradle/gradle-8.2"
    echo ""
    echo "文件已准备好：$GRADLE_FILE"
else
    echo "❌ 下载失败，请手动下载或使用 VPN"
    echo "下载地址：https://services.gradle.org/distributions/gradle-8.2-bin.zip"
fi

