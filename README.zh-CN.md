# GregTech Modern

[English](README.md) | **简体中文**

[![GregTech Modern 发布说明 v26.11.29-lab.1](https://img.shields.io/badge/Release-v26.11.29--lab.1-c34b14?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.1 "GregTech Modern 发布说明 v26.11.29-lab.1")
[![下载 gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar](https://img.shields.io/badge/Download-GTO_AE2-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.1/gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar "下载 gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar")
[![下载 gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar](https://img.shields.io/badge/Download-AE2_Lab-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.1/gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar "下载 gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar")
[![Minecraft 1.20.1 Forge](https://img.shields.io/badge/Minecraft-1.20.1_Forge-22699a?style=flat-square)](#运行环境)
[![构建 JDK 17 + 21](https://img.shields.io/badge/Build_JDK-17_%2B_21-6953aa?style=flat-square)](#构建与验证)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-966300?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/badge/GitHub-Issues-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/issues)

## 项目概述

本仓库是 [GregTechCEu/GregTech-Modern](https://github.com/GregTechCEu/GregTech-Modern) 的 Forge 1.20.1 分支，由 cyx 独立维护。代码基于 [GregTech Odyssey 的 26.11.29 版本](https://github.com/GregTech-Odyssey/GregTech-Modern/commit/8b8b8acd09d946e8fe4143cbe5b45d99dd451733)，保留原有 Git 历史。模组 ID 为 `gtceu`，游戏内名称为 **GregTech**。

基础模组提供机器、配方、材料生成、库存与管道，可以单独运行。整合包可通过 [GT 附属接口](src/main/java/com/gregtechceu/gtceu/api/addon/IGTAddon.java) 添加内容。基础模组和附属共用同一套 `GTRecipe`、`GTRecipeDefinition` 和机器注册表。

## 运行环境

使用 Java 21。实机测试采用 Minecraft 1.20.1 和 Forge 47.4.20。具体版本范围见 [Forge 模组声明](src/main/templates/META-INF/mods.toml)。

| 客户端与服务端共同依赖 | 测试版本 |
| --- | --- |
| DataSyncLib | 26.11.4 |
| GTOUtils | 26.11.7 |
| LDLib | 1.0.52.a |
| Configuration | 3.1.1 |
| Duplicationless | 1.20.1-1.2.1 |

客户端另需安装 GTORenders 26.10.5。请在下表中选择**一套** AE2 环境，客户端与服务端保持一致。

| 构建目标 | AE2 及配套模组 | 运行包 |
| --- | --- | --- |
| 默认，使用公开依赖 | 两端安装 [Odyssey AE2](https://github.com/GregTech-Odyssey/Applied-Energistics-2-gto) 15.2611.16 或 15.2611.17、[ME Requester](https://modrinth.com/mod/merequester/version/69N8Y7WD) 1.2.1 和 Odyssey EMI 1.1.1035。客户端另需 JEI 15.59.0.212。 | `build/libs/gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar` |
| 可选，供已有 AE2 Lab 的整合包开发者使用 | Forge AE2 15.4.12、AE2 Lab 及其运行依赖。支持的 AE2 Lab 版本范围为 `[0.1.22,0.1.24)`。 | `build-ae2lab/libs/gtceu-1.20.1-26.11.29-lab.1.jar` |

默认组合中，Odyssey AE2 的镐采掘标签要求存在 `merequester:requester`。缺少该方块时，即使掉落表正确，生存采掘也可能没有掉落。Odyssey EMI 在构建配方索引时还会加载 JEI 接口。

## 安装与升级

**先按 AE2 版本选文件。** Odyssey AE2 使用 `-gtoae2.jar`。使用 AE2 15.4.12 和 AE2 Lab 0.1.23 的整合包选择 `-ae2lab.jar`。两个文件都提供 `gtceu`，只安装一个。后者发布时在原始构建名上增加 `-ae2lab` 后缀，文件内容不变。

两端各安装一个提供 `gtceu` 的运行包。请先移出其他提供 `gtceu` 的模组，包括曾经内置该模组的合并包。源码包和 API 签名包无需放进模组目录。建议用备份测试升级。同一模组 ID 下，不同分支的机器、附属和存档数据仍可能存在差异。

## 功能与兼容

* 基础模组为材料块、矿石、管道和机器生成掉落，读取 GT 原生配置，支持开启或关闭 `highTierContent`。
* 使用 `@GTAddon` 标记实现 `IGTAddon` 的类。每个附属均可添加回调。`MachineRegistration`、`MachinePolicy`、`MaterialPolicy`、`RecipePolicy` 和 `ItemDisplay` 各自只接受一个提供方。GT 会在启动时检查冲突。
* [EMI 扩展接口](src/main/java/com/gregtechceu/gtceu/integration/emi/EmiExtension.java) 供客户端接入结构预览、配方展示和样板编码。
* [AE2 构建脚本](gradle/scripts/ae2.gradle) 按目标选择一套 API。默认构建内置 FastCollection，另一个构建使用 AE2 Lab 提供的版本。

## 构建与验证

安装 JDK 17 和 21，用 JDK 21 运行 Gradle。默认构建从公开 Maven 仓库解析 Odyssey API，无需配套的本地项目。

```sh
./gradlew clean build exportAddonCompileClasspath
```

Windows 下使用 `.\gradlew.bat`。构建 AE2 Lab 目标时，请指定包含运行包、分支 API 和键 API 签名包的本地目录。默认编译依赖版本为 `0.1.23`。

```powershell
.\gradlew.bat clean build exportAddonCompileClasspath "-Pae2LabBuildDir=../AE2-Lab-1.20.1-Forge/build"
```

`check` 会对重混淆后的运行包执行 [verifyDistribution](gradle/scripts/verifyDistribution.gradle)，核对模组身份、类归属、Mixin 条目、引用映射和内嵌依赖。`exportAddonCompileClasspath` 为本地开发生成绝对路径列表，请勿提交该列表。

## 项目结构与文档

主代码位于 `src/main/java`。手写资源与生成资源分别在 `src/main/resources` 与 `src/generated/resources`。`src/main/templates` 提供 Forge 元数据。`gradle/scripts` 定义依赖、代码转换和构建校验。两个构建目录均为本地输出。

## 许可证与致谢

[GNU LGPL v3.0](LICENSE) · [贡献者与资源来源](CREDITS.md)。如需[反馈本分支的问题](https://github.com/yxchen-leo/GregTech-Modern/issues)，请附上构建版本、选用的 AE2 环境、Forge 版本及最简复现步骤。
