# 小窗磁贴 · FlyTile 3.0

在魅族 Flyme 的控制中心点一次「小窗」，把当前可见的全屏应用切成小窗。已打开的小窗不会因为刚刚获得焦点就被当作全屏目标。

**[下载 3.0 安装包](https://github.com/lwc666-web/FlyTile/raw/refs/heads/main/FlyTile-3.0.apk)** · [校验值](SHA256SUMS) · [任务选择代码](java/Tasks.java)

| 项目 | 说明 |
| --- | --- |
| 包名 | app.flytile.window |
| 适配基线 | 魅族 21，Flyme 12.6.0.0A，Android 16，主用户，内置屏幕 |
| 版本 | 3.0，versionCode 30。清单最低 API 33，目标 API 35 |
| 兼容边界 | 使用 Flyme 窗口选项。建议 Android 14 及以上。Android 13 缺少当前使用的 PendingIntent 版收起面板接口，可能无法切窗 |

## 安装与授权

1. 下载上面的 APK，按 SHA256SUMS 比对文件。仅向自己核验过的 APK 授予诊断权限。
2. 在手机打开 USB 调试并连接电脑，确认授权弹窗。在装有 Android Platform Tools 的电脑执行下列命令。多台设备连接时，用 adb -s 指定目标。
3. 打开「小窗磁贴」，检查权限状态。点「添加到控制中心」，或编辑快捷开关，拖入「小窗」。完成后可关闭 USB 调试，平时无需连接电脑。

~~~powershell
Get-FileHash .\FlyTile-3.0.apk -Algorithm SHA256
adb devices
adb install -r FlyTile-3.0.apk
adb shell pm grant app.flytile.window android.permission.DUMP
adb shell pm grant app.flytile.window android.permission.PACKAGE_USAGE_STATS
adb shell cmd appops set app.flytile.window GET_USAGE_STATS allow
~~~

DUMP 可读取广泛的系统诊断信息，使用情况访问也属于敏感授权。这台 Flyme 的任务接口检查两者，单独开启设置里的使用情况开关可能仍然失败。应用只在点击时执行固定任务查询，不保存返回的任务列表、不查询历史使用事件。清单没有网络权限。不使用 Root、无障碍、悬浮窗、游戏进程注入或模拟输入。3.0 不含灵动光环配置。

## 使用与样式

打开目标应用并保持全屏，下拉控制中心，点「小窗」。长按磁贴可回设置页。先用系统设置或计算器验证。

| 样式 | Flyme 参数 | 选择建议 |
| --- | ---: | --- |
| 迷你小窗 | 11 | 默认。先试这一项，已有真机切换记录 |
| 贴边迷你 | 12 | 想让窗口靠边时尝试，效果由系统决定 |
| 自由小窗 | 1035 | 希望自由调整窗口时尝试，系统或目标应用可能不支持 |

假设计算器全屏，设置以小窗显示，无论设置小窗保持打开还是刚刚关闭，磁贴都应选择计算器。若当前在桌面、锁屏、最近任务界面，或无法确定唯一目标，则不拉起历史应用。

## 为什么不会按最近使用顺序选错

1. [Tasks.java](java/Tasks.java) 执行 dumpsys -t 2 activity activities。只在 Display 0 解析主用户的 standard 任务，要求 visible、visibleRequested 都为 true 且窗口模式为 fullscreen。通过任务号对应到顶层 Activity 的包名。
2. [WindowTile.java](java/WindowTile.java) 排除自身、系统界面和 Flyme 桌面。取得目标启动入口后，在真正发起切换前重新读取任务号和包名。两次不一致就取消。
3. 使用 SINGLE_TOP 等标记、Flyme 窗口参数与 PendingIntent 请求切换。taskId 只用于比对，并未强制指定任务。多实例、启动中转页或特殊游戏可能重建页面。换窗前保存进度，无法承诺游戏兼容性或账号风控结果。

## 排查与撤销

| 现象 | 处理 |
| --- | --- |
| 未找到全屏应用 | 确认未处于分屏、桌面或锁屏，且已用主用户打开普通全屏应用。重试前检查权限 |
| 切换时提示目标已变化 | 等动画结束后再点击，避免快速切应用 |
| 选对应用却没有切窗 | 先改回迷你小窗，再用系统设置验证。Flyme 更新后任务输出格式或窗口模式可能改变 |
| adb 安装报签名冲突 | 请使用同一签名的安装包。卸载旧包会删除设置，请先确认是否接受 |
| 仍看到旧版磁贴 | 较早的 2.2 包名为 com.example.smallwindowtile，需手动移除其磁贴，再添加新版 |

不再使用时，先从控制中心移除磁贴，可在保留应用的情况下撤销权限。

~~~powershell
adb shell cmd appops set app.flytile.window GET_USAGE_STATS default
adb shell pm revoke app.flytile.window android.permission.PACKAGE_USAGE_STATS
adb shell pm revoke app.flytile.window android.permission.DUMP
~~~

## 构建与测试

Windows、PowerShell 7.3+、JDK 25、Android SDK Platform 35、Build Tools 35.0.0。配置 ANDROID_HOME 指向含 platforms 和 build-tools 的 SDK 根目录。脚本直接调用 aapt2、javac、D8、zipalign 和 apksigner，无需 Gradle。

请在仓库外使用自己的单密钥 PKCS12 签名库，密钥口令与库口令相同。首次生成可执行下面第一行，已有密钥请跳过。不要提交签名库、密码、API Key 或设备日志。自行签名的 APK 无法直接覆盖其他签名版本。

~~~powershell
keytool -genkeypair -keystore ../FlyTile-release.p12 -storetype PKCS12 -alias release -keyalg RSA -keysize 3072 -validity 10000
$env:ANDROID_SIGNING_STORE = (Resolve-Path ../FlyTile-release.p12).Path
$env:ANDROID_SIGNING_PASSWORD = Read-Host "签名库口令" -MaskInput
try { ./build.ps1 } finally { Remove-Item Env:ANDROID_SIGNING_PASSWORD }
~~~

在仓库根目录生成 FlyTile.apk。预编译下载文件为实测版本，重新构建的 ZIP 条目时间、签名等可能不同。SHA256SUMS 仅对应预编译包。

~~~powershell
javac -d build java/Tasks.java tests/Regression.java
java -cp build app.flytile.window.Regression
~~~

回归测试覆盖 13 个样例，包括已有小窗、隐藏任务、多显示屏、桌面和不完整记录。魅族 21 上用设置和计算器测试迷你小窗，两次均保留任务编号和页面实例。其他设备、其他样式和游戏未逐一验证。

