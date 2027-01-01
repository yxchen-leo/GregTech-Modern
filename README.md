# GregTech Modern

**English** | [简体中文](README.zh-CN.md)

[![Forge CI build status](https://github.com/yxchen-leo/GregTech-Modern/actions/workflows/forge.yml/badge.svg?branch=codex%2Fgtceu-lab&event=push)](https://github.com/yxchen-leo/GregTech-Modern/actions/workflows/forge.yml?query=branch%3Acodex%2Fgtceu-lab+event%3Apush "Push builds on codex/gtceu-lab")
[![GregTech Modern release v26.11.29-lab.2](https://img.shields.io/badge/Release-v26.11.29--lab.2-c34b14?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2 "GregTech Modern release v26.11.29-lab.2")

[Release 26.11.29-lab.2](docs/releases/26.11.29-lab.2.md) · The supported AE2 Lab range is now `[0.1.22,0.1.26)`. This build uses `0.1.25`.

## Overview

This Forge 1.20.1 fork provides the `gtceu` mod, displayed as **GregTech**. It carries forward [GregTech Odyssey's 26.11.29 code](https://github.com/GregTech-Odyssey/GregTech-Modern/commit/8b8b8acd09d946e8fe4143cbe5b45d99dd451733) and retains its Git history. The upstream project is [GregTechCEu/GregTech-Modern](https://github.com/GregTechCEu/GregTech-Modern). This branch is maintained independently by cyx.

The base owns machines, recipes, material generation, storage and pipes. It can run without a content addon. A pack can supply additional content through the [GT addon API](src/main/java/com/gregtechceu/gtceu/api/addon/IGTAddon.java). The base and its addons share the same `GTRecipe`, `GTRecipeDefinition` and machine registry.

## Requirements

[![Minecraft 1.20.1 Forge](https://img.shields.io/badge/Minecraft-1.20.1_Forge-22699a?style=flat-square)](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html "Download Forge for Minecraft 1.20.1")

Use Java 21. The runtime checks use Minecraft 1.20.1 and Forge 47.4.20. Read [the Forge metadata](src/main/templates/META-INF/mods.toml) for version ranges.

| Both sides | Tested version |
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

Install **Forge AE2 and AE2 Lab together** on the client and server. The client also needs GTORenders 26.10.5. The pack uses EMI 1.1.24 for recipe display. The standalone base accepts AE2 Lab `[0.1.22,0.1.26)`. Use 0.1.25 with the matching content addon. AE2 Lab is a separate dependency and requires access to its project or build files.

Install [FastCollection-26.11.1.jar](https://gtodyssey.com/maven/releases/com/gto/fastcollection/FastCollection/26.11.1/FastCollection-26.11.1.jar) once in `mods/` on both the client and the server. With the base alone and AE2 Lab 0.1.22 or 0.1.23, use the bundled library and omit the standalone file.

SHA-256 `5e834d0742fb1e76a364c925e059c770342a08b05b8613e58bd0a6a8820a16f8`

## Installation and upgrades

> Download `gtceu-1.20.1-26.11.29-lab.2.jar` from [GregTech Modern 26.11.29-lab.2](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2). An older combined GregTech Lab build used the same filename. Check the SHA-256 on the Modern release page before installing.

[![Download gtceu-1.20.1-26.11.29-lab.2.jar](https://img.shields.io/badge/Download-JAR-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.2/gtceu-1.20.1-26.11.29-lab.2.jar "Download gtceu-1.20.1-26.11.29-lab.2.jar")

Install `gtceu-1.20.1-26.11.29-lab.2.jar` in `mods/` on both sides. Back up worlds and remove any older `gtceu` JAR, including combined builds. Older files can have a similar name. Confirm the [release checksum](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.2) before first launch.

Keep the source archive and compile-time signatures outside `mods/`. Test upgrades on a copy of your world. Addons and saved machine data can differ between forks.

## Features and compatibility

* The standalone mod generates loot for material blocks, ores, pipes and machines. It uses the native GT configuration and supports both settings of `highTierContent`.
* Annotate an `IGTAddon` implementation with `@GTAddon`. Additive callbacks run for every addon. Each of `MachineRegistration`, `MachinePolicy`, `MaterialPolicy`, `RecipePolicy` and `ItemDisplay` accepts a single provider. GT detects competing providers at startup.
* The [EMI extension](src/main/java/com/gregtechceu/gtceu/integration/emi/EmiExtension.java) supplies client integration points for structure previews, recipe displays and pattern encoding.
* [AE2 integration](gradle/scripts/ae2.gradle) uses Forge AE2 with AE2 Lab. Java sources import AE2 Lab storage, key set and capability hooks directly from `cyx.ae2lab`. Stock AE2 types keep their `appeng` packages. The Gradle development runtime resolves FastCollection separately.

## Build and verification

[![Build JDK 17 + 21](https://img.shields.io/badge/Build_JDK-17_%2B_21-6953aa?style=flat-square)](.github/workflows/forge.yml "Both JDKs in the GitHub Actions workflow")
[![Maven version 26.11.29-lab.2](https://img.shields.io/badge/Maven-26.11.29--lab.2-0969da?style=flat-square)](docs/maven.md#english "GitHub Packages · cyx:gregtech-modern:26.11.29-lab.2")

The Maven coordinates are `cyx:gregtech-modern:26.11.29-lab.2`.

Install JDK 17 and JDK 21 and run Gradle on 21. Set up [Maven access](docs/maven.md#english) before importing the project.
Run `bash ./gradlew build` on Linux or macOS, or `.\gradlew.bat build` on Windows. Use `stageLabPublication` to also produce the Maven files.

Gradle reads AE2 Lab 0.1.25 from the repository pinned in [lab-dependencies.properties](gradle/lab-dependencies.properties).
The `key-api` and `branch-api` artifacts describe types added at startup. Keep both out of `mods/`.
Development runs resolve GuideME, Glodium and ExtendedAE 1.20-1.4.21-forge through Maven. The pack uses ExtendedAE 1.20-1.4.22-forge.
Both environments use Forge EMI 1.1.24.

`verifyAe2Lab` checks the runtime and signature artifacts. `check` runs [verifyDistribution](gradle/scripts/verifyDistribution.gradle)
against the reobfuscated JAR to verify AE2 requirements, class ownership, mixins, the refmap and bundled libraries.
Downstream projects compile against the `dev` classifier and install only the Forge runtime.

## Project layout and documentation

[![Issues](https://img.shields.io/badge/GitHub-Issues-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/issues)

Java sources live in `src/main/java`. Handwritten and generated resources live in `src/main/resources` and `src/generated/resources`. Forge metadata comes from `src/main/templates`. The scripts in `gradle/scripts` manage dependencies, local runs and distribution checks.

## License and credits

[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-966300?style=flat-square)](LICENSE)

[GNU LGPL v3.0](LICENSE) · [Credits and asset provenance](CREDITS.md). Report issues specific to this fork [here](https://github.com/yxchen-leo/GregTech-Modern/issues). Include the exact build, AE2 and AE2 Lab versions, Forge version and a minimal reproduction.
