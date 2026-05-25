# game-asset-generator

视频演示链接：
1. Bilibili:https://www.bilibili.com/video/BV1ugGR6MEdV/
2. Douyin:https://v.douyin.com/0RqkUEp04Es/ Z@z.Ty WMw:/ 10/08 :8pm

---

## 介绍
2D 游戏素材生成器 是一款专为游戏开发者打造的 AI 素材生成工具，支持多种艺术风格、自定义等级、素材类型，一键生成像素风、卡通、写实等风格的游戏角色、UI、道具素材，自动管理生成历史，支持一键下载、预览，开箱即用。

---

## ✨ 核心功能
- 🎨 多风格支持：像素风、卡通风格、写实风格、手绘风格、扁平风格、赛博朋克等
- 🎮 多类型素材：角色、UI、道具等游戏常用素材一键生成
- ⭐ 自定义等级：1-5 级素材精细度自由选择
- 📜 历史记录管理：自动保存所有生成记录，支持历史素材预览、详情查看、一键下载
- 💾 一键导出：支持 PNG 格式素材下载、剪贴板复制
- 🔍 详情预览：素材详情页展示完整信息，支持高清预览

---

## 软件架构
| 分类 | 技术选型 |
| ---- | -------- |
| 后端 | Spring Boot 3.x + MyBatis-Plus + MySQL |
| 前端 | 原生 HTML/CSS/JavaScript |
| AI 能力 | 集成万相 AI 2.1 文生图模型 |
| 部署 | 本地部署 / 服务器部署 |

---

## 安装教程

### 📦 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.6+
- 浏览器（Chrome/Edge 推荐）

---

### 🚀 快速开始

#### 1. 数据库初始化
- 创建 MySQL 数据库：`game_asset_generator`
- 执行项目 sql 目录下的初始化脚本，创建表结构
- 配置数据库连接：修改 `application.yml` 中的数据库账号密码

#### 2. 后端启动
- 项目根目录执行：`mvn clean install`
- 启动主类：`GameAssetGeneratorApplication`
- 后端启动成功，默认端口：8080

#### 3. 前端启动
- 打开 `index.html` 文件
- 直接在浏览器中打开即可使用
- 访问地址：http://localhost:8080

---

## 📝 使用说明
- 选择风格：在风格网格中选择想要的素材风格
- 选择类型：选择素材类型（角色 / UI / 道具）
- 选择等级：选择素材精细度等级（1-5 级）
- 输入描述：在输入框中输入素材描述，如「史诗属性的铠甲」
- 一键生成：点击「生成素材」按钮，等待 AI 生成
- 导出使用：生成完成后，支持预览、下载 PNG、复制到剪贴板
- 历史管理：在历史记录中查看所有生成过的素材，支持详情查看

---

## 📁 项目结构

* game-asset-generator/
* ├── src/main/java/com/wang/asset/ # 后端 Java 代码
* │ ├── controller/ # 接口层
* │ ├── service/impl/ # 业务逻辑层
* │ ├── mapper/ # 数据访问层
* │ ├── domain/ # 实体类
* │ └── common/ # 通用工具类
* ├── src/main/resources/
* │ ├── static/ # 前端静态文件
* │ ├── application.yml # 配置文件
* │ └── sql/ # 数据库脚本
* └── pom.xml # Maven 依赖配置
## 💡 后续计划
- 支持更多 AI 模型接入
- 支持素材批量生成
- 支持素材编辑、二次修改
- 支持团队协作、素材库共享
- 支持更多导出格式（GIF、Sprite Sheet）

---

## 📞 问题反馈
如有问题，欢迎在 Gitee 提交 Issue，我会及时回复！
