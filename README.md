# GregTech Modern

**English** | [简体中文](README.zh-CN.md)

[![GregTech Modern release v26.11.29-lab.1](https://img.shields.io/badge/Release-v26.11.29--lab.1-c34b14?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/tag/v26.11.29-lab.1 "GregTech Modern release v26.11.29-lab.1")
[![Download gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar](https://img.shields.io/badge/Download-GTO_AE2-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.1/gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar "Download gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar")
[![Download gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar](https://img.shields.io/badge/Download-AE2_Lab-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/releases/download/v26.11.29-lab.1/gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar "Download gtceu-1.20.1-26.11.29-lab.1-ae2lab.jar")
[![Minecraft 1.20.1 Forge](https://img.shields.io/badge/Minecraft-1.20.1_Forge-22699a?style=flat-square)](#requirements)
[![Build JDK 17 + 21](https://img.shields.io/badge/Build_JDK-17_%2B_21-6953aa?style=flat-square)](#build-and-verification)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-966300?style=flat-square)](LICENSE)
[![Issues](https://img.shields.io/badge/GitHub-Issues-08785d?style=flat-square)](https://github.com/yxchen-leo/GregTech-Modern/issues)

## Overview

This Forge 1.20.1 fork provides the `gtceu` mod, displayed as **GregTech**. It carries forward [GregTech Odyssey's 26.11.29 code](https://github.com/GregTech-Odyssey/GregTech-Modern/commit/8b8b8acd09d946e8fe4143cbe5b45d99dd451733) and retains its Git history. The upstream project is [GregTechCEu/GregTech-Modern](https://github.com/GregTechCEu/GregTech-Modern). This branch is maintained independently by cyx.

The base owns machines, recipes, material generation, storage and pipes. It can run without a content addon. A pack can supply additional content through the [GT addon API](src/main/java/com/gregtechceu/gtceu/api/addon/IGTAddon.java). The base and its addons share the same `GTRecipe`, `GTRecipeDefinition` and machine registry.

## Requirements

Use Java 21. The runtime checks use Minecraft 1.20.1 and Forge 47.4.20. Read [the Forge metadata](src/main/templates/META-INF/mods.toml) for version ranges.

| Both sides | Tested version |
| --- | --- |
| DataSyncLib | 26.11.4 |
| GTOUtils | 26.11.7 |
| LDLib | 1.0.52.a |
| Configuration | 3.1.1 |
| Duplicationless | 1.20.1-1.2.1 |

The client also uses GTORenders 26.10.5. Choose **one** of the following AE2 targets. Keep that choice consistent between client and server.

| Target | AE2 and companion mods | Output |
| --- | --- | --- |
| Default, public dependencies | [Odyssey AE2](https://github.com/GregTech-Odyssey/Applied-Energistics-2-gto) 15.2611.16 or 15.2611.17, [ME Requester](https://modrinth.com/mod/merequester/version/69N8Y7WD) 1.2.1 and Odyssey EMI 1.1.1035 on both sides. Use JEI 15.59.0.212 on the client. | `build/libs/gtceu-1.20.1-26.11.29-lab.1-gtoae2.jar` |
| Optional, for pack developers with AE2 Lab | Forge AE2 15.4.12, AE2 Lab and its runtime dependencies. The supported AE2 Lab range is `[0.1.22,0.1.24)`. | `build-ae2lab/libs/gtceu-1.20.1-26.11.29-lab.1.jar` |

Odyssey AE2 names `merequester:requester` in the required pickaxe tag. Omitting that block can prevent survival drops even when loot tables are present. Odyssey EMI loads JEI interfaces during recipe indexing. These requirements apply to the public AE2 target.

## Installation and upgrades

**Choose one file for your AE2 installation.** Use `-gtoae2.jar` with Odyssey AE2. Use `-ae2lab.jar` with AE2 15.4.12 and AE2 Lab 0.1.23. Both files provide `gtceu`. The second download adds `-ae2lab` to the local output name and preserves the file contents.

Install a single runtime JAR providing `gtceu` on each side. Remove any other copy, including bundles that also provide `gtceu`. Source JARs and API signatures belong outside the mods directory. Test upgrades on a backup. A shared mod ID does not guarantee that machines, addons or saved data from another fork are compatible.

## Features and compatibility

* The standalone mod generates loot for material blocks, ores, pipes and machines. It uses the native GT configuration and supports both settings of `highTierContent`.
* Annotate an `IGTAddon` implementation with `@GTAddon`. Additive callbacks run for every addon. Each of `MachineRegistration`, `MachinePolicy`, `MaterialPolicy`, `RecipePolicy` and `ItemDisplay` accepts a single provider. GT detects competing providers at startup.
* The [EMI extension](src/main/java/com/gregtechceu/gtceu/integration/emi/EmiExtension.java) supplies client integration points for structure previews, recipe displays and pattern encoding.
* [The AE2 build script](gradle/scripts/ae2.gradle) selects one API. For AE2 Lab it redirects six import names in generated sources. It never edits the checked-out Java files or bundles AE2. The public target embeds FastCollection. The AE2 Lab target obtains it from AE2 Lab.

## Build and verification

Install JDKs 17 and 21 and run Gradle with JDK 21. The default build resolves the Odyssey API from the public Maven repository. No sibling checkout is required.

```sh
./gradlew clean build exportAddonCompileClasspath
```

On Windows use `.\gradlew.bat`. For the optional AE2 Lab target, supply a local build directory containing its runtime, branch API and key API artifacts. The default compile version is `0.1.23`.

```powershell
.\gradlew.bat clean build exportAddonCompileClasspath "-Pae2LabBuildDir=../AE2-Lab-1.20.1-Forge/build"
```

`check` runs [verifyDistribution](gradle/scripts/verifyDistribution.gradle) against the reobfuscated JAR to check mod identity, class ownership, mixin entries, the refmap and embedded dependencies. `exportAddonCompileClasspath` writes an absolute-path list for local development. Keep that file out of version control.

## Project layout and documentation

Java sources live in `src/main/java`. Handwritten and generated resources live in `src/main/resources` and `src/generated/resources`. Forge metadata comes from `src/main/templates`. The scripts in `gradle/scripts` select dependencies, prepare sources and verify each distribution. Both build directories contain local output.

## License and credits

[GNU LGPL v3.0](LICENSE) · [Credits and asset provenance](CREDITS.md). Report issues specific to this fork [here](https://github.com/yxchen-leo/GregTech-Modern/issues). Include the exact build, AE2 target, Forge version and a minimal reproduction.
