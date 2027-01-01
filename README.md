# 三星美化组件

**作者自用。** 为 Samsung Galaxy S24 Ultra 桌面制作的 2×2 三针时钟。个人项目，与三星官方无关。

[下载 Android 安装包](https://github.com/lenghloh/samsung-beauty-widget/releases/latest/download/SamsungBeautyWidget.apk)

![全透明时钟在浅色、彩色和深色背景上的模拟效果](docs/preview.png)

默认背景完全透明，仅显示 1 至 12 的数字和三根指针。暖白数字与时分针配深蓝描边，秒针为琥珀色。上图为静态效果预览。

## 添加到桌面

1. 在手机上安装 APK。应用没有独立启动图标。
2. 长按主屏幕空白处，选择「小组件」，搜索「三星美化组件」。
3. 将 2×2 时钟添加到桌面。点一下表盘，拖动背景透明度滑块，再点「应用」。100% 完全透明，0% 显示深蓝圆形底色。每个时钟单独保存设置。

## 兼容性和隐私

面向 Android 12 及以上，使用系统 [AnalogClock](https://developer.android.com/reference/android/widget/AnalogClock) 绘制和走时。秒针刷新由系统控制。尚未在 Galaxy S24 Ultra 真机验证 One UI 显示效果。

不申请权限，不联网，没有广告、统计或后台常驻服务。仅在本地保存背景透明度。

## 本地构建

Windows 上使用 PowerShell 7.2+、JDK 17 或 21、Android SDK Platform 35 和 Build Tools 35.0.0。设置好 JAVA_HOME 和 ANDROID_HOME 后，在仓库根目录运行 `./build.ps1`。生成的 `SamsungBeautyWidget.apk` 使用本地签名，首次构建会在 `.private` 下创建密钥与密码文件，请私下备份并避免提交。

表盘资源已包含在仓库中。若要重新生成，可在装有 Segoe UI Bold 和 Pillow 的 Windows 环境运行 `py art.py`。

