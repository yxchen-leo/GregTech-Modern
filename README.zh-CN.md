# GregTech Modern

[English](README.md) | **简体中文**

[![Forge CI 构建状态](https://github.com/yxchen-leo/GregTech-Modern/actions/workflows/forge.yml/badge.svg?branch=codex%2Fgtceu-lab&event=push)](https://github.com/yxchen-leo/GregTech-Modern/actions/workflows/forge.yml?query=branch%3Acodex%2Fgtceu-lab+event%3Apush "codex/gtceu-lab 分支推送构建")
[![GregTech Modern 发布说明 v26.11.29-lab.2](https://img.shields.io/badge/Release-v26.11.29--lab.2-c34b14?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2 "GregTech Modern 发布说明 v26.11.29-lab.2")

[版本 26.11.29-lab.2](docs/releases/26.11.29-lab.2.md) · AE2 Lab 支持范围扩展到 `[0.1.22,0.1.26)`。此版本使用 `0.1.25` 构建。

## 项目概述

本仓库是 [GregTechCEu/GregTech-Modern](https://github.com/GregTechCEu/GregTech-Modern) 的 Forge 1.20.1 分支，由 cyx 独立维护。代码基于 [GregTech Odyssey 的 26.11.29 版本](https://github.com/GregTech-Odyssey/GregTech-Modern/commit/8b8b8acd09d946e8fe4143cbe5b45d99dd451733)，保留原有 Git 历史。模组 ID 为 `gtceu`，游戏内名称为 **GregTech**。

基础模组提供机器、配方、材料生成、库存与管道，可以单独运行。整合包可通过 [GT 附属接口](src/main/java/com/gregtechceu/gtceu/api/addon/IGTAddon.java) 添加内容。基础模组和附属共用同一套 `GTRecipe`、`GTRecipeDefinition` 和机器注册表。

## 运行环境

[![Minecraft 1.20.1 Forge](https://img.shields.io/badge/Minecraft-1.20.1_Forge-22699a?style=flat-square)](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html "下载适用于 Minecraft 1.20.1 的 Forge")

使用 Java 21。实机测试采用 Minecraft 1.20.1 和 Forge 47.4.20。具体版本范围见 [Forge 模组声明](src/main/templates/META-INF/mods.toml)。

| 客户端与服务端共同依赖 | 测试版本 |
| --- | --- |
| DataSyncLib | 26.11.4 |
| GTOUtils | 26.11.7 |
| LDLib | 1.0.52.a |
| Configuration | 3.1.1 |
| Duplicationless | 1.20.1-1.2.1 |
| Applied Energistics 2 (Forge) | 15.4.12 |
| AE2 Lab | 0.1.25 |
| [FastCollection](https://gtodyssey.com/maven/releases/com/gto/fastcollection/FastCollection/26.11.1/FastCollection-26.11.1.jar) | 26.11.1 |
| GuideME | 20.1.15 |
| Glodium | 1.20-1.5-forge |
| ExtendedAE | 1.20-1.4.22-forge |

客户端和专服都需**同时安装原版 Forge AE2 与 AE2 Lab**。客户端另需 GTORenders 26.10.5。整包使用 EMI 1.1.24 显示配方。底层独立运行时支持 AE2 Lab `[0.1.22,0.1.26)`，搭配内容附属时使用 0.1.25。AE2 Lab 独立提供，需能取得其工程或构建文件。

将 [FastCollection-26.11.1.jar](https://gtodyssey.com/maven/releases/com/gto/fastcollection/FastCollection/26.11.1/FastCollection-26.11.1.jar) 单独放入客户端和服务端的 `mods/`。同一实例只保留一份。 单独使用底层并保留 AE2 Lab 0.1.22 或 0.1.23 时，沿用其内嵌库，无需另装。

SHA-256 `5e834d0742fb1e76a364c925e059c770342a08b05b8613e58bd0a6a8820a16f8`

## 安装与升级

> 请从 [GregTech Modern 26.11.29-lab.2](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2) 下载 `gtceu-1.20.1-26.11.29-lab.2.jar`。旧版 GregTech Lab 合并包曾使用同一文件名，安装前请核对 Modern 发布页列出的 SHA-256。

[![下载 gtceu-1.20.1-26.11.29-lab.2.jar](https://img.shields.io/badge/Download-JAR-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.2/gtceu-1.20.1-26.11.29-lab.2.jar "下载 gtceu-1.20.1-26.11.29-lab.2.jar")

先备份世界，移除之前提供 `gtceu` 的旧包和合并包。将 `gtceu-1.20.1-26.11.29-lab.2.jar` 放入两端的 `mods/`。部分旧包文件名相近，首次启动前请核对[发行页的 SHA-256](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2)。

源码包和编译期签名包请放在 `mods/` 之外。不同分支的机器、附属接口和存档数据可能有差异，建议先用存档副本验证升级。

## 功能与兼容

* 基础模组为材料块、矿石、管道和机器生成掉落，读取 GT 原生配置，支持开启或关闭 `highTierContent`。
* 使用 `@GTAddon` 标记实现 `IGTAddon` 的类。每个附属均可添加回调。`MachineRegistration`、`MachinePolicy`、`MaterialPolicy`、`RecipePolicy` 和 `ItemDisplay` 各自只接受一个提供方。GT 会在启动时检查冲突。
* [EMI 扩展接口](src/main/java/com/gregtechceu/gtceu/integration/emi/EmiExtension.java) 供客户端接入结构预览、配方展示和样板编码。
* [AE2 接入](gradle/scripts/ae2.gradle)固定使用原版 Forge AE2 与 AE2 Lab。源码从 `cyx.ae2lab` 直接导入库存接口、资源键集合和能力钩子。原版 AE2 类型沿用 `appeng` 包。开发环境由 Gradle 单独加载 FastCollection。

## 构建与验证

[![构建 JDK 17 + 21](https://img.shields.io/badge/Build_JDK-17_%2B_21-6953aa?style=flat-square)](.github/workflows/forge.yml "GitHub Actions 中的双 JDK 配置")
[![Maven 版本 26.11.29-lab.2](https://img.shields.io/badge/Maven-26.11.29--lab.2-0969da?style=flat-square)](docs/maven.md#简体中文 "GitHub Packages · cyx:gregtech-modern:26.11.29-lab.2")

Maven 坐标为 `cyx:gregtech-modern:26.11.29-lab.2`。

安装 JDK 17 和 21，使用 JDK 21 运行 Gradle。导入项目前请配置 [Maven 访问权限](docs/maven.md#简体中文)。
在 Linux 或 macOS 运行 `bash ./gradlew build`，在 Windows 运行 `.\gradlew.bat build`。
运行 `stageLabPublication` 可同时生成 Maven 文件。

Gradle 按[依赖清单](gradle/lab-dependencies.properties)从 Maven 获取 AE2 Lab 0.1.25。
`key-api` 和 `branch-api` 只描述启动时扩展的 AE2 类型，请勿将其放入 `mods/`。
开发环境通过 Maven 解析 GuideME、Glodium 和 ExtendedAE 1.20-1.4.21-forge。整合包使用 ExtendedAE 1.20-1.4.22-forge，两个环境均使用 Forge 版 EMI 1.1.24。

`verifyAe2Lab` 检查运行包与签名包。`check` 对重混淆后的运行包执行 [verifyDistribution](gradle/scripts/verifyDistribution.gradle)，核对两项必需的 AE2 依赖、类归属、Mixin、引用映射及内置库。下游项目编译时使用 `dev` 分类包，游戏中只安装 Forge 运行包。

## 项目结构与文档

[![Issues](https://img.shields.io/badge/GitHub-Issues-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/issues)

主代码位于 `src/main/java`。手写资源与生成资源分别在 `src/main/resources` 与 `src/generated/resources`。`src/main/templates` 提供 Forge 模组声明。`gradle/scripts` 管理依赖、本地运行与发行检查。

## 许可证与致谢

[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-966300?style=flat-square)](LICENSE)

[GNU LGPL v3.0](LICENSE) · [贡献者与资源来源](CREDITS.md)。如需[反馈本分支的问题](https://github.com/yxchen-leo/GregTech-Modern/issues)，请附上构建版本、AE2 与 AE2 Lab 版本、Forge 版本及最简复现步骤。
