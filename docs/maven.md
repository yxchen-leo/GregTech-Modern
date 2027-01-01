# GregTech Modern · Maven & Actions

[简体中文](#简体中文) · [English](#english) · [Forge CI](https://github.com/yxchen-leo/GregTech-Modern/actions/workflows/forge.yml) · [Releases](https://github.com/yxchen-leo/GregTech-Modern/releases)

## 简体中文

当前 Maven 坐标为 `cyx:gregtech-modern:26.11.29-lab.2`，仓库地址为 `https://maven.pkg.github.com/yxchen-leo/GregTech-Modern`。
默认 JAR 用于 Forge。附加包 `sources`, `dev` 仅供开发。玩家从 Releases 获取运行文件并按 README 安装所需依赖，
无需在游戏端配置 Maven。POM 不传递编译依赖，避免把命名映射、工具和可选模组引入其他项目。

从旧坐标迁移时，将 `groupId` 改为 `cyx`，按上文选择版本，保留构件名和分类器。请移除同一模组的旧坐标，避免 Gradle 同时载入两份 JAR。Java 包名、模组 ID 和资源命名空间保持不变。

### 私有依赖

已配置账号时默认访问 GitHub Packages。未提供令牌时，Gradle 可从标准 Maven 本地仓库 `mavenLocal()` 解析相同的锁定坐标。
指定 `-PlabRepository=<绝对目录>` 时优先使用该 Maven 目录。请只安装已核对的 Maven 文件，保持各个分类包与 POM 来自同一次发布。

`gradle/lab-dependencies.properties` 锁定了上游仓库、构件和版本。更新时请同时核对游戏内版本范围与安装清单。
在用户目录 `~/.gradle/gradle.properties` 设置 `labPackagesUser` 和 `labPackagesToken`，
或使用环境变量 `LAB_PACKAGES_USER` 和 `LAB_PACKAGES_TOKEN`。使用能读取上游仓库的账号以及只有
`read:packages` 权限的经典个人访问令牌。请勿把凭据提交到项目或写进启动器。

Actions 只在下载步骤读取令牌。如果 `GITHUB_TOKEN` 无法读取私有上游，请在本仓库设置
`LAB_PACKAGES_TOKEN` Actions 密钥，必要时设置 `LAB_PACKAGES_USER` 变量。仅默认分支与通过检查的版本标签会使用密钥。
PR 使用权限受限的临时令牌，缺少上游访问权会导致依赖检查失败。

也可依次在上游执行 `stageLabPublication -PlabStagingDir=<同一个绝对路径>`，所有下游命令追加
`-PlabRepository=<同一个绝对路径>`。离线模式还需要缓存第三方依赖。

| 上游 / Upstream | Maven |
| --- | --- |
| [AE2 Lab](https://github.com/yxchen-leo/AE2-Lab) | `cyx:ae2lab:0.1.25` |

### 构建与发布

1. 使用仓库自带的 Gradle Wrapper。在 Windows 运行 `.\gradlew.bat stageLabPublication`，在 Linux 或 macOS 运行 `bash ./gradlew stageLabPublication`。
   该任务运行 `build` 及项目检查，并在 `build/maven/cyx/gregtech-modern/` 下生成 Maven 文件。可用 Python 3.11 或更高版本运行 `python .github/ci.py verify build/maven` 复核。
2. 推送到 `codex/gtceu-lab` 或提交面向该分支的 PR 会触发检查。普通提交不会发布。手动运行 `Forge CI` 默认只验证。
3. 首次补发已有 Release 的 Maven 包时，在默认分支手动选择 `packages`。流程核对已发布 JAR 的 SHA-256、模组版本和类清单，复用该 JAR 并读回远端文件。保留已发布的版本和附件。
4. 在 `gradle.properties` 递增 `mod_version`（`26.11.29-lab.N`）。本版为 `26.11.29-lab.2`。更新依赖时同步检查 Forge 的版本范围和中英文说明。每个新构建都使用更高的版本号。
5. 将变更合入默认分支后推送 `v<mod_version>` 标签，例如 `v26.11.29-lab.2`。CI 校验标签和版本顺序，核对 Maven、运行 JAR 和模组元数据，回读发布文件并检查 SHA-256。
6. 可以在 `docs/releases/<mod_version>.md` 中准备英文与简体中文更新说明。发布时自动附上校验值。请勿覆盖已发布的版本。

## English

The Maven coordinates are `cyx:gregtech-modern:26.11.29-lab.2` at `https://maven.pkg.github.com/yxchen-leo/GregTech-Modern`.
The default JAR is the Forge runtime. Classifiers `sources`, `dev` are for developers only. Players install the
runtime from Releases and follow the README for game dependencies. The launcher needs no Maven credentials.
The POM excludes build-only mappings, tooling and optional mods. Declare your own compile dependencies.

To migrate an existing dependency, use `cyx` as the group, select a version listed above and keep the artifact ID and classifier. Remove the old coordinates to avoid loading both JARs. Java packages, mod IDs and resource namespaces are unchanged.

### Private dependencies

With credentials, Gradle uses GitHub Packages. Without a token it resolves the same pins via `mavenLocal()`.
An explicit `-PlabRepository=<absolute-path>` takes priority. Install only verified Maven artifacts and use
the POM and classifiers from the same publication.

`gradle/lab-dependencies.properties` pins upstream repositories, artifacts and versions.
Check the Forge version range and installed mods when updating the pins. In your user-level
`~/.gradle/gradle.properties` set `labPackagesUser` and `labPackagesToken`, or use the
`LAB_PACKAGES_USER` and `LAB_PACKAGES_TOKEN` environment variables. Use a classic personal access token
with `read:packages` only, issued to an account with upstream read access. Keep credentials out of the
project and launcher.

Actions limits credentials to a dedicated download step. If `GITHUB_TOKEN` cannot read an upstream,
set the `LAB_PACKAGES_TOKEN` Actions secret and optionally the `LAB_PACKAGES_USER` variable.
Only default-branch and verified version-tag runs can use this secret. PRs use a restricted token
and can fail if they lack upstream access.

To use a file-based Maven repository, run `stageLabPublication -PlabStagingDir=<absolute-path>` on each upstream in
dependency order, then pass `-PlabRepository=<absolute-path>` to every consumer. Offline builds still require cached third-party artifacts.

| 上游 / Upstream | Maven |
| --- | --- |
| [AE2 Lab](https://github.com/yxchen-leo/AE2-Lab) | `cyx:ae2lab:0.1.25` |

### Build and release

1. Run `.\gradlew.bat stageLabPublication` on Windows or `bash ./gradlew stageLabPublication` on Linux and macOS.
   This runs `build` and the project checks and stages the files under `build/maven/cyx/gregtech-modern/`.
   Use Python 3.11+ to run `python .github/ci.py verify build/maven` for the additional packaging checks.
2. Pushes and pull requests targeting `codex/gtceu-lab` run verification only. Manual `Forge CI` runs default to verification.
3. To seed Packages for an existing Release, run `packages` manually from the default branch. CI checks
   the shipping JAR's SHA-256, mod version and class list, reuses the exact binary and verifies the uploaded files.
   Existing releases and their assets are preserved.
4. Increase `mod_version` in `gradle.properties` (`26.11.29-lab.N`). This release uses `26.11.29-lab.2`. Keep the Forge dependency ranges and both READMEs in sync. Each new release needs a higher version.
5. After merging to the default branch, push `v<mod_version>`, for example `v26.11.29-lab.2`. CI checks tag order, Maven coordinates, the runtime file and Forge metadata, then verifies the published SHA-256 digests.
6. To include bilingual notes, add `docs/releases/<mod_version>.md` with English and Simplified Chinese sections. CI appends checksums. Never overwrite a published version.

## 首次授权 / Initial access

在默认分支选择 `inspect` 可只读核对现有 Maven 运行包与 Release。发布和核对作业均将已验证的 POM、运行包与开发接口保存为 `maven-inputs`，供获授权的维护者在一天内验证下游构建。文件的读取权限与当前仓库一致。

Run `inspect` on the default branch to compare the existing Maven runtime with the Release without publishing.
Publication and inspection retain `maven-inputs` (POM, runtime and development files) for one day.
Access follows the source repository's artifact permissions.

首次联调时，维护者可以通过临时 Actions 密钥 `LAB_MAVEN_INPUTS` 授权当前默认分支的指定提交使用上游已核验的 Maven 快照。校验器核对目标仓库、提交、压缩包 SHA-256 和各坐标文件清单。链接到期后需重新授权，完成后应删除临时密钥。日常构建请使用只读的 `LAB_PACKAGES_TOKEN`。此交接方式不会把上游私有文件加入本项目的 Git 历史或发布包。

For initial validation, a maintainer can grant a specific default-branch commit temporary access to verified
upstream Maven files via the `LAB_MAVEN_INPUTS` Actions secret. The job verifies the destination repository,
commit, archive SHA-256 and file set per coordinate. Signed links expire. Remove the temporary secret after use.
Use the read-only `LAB_PACKAGES_TOKEN` for routine builds. Private upstream files stay out of this repository's
Git history and release assets.
