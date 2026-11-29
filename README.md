# 阿瓦隆

实现身份分配、组队提案、投票与任务结算的阿瓦隆桌游。

## 功能

- 秘密身份与阵营信息
- 队长提案、队伍投票和任务投票
- 座位与坏人互认点配置

## 运行环境

- 模组 ID `avalon`
- Minecraft `1.21`，Fabric，具体依赖见 `fabric.mod.json` 和构建文件。
- 使用 JDK 21 或构建配置指定的 Java 版本。

## 使用方法

源码注册的指令节点包括 `avalon`、`create`、`join`、`start`、`ready`、`gui`、`vote`、`next`、`propose`、`status`、`abort`、`forceend`、`room`、`reload`、`seat`、`set`、`meet`、`evil`。在聊天栏输入根指令后按 Tab 查看参数补全，权限限制由服务端检查。

## 构建

在 `.` 目录执行。

```powershell
.\gradlew.bat build
```

构建产物位于该目录的 `build/libs`。选择普通模组 JAR 安装，源码 JAR 用于阅读。需要对应版本的 Fabric Loader、Fabric API 及声明的其他前置。

## 代码阅读

- `src/main/java` 存放实现，客户端、命令、网络和玩法逻辑按包组织。
- `src/main/resources` 存放模组元数据、Mixin、语言与素材。
- `gradle.properties` 和 `build.gradle` 声明版本与依赖。

## 发布快照与许可

本仓库整理自地图开发工作区，记录于 2026-11-29。源码快照可能与造图端当前安装版本存在差异，未在此次归档中重新构建或逐项验收。

现有 LICENSE、素材署名与第三方许可文件均沿用。未单独声明授权的代码或素材，使用前需联系对应权利人。

## 配套数据包

`companion-datapacks` 保存地图实际使用的配套流程。把其中每个数据包文件夹放进目标存档的 `datapacks` 目录后重载。坐标、建筑和玩法区域需与目标地图匹配。共享大厅或回调可能引用其他模组，移植时按实际安装情况调整。
