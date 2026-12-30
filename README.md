# ProxyStore · 代理软件商店

ProxyStore 是一款 Android 代理软件商店应用，聚合主流与冷门代理客户端（开源与闭源全覆盖）、主流机场分类导航，并提供 GitHub Releases 实时检测、APK 直链下载安装，以及作者作品展示。

- 应用名称：`ProxyStore`（界面副标题：`代理软件商店`）
- 包名：`com.proxystore.app`
- 版本：`versionName = 1.0.0`，`versionCode = 1`
- 最低系统：Android 8.0（API 26）
- 目标系统：Android 15（API 35）
- 界面：Kotlin + Jetpack Compose + Material 3，深色靛蓝底搭配青色 / 琥珀高光

## 功能亮点

### 1. 代理软件商店

收录 28+ 真实客户端，覆盖 **主流 / 冷门** 与 **开源 / 闭源**，并以彩色徽章标注 `开源` / `闭源`、`主流` / `冷门`、`原创`、平台与协议。

支持实时搜索（名称、中文简介、协议、标签）以及筛选：`全部`、`主流`、`冷门`、`开源`、`闭源`、`仅看 Android`、`原创`、`作者专栏`。

对带 GitHub 仓库的开源 Android 客户端，详情页会请求：

```text
https://api.github.com/repos/{owner}/{repo}/releases/latest
```

展示最新版本号与发布日期，并自动挑选最合适的 `arm64-v8a` / `universal` APK 进行应用内下载。若遇到 API 限额或离线，可回退打开 GitHub Releases 页面。

### 2. 作者专栏

独立底部标签 **作者专栏**，并在商店页提供精选入口。专栏分为两个小节：

**作者原创代理与网络工具**

- NiceVPN 2.0（`hajimiha177-boop/NiceVPN-2.0`）
- Future · 连接未来（`hajimiha177-boop/Future`）
- NiceVPN（`hajimiha177-boop/NiceVPN`）
- WangYiCha · 网易查（`hajimiha177-boop/WangYiCha`）
- NetEnvMonitor · 网境通（`hajimiha177-boop/NetEnvMonitor`）

**作者代理工具修改版**

- SFA-Modified · SFA 修改版（`hajimiha177-boop/SFA-Modified`）
- V2-Modified · V2 修改版（`hajimiha177-boop/V2-Modified`）
- clash-modified · Clash 修改版（`hajimiha177-boop/clash-modified`）

专栏顶部卡片可打开作者官方项目主页 [https://hajimiha177-boop.github.io/](https://hajimiha177-boop.github.io/) 与 GitHub 主页 [https://github.com/hajimiha177-boop](https://github.com/hajimiha177-boop)。

### 3. 主流机场目录

提供分类筛选：`全部`、`IEPL/IPLC 专线`、`老牌综合`、`中转性价比`、`按量不限时`、`我的自建`。

内置 Just My Socks、WgetCloud、奶昔、TAG、Dler Cloud、花云、FlyingBird、魔戒、一元机场、GLaDOS、红杏云、星链云等条目，展示线路类型、客户端格式、简介、官网，并支持复制链接、浏览器打开与收藏。页面含域名轮换提示；可通过 **+ 添加机场** 保存自定义名称、分类、网址与订阅备注，数据本地持久化。

### 4. 下载与收藏

- OkHttp 流式下载 APK，显示进度百分比与已下载 / 总大小
- 支持取消、重试
- 文件保存到应用外部 `Download` 目录
- 通过 `FileProvider` 调用系统安装界面（`REQUEST_INSTALL_PACKAGES`）
- 汇总收藏的代理软件与机场

## 目录概览

| 分区 | 代表条目 |
| --- | --- |
| 主流开源 | CMFA、FlClash、v2rayNG、SFA、NekoBox、Hiddify、Karing、Clash Verge Rev、Clash Party |
| 主流闭源 | Surfboard、V2Box、Shadowrocket、Quantumult X、Stash、Loon、Surge、Psiphon |
| 冷门工具 | Exclave、Husi、Clash Mi、ByeDPI、AmneziaVPN、Brook、NaïveProxy、Hysteria 2、dae、AnXray、Kitsunebi |
| 作者专栏 | NiceVPN 2.0、Future、NiceVPN、网易查、网境通、SFA 修改版、V2 修改版、Clash 修改版 |

工程仅使用 Android 兼容依赖，不引入 JVM 版 `org.yaml:snakeyaml`，也不依赖 `java.beans.*`。

## 构建说明

环境要求：

- JDK 17 或更高
- Android SDK 35
- 可访问 Google Maven / Maven Central

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew testDebugUnitTest
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk release/ProxyStore.apk
```

Release 签名使用仓库内 `app/proxystore-release.jks`（仅用于本项目安装包签名）。

## 安装包下载

- 仓库内 APK：[`release/ProxyStore.apk`](release/ProxyStore.apk)
- 直链：https://raw.githubusercontent.com/hajimiha177-boop/ProxyStore/refs/heads/main/release/ProxyStore.apk

## 使用提示

1. 安装并打开 ProxyStore。
2. 在 **代理软件** 中搜索或筛选客户端，进入详情查看徽章、协议与下载入口。
3. 打开 **作者专栏** 浏览作者原创工具与修改版。
4. 在 **主流机场** 查看目录，必要时添加自己的最新入口。
5. 在 **下载收藏** 查看进度、安装 APK，并管理收藏。

## 声明

本应用是客户端与机场信息导航工具，不提供代理节点本身。第三方软件、机场域名与可用性可能随时变化，请遵守所在地法律法规，并自行核实下载来源与服务状态。
