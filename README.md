# 三星美化组件

**作者自用**，为 Galaxy S24 Ultra 制作的 2×2 三针桌面时钟。默认完全透明，只显示 12 个数字和时、分、秒针。

[下载最新版 APK](https://github.com/lenghloh/samsung-beauty-widget/releases/latest/download/SamsungBeautyWidget.apk) · [版本记录](https://github.com/lenghloh/samsung-beauty-widget/releases)

![浅粉、彩色、深紫三种模拟壁纸上的透明时钟](docs/preview.png)

## 昔涟配色

时针用樱粉，分针用冰蓝，秒针和轴心用浅金。数字用珠白和深梅紫做反色描边，让它们在粉紫色、浅色和深色壁纸上都能与背景分开。

桌面数字由手机使用 Android 系统默认粗体绘制，实际字形由 One UI 和设备字体设置决定。上图和小组件选择器用的是示意字体，应用没有打包三星字体或角色素材。

## 安装与设置

1. 安装 APK。使用本仓库 v1.0.0 的用户可以直接覆盖安装，保留每个表盘的透明度。
2. 长按主屏幕空白处，选择「小组件」，搜索「三星美化组件」，添加 2×2 时钟。应用没有独立启动图标。
3. 点桌面时钟打开设置。点预览可切换三张示意底图，不会修改手机壁纸。调整数字颜色和背景透明度后点「应用设置」。每个时钟可单独设置。

| 选项 | 效果 |
| --- | --- |
| 自动 | 当系统提示主屏适合深色文字，且背景透明度至少为 65% 时，显示梅紫数字。其他情况显示珠白数字。 |
| 珠白 / 梅紫 | 固定数字颜色。若时钟所在区域与整张壁纸的明暗差异很大，可手动选择。 |
| 背景透明度 | 100% 完全透明。纹理复杂时，可把滑块往左调，逐渐加深圆形底色。 |

自动模式参考[系统提供的壁纸颜色提示](https://developer.android.com/reference/android/app/WallpaperColors#HINT_SUPPORTS_DARK_TEXT)，不读取壁纸原图。应用在添加小组件、应用设置、收到壁纸变更通知和系统定期刷新时重新绘制表盘。定期刷新请求间隔为一小时，实际时间由系统决定。换壁纸或字体后若想立即刷新，可点表盘再点「应用设置」。

## 版本更新与隐私

从 v1.1.0 开始，点时钟 →「检查更新」。有新版时点「下载」，浏览器将打开本仓库对应版本的 APK 下载地址，下载后由你确认安装。检查失败时可选择「查看发布页」。

应用仅声明联网权限，只有手动检查时会请求 [GitHub Releases 公开接口](https://docs.github.com/en/rest/releases/releases#get-the-latest-release)。网络请求会向 GitHub 提供 IP 地址等常规连接信息。版本比较在本地完成，不上传壁纸、颜色提示或设置。没有广告、统计、常驻服务或自动安装。

## 免责声明

这是个人非官方项目，与三星、米哈游及 HoYoverse 无隶属、合作或授权关系。品牌、游戏及角色名称仅用于说明适配目标和配色灵感，相关权利归各自权利人所有。

应用按现状提供，供个人桌面美化使用。支持 Android 12 及以上，走时依赖系统 [AnalogClock](https://developer.android.com/reference/android/widget/AnalogClock)。不同系统、启动器、字体和省电设置可能影响占位、字形与秒针刷新。尚未在 Galaxy S24 Ultra 真机上验证。请从本仓库发布页获取安装包，重要计时请以系统时钟为准。

## 构建与测试

在 Windows 上安装 PowerShell 7.2+、JDK 17 或 21、Android SDK Platform 35 和 Build Tools 35.0.0。设置好 JAVA_HOME 和 ANDROID_HOME，运行 `./build.ps1` 生成 `SamsungBeautyWidget.apk`。首次构建会在 `.private` 下生成本地签名和密码，请妥善备份并避免提交。自行构建的不同签名包无法直接覆盖本仓库发布版。

- 资源已随仓库提供。安装 Pillow 并使用 Windows 自带的 Segoe UI Bold 后，可运行 `py art.py` 重新生成预览和指针。运行 `py tests/art_test.py` 检查静态表盘的指针间距与配色对比度。
- 更新逻辑的桌面测试需要 JDK 17+ 和放在 `.build/json.jar` 的 [org.json 20250517](https://repo.maven.apache.org/maven2/org/json/json/20250517/json-20250517.jar)。APK 使用 Android 自带的 JSON 实现。下列测试默认离线，可在最后加上预期版本标签以检查真实发布接口。

```powershell
javac -cp .build/json.jar -d .build/tests src/Versions.java src/Releases.java tests/ReleaseTest.java
java -cp ".build/json.jar;.build/tests" io.github.lenghloh.beautywidget.ReleaseTest
```
