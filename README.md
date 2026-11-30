# 鲜活小家 · 家庭库存 Android Demo

鲜活小家是一个原生 Android 家庭物品管理演示应用，帮助用户记录食材、药品和杂物，查看库存与参考日期，并管理家庭维护事项。项目仍处于演示及测试阶段，包含示例数据。

![应用首页，数据为演示数据](docs/home-preview.png)

## 功能

- **家庭库存**：按食品、药品、杂物分类；记录数量、日期及存放位置，支持快捷添加、修改和扣减。数量归零后从当前库存隐藏，可通过记录撤销。
- **快捷录入**：常用物品图标、语音转文字及文字输入；识别结果需用户确认。语音依赖设备服务，格式不完整时需手动修改。
- **拍照与扫码**：支持包装文字识别及 DeepSeek 模拟器代理实验；扫码调用兼容 ZXing 协议的外部应用，食品信息查询使用 Open Food Facts。扫描失败或未收录时可手动输入。
- **食材建议**：本地菜谱按库存匹配，也提供通过本机代理调用 DeepSeek 的实验入口。
- **日期与维护提醒**：按设置安排系统通知及重复提醒，维护事项支持完成与记录。通知效果受系统权限和省电设置影响。
- **本地数据与交互**：数据存储在设备上，包含库存备份入口；食材卡片、滑动删除撤销和长按排序等交互。

识别、数量、药品名称及日期都应核对后保存。食品建议日期只用于帮助安排查看，不代表食品安全判断；药品有效期请以实物包装为准。

## 下载安卓测试版

[下载 APK（Android 6.0 及以上）](https://github.com/Camellia0422/Harvey/releases/download/v1.0.0-demo/homekeeper-appui-final.apk) · [查看版本说明](https://github.com/Camellia0422/Harvey/releases/tag/v1.0.0-demo)

这是演示测试包，包含示例数据；在线 DeepSeek、语音、扫码与通知的使用条件见版本说明和下方限制。
## 运行与构建

- Android Studio；JDK 17；Android SDK Platform 35、Build Tools 35。
- Android Gradle Plugin 8.13.0 与 Gradle 8.13；首次构建需要下载 Gradle、Android SDK 和依赖。
- 最低 Android 6.0（API 23）。中文包装 OCR 使用 Google ML Kit，部分能力和模型下载取决于设备及网络。

用 Android Studio 打开项目根目录，完成 Gradle 同步，选择 `app` 运行；也可在已安装 Gradle 8.13 的环境运行：

```powershell
gradle :app:assembleDebug
```

调试包输出在 `app/build/outputs/apk/debug/`。本仓库不包含 Gradle Wrapper，调试包仅用于测试；正式分发需要自行配置签名。卸载应用会删除本地数据，请先使用备份功能。

## AI 测试与限制

[本机代理说明](ai_proxy/README.md) 包含 DeepSeek 模拟器测试方法。代理只监听本机地址，仅供开发调试：它不包含公开部署所需的身份认证、限流等保护。实体手机或多人使用需要另外部署受保护的 HTTPS 后端，并配置应用访问地址。请勿将 API 密钥写入源码、APK 或仓库；发送照片及食材名称前需了解相关隐私和服务费用。

应用里的语音识别依赖设备提供的语音服务；扫码依赖外部兼容应用及在线商品数据；这些能力及在线 AI 均不能保证在所有设备、网络条件下可用。当前版本尚未完成全部机型和真机验证。

## 项目结构

```text
app/src/main/       原生 Android 界面、库存、提醒及资源
ai_proxy/           仅用于本机模拟器测试的 DeepSeek 代理与测试
tests/              语音解析、提醒、菜谱匹配等逻辑测试
docs/               演示截图
DESIGN_SYSTEM.md    界面设计规范
```

## 已验证范围

此前调试构建及 APK 签名验证通过；语音解析、菜谱匹配、提醒时间计算和模拟代理接口有自动化测试。AI 代理测试使用模拟服务，并不等同于真实 API 或实体手机端到端测试。
