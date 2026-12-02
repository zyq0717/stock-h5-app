# 股票分析 · 安卓套壳 App

把 `个股分析H5` 那套网页装进一个全屏 WebView，做成手机上点开就能用的 App。
**不需要域名、不需要备案、不需要 HTTPS**，直连现有服务器。

- 应用名：股票分析
- 默认地址：`http://47.96.165.134:8848`
- 界面：全屏 WebView，无地址栏、无工具栏；返回键先走网页历史
- 登录态：存在 CookieManager 里，不用每次重登

---

## 一、三步搞定

### 1. 在 GitHub 建一个空仓库

打开 https://github.com/new ，仓库名随意（例如 `stock-h5-app`），
**不要勾选** "Add a README file"、不要加 .gitignore、不要选 license —— 空仓库即可。
创建后复制页面上的仓库地址。

### 2. 把本项目推上去

```bash
cd "$HOME/Documents/10 个人/01 股票分析/个股分析H5/pack-android"
git remote add origin https://github.com/<你的用户名>/stock-h5-app.git
git push -u origin main
```

（首次 push 会要求登录：GitHub 已不支持密码，用 Personal Access Token 当密码，
或者直接 `gh auth login` 走浏览器授权。）

### 3. 下载 APK

推送完成后，打开仓库页面的 **Actions** 标签：
- 会自动跑一个叫「构建 APK」的任务，约 2–4 分钟
- 跑完后点进那次运行，页面底部 **Artifacts** 里下载 `stockh5-apk.zip`
- 解压得到 `app-debug.apk`

把 APK 传到手机（微信传输助手 / 数据线 / 网盘都行），点开安装。
第一次会提示「禁止安装未知应用」，去设置里允许一次即可。

---

## 二、以后要改的地方

| 想改什么 | 改哪个文件 |
|---|---|
| 服务器地址 | `android/app/src/main/res/values/strings.xml` 里的 `start_url` |
| 允许明文 HTTP 的域名/IP | `android/app/src/main/res/xml/network_security_config.xml`（**两处要一起改**） |
| App 名称 | `strings.xml` 里的 `app_name` |
| 版本号 | `android/app/build.gradle.kts` 的 `versionCode` / `versionName` |
| 图标 | 替换 `android/app/src/main/res/mipmap-*/ic_launcher.png` |

改完 push 一次，Actions 重新构建，下载新的 APK 覆盖安装即可（版本号不变也能覆盖）。

---

## 三、几个已知点

**登录密码是明文传的。** 因为走 HTTP。自用、只在家里 WiFi 下没问题；
在公共 WiFi 或移动网络下登录，密码理论上可被同网络的人截获。
要彻底解决只有上 HTTPS（域名+证书），或者用 Cloudflare Tunnel 套一层。

**只能在安卓上装。** iPhone 需要 Apple 开发者签名，另一套流程。

**页面更新不用重装 App。** 服务器改了前端，手机上重新打开就是新的；
只有改地址、图标、App 名这类"壳"的东西才需要重新构建。

**日志在哪里看。** 手机连着电脑用 `adb logcat | grep chromium` 能看到 WebView 的报错；
更简单的办法是在手机浏览器里先打开同一个地址，确认网页本身是好的。
