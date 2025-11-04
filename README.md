# 情侣体重记录APP

一个用于情侣之间记录和查看体重变化的应用，包含服务端（Rust）和安卓客户端。

## 项目结构

```
lose-weight/
├── server/          # Rust服务端
│   ├── Cargo.toml
│   └── src/
│       └── main.rs
└── android/         # Android客户端
    └── app/
        └── src/main/
```

## 功能特性

### 服务端
- 使用Rust + Axum实现RESTful API
- SQLite数据库存储
- 口令码认证系统（类似微信面对面建群）
- 用户管理和体重记录管理
- 情侣关系管理

### 安卓端
- Material Design UI设计
- 用户信息录入（用户名、身高）
- 体重记录添加
- 口令码认证（创建/加入）
- Tab切换查看自己和情侣的体重记录

## 快速开始

### 服务端

1. 安装Rust（如果还没有安装）:
```bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
```

2. 进入服务端目录:
```bash
cd server
```

3. 运行服务端:
```bash
cargo run
```

服务端将在 `http://0.0.0.0:3000` 启动。

### 安卓端

1. 使用Android Studio打开 `android` 目录

2. 修改API地址（如果需要）:
   在 `android/app/src/main/java/com/loseweight/api/ApiClient.kt` 中修改 `BASE_URL`：
   - 模拟器使用: `http://10.0.2.2:3000/`
   - 真机使用: `http://你的电脑IP:3000/`

3. 构建并运行:
   - 在Android Studio中点击"Run"按钮
   - 或使用命令行: `./gradlew installDebug`

## API接口

### 用户相关
- `POST /api/users` - 创建用户
- `GET /api/users/:user_id` - 获取用户信息

### 情侣关系
- `POST /api/couples/code` - 创建口令码
- `POST /api/couples/join` - 加入情侣关系（输入口令码）
- `GET /api/couples/:user_id` - 获取情侣关系
- `GET /api/couples/:user_id/partner` - 获取情侣ID

### 体重记录
- `POST /api/weights` - 添加体重记录
- `GET /api/weights/:user_id` - 获取体重记录列表

## 使用说明

1. **首次使用**:
   - 打开APP后，会提示输入用户名和身高
   - 创建用户后进入主界面

2. **认证情侣关系**:
   - 点击右下角FAB按钮，选择"认证"
   - 选择"创建口令码"，获得6位数字口令码
   - 另一半选择"输入口令码"，输入相同的口令码完成认证

3. **记录体重**:
   - 点击右下角FAB按钮，选择"添加体重"
   - 输入体重值并提交

4. **查看记录**:
   - 顶部Tab切换查看"我的体重"和"TA的体重"
   - 记录按时间倒序显示

## 技术栈

### 服务端
- Rust 2021
- Axum (Web框架)
- SQLite (数据库)
- Tokio (异步运行时)

### 安卓端
- Kotlin
- Material Design Components
- Retrofit (网络请求)
- ViewPager2 + TabLayout
- RecyclerView
- SharedPreferences (本地存储)

## 注意事项

1. 服务端默认使用SQLite数据库，数据库文件 `lose_weight.db` 会在首次运行时自动创建
2. 安卓端需要网络权限访问服务器
3. 真机调试时，确保手机和电脑在同一网络下，并修改API地址为电脑的IP地址

