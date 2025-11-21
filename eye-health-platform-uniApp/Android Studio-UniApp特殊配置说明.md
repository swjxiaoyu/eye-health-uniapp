# Android Studio 打包 UniApp 项目的特殊配置说明

## ⚠️ 重要提示
UniApp 项目在 Android Studio 中确实需要一些特殊配置，这些配置对于正常打包至关重要。

---

## 第一部分：Android Studio 项目设置

### 1. Gradle 版本配置
**位置：** `File` → `Project Structure` → `Project`

**需要检查：**
- **Gradle Version：** 建议使用 7.5 或更高版本（但不要超过 8.0）
- **Android Gradle Plugin Version：** 建议使用 7.0.0 或更高版本
- **JDK Version：** 必须使用 JDK 8 或 JDK 11（不要使用 JDK 17+）

**如何配置：**
1. 打开 `File` → `Project Structure`
2. 左侧选择 `Project`
3. 检查并设置：
   - Gradle Version: `7.5` 或 `7.6`
   - Android Gradle Plugin Version: `7.0.0` 或 `7.1.0`
   - JDK: 选择 JDK 8 或 JDK 11

---

### 2. SDK 配置
**位置：** `File` → `Settings` → `Appearance & Behavior` → `System Settings` → `Android SDK`

**必须安装的组件：**
- ✅ Android SDK Platform-Tools
- ✅ Android SDK Build-Tools (版本 30.0.3 或更高)
- ✅ Android SDK Platform (API Level 33) - 根据 manifest.json 中的 `targetSdkVersion: 33`
- ✅ Android SDK Platform (API Level 21) - 根据 manifest.json 中的 `minSdkVersion: 21`
- ✅ Android Support Repository
- ✅ Google Play services

**如何检查：**
1. `File` → `Settings` → `Android SDK`
2. 切换到 `SDK Platforms` 标签
3. 确保勾选了：
   - Android 13.0 (API 33) ✅
   - Android 5.0 (API 21) ✅
4. 切换到 `SDK Tools` 标签
5. 确保勾选了：
   - Android SDK Build-Tools ✅
   - Android SDK Platform-Tools ✅
   - Android SDK Command-line Tools ✅

---

### 3. Gradle JDK 配置
**位置：** `File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Gradle`

**重要配置：**
- **Gradle JDK：** 必须选择 JDK 8 或 JDK 11（不要使用 JDK 17+）
- **Gradle user home：** 使用默认值即可
- **Use Gradle from：** 选择 `Specified location` 或使用项目中的 Gradle Wrapper

**如何配置：**
1. `File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Gradle`
2. 在 `Gradle JDK` 下拉框中选择 JDK 8 或 JDK 11
3. 如果列表中没有，点击 `Download JDK...` 下载

---

### 4. 项目结构配置
**位置：** `File` → `Project Structure` → `Modules`

**需要检查：**
- 确保 `app` 模块存在
- 确保 `app` 模块的 `Package name` 正确（通常从 manifest.json 中的 `appid` 生成）
- 确保 `Min SDK Version` 为 21（与 manifest.json 中的 `minSdkVersion` 一致）
- 确保 `Target SDK Version` 为 33（与 manifest.json 中的 `targetSdkVersion` 一致）

**如何检查：**
1. `File` → `Project Structure`
2. 左侧选择 `Modules` → `app`
3. 检查 `Default Config` 标签：
   - Application ID: 应该是类似 `io.dcloud.UNI63F876A` 的格式
   - Min SDK Version: `21`
   - Target SDK Version: `33`
   - Compile SDK Version: `33`

---

## 第二部分：build.gradle 文件配置

### 1. 项目级 build.gradle
**文件位置：** 项目根目录的 `build.gradle`

**需要检查的内容：**
```gradle
buildscript {
    repositories {
        google()
        mavenCentral()
        // UniApp 可能需要添加以下仓库
        maven { url 'https://maven.aliyun.com/repository/public' }
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:7.0.0'  // 或更高版本
        // UniApp 可能需要其他插件
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
        // UniApp 可能需要添加以下仓库
        maven { url 'https://maven.aliyun.com/repository/public' }
    }
}
```

---

### 2. app 模块级 build.gradle
**文件位置：** `app/build.gradle`

**需要检查的内容：**

#### 2.1 基本配置
```gradle
android {
    compileSdkVersion 33  // 必须与 manifest.json 中的 targetSdkVersion 一致
    
    defaultConfig {
        applicationId "io.dcloud.UNI63F876A"  // 从 manifest.json 的 appid 生成
        minSdkVersion 21  // 必须与 manifest.json 中的 minSdkVersion 一致
        targetSdkVersion 33  // 必须与 manifest.json 中的 targetSdkVersion 一致
        versionCode 100  // 从 manifest.json 中的 versionCode 获取
        versionName "1.0.0"  // 从 manifest.json 中的 versionName 获取
        
        // UniApp 可能需要以下配置
        ndk {
            abiFilters 'armeabi-v7a', 'arm64-v8a', 'x86'  // 与 manifest.json 中的 abiFilters 一致
        }
    }
    
    // 编译选项
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}
```

#### 2.2 依赖配置
```gradle
dependencies {
    // UniApp 核心依赖（HBuilderX 导出时会自动添加）
    implementation 'com.alibaba:fastjson:1.2.83'
    implementation 'androidx.appcompat:appcompat:1.3.1'
    // ... 其他依赖
}
```

---

## 第三部分：manifest.json 配置检查

### 在 Android Studio 中检查 AndroidManifest.xml
**文件位置：** `app/src/main/AndroidManifest.xml`

**需要确认的内容：**

#### 1. 权限配置
确保所有在 `manifest.json` 中配置的权限都已添加到 `AndroidManifest.xml`：

```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.CHANGE_NETWORK_STATE"/>
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE"/>
<uses-permission android:name="android.permission.CAMERA"/>
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
<!-- ... 其他权限 -->
```

**注意：** HBuilderX 导出时应该会自动添加这些权限，但需要确认。

#### 2. Application 配置
检查 `AndroidManifest.xml` 中的 `<application>` 标签：
- `android:name` 应该指向 UniApp 的 Application 类
- `android:icon` 和 `android:label` 应该正确设置

---

## 第四部分：网络和安全配置

### 1. 网络安全配置（如果使用 HTTP）
**文件位置：** `app/src/main/res/xml/network_security_config.xml`

如果您的应用需要访问 HTTP 接口（非 HTTPS），需要创建此文件：

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

然后在 `AndroidManifest.xml` 的 `<application>` 标签中添加：
```xml
<application
    ...
    android:networkSecurityConfig="@xml/network_security_config">
```

**注意：** 如果您的 API 使用 HTTPS，则不需要此配置。

---

### 2. 允许 HTTP 流量（Android 9+）
如果目标 SDK 是 28 或更高，默认不允许 HTTP 流量。如果必须使用 HTTP，需要：

1. 创建 `network_security_config.xml`（如上）
2. 在 `AndroidManifest.xml` 中引用

---

## 第五部分：构建变体配置

### 1. Build Variants
**位置：** 底部工具栏的 `Build Variants` 标签

**需要检查：**
- 选择 `release` 变体进行正式打包
- 选择 `debug` 变体进行测试打包

**如何切换：**
1. 点击底部工具栏的 `Build Variants`
2. 在 `app` 模块的 `Active Build Variant` 下拉框中选择 `release` 或 `debug`

---

### 2. 签名配置（Release 版本必需）
**位置：** `File` → `Project Structure` → `Modules` → `app` → `Signing Configs`

**配置步骤：**
1. 创建或选择签名密钥库
2. 填写密钥库信息
3. 在 `Build Variants` 中应用签名配置

---

## 第六部分：常见 UniApp 特定问题

### 1. 资源文件路径问题
**问题：** 某些资源文件找不到

**解决：**
- 检查 `app/src/main/assets/apps/` 目录是否存在
- 检查 `app/src/main/assets/data/` 目录是否存在
- 这些目录是 UniApp 运行时需要的

---

### 2. 原生插件问题
**问题：** 如果使用了 UniApp 原生插件

**解决：**
- 确保插件已正确集成到 Android 项目中
- 检查 `app/build.gradle` 中是否有插件相关的依赖
- 检查 `AndroidManifest.xml` 中是否有插件相关的配置

---

### 3. 混淆配置
**位置：** `app/proguard-rules.pro`

**注意：** UniApp 可能需要特殊的混淆规则，HBuilderX 导出时应该会自动生成，但需要确认文件存在。

---

## 第七部分：验证清单

在开始打包前，请确认以下所有项：

### ✅ 环境配置
- [ ] JDK 8 或 JDK 11 已安装并配置
- [ ] Android SDK 已安装（API 21 和 API 33）
- [ ] Android SDK Build-Tools 已安装
- [ ] Gradle 版本正确（7.5+）
- [ ] Android Gradle Plugin 版本正确（7.0.0+）

### ✅ 项目配置
- [ ] Gradle JDK 设置为 JDK 8 或 JDK 11
- [ ] `compileSdkVersion` 为 33
- [ ] `minSdkVersion` 为 21
- [ ] `targetSdkVersion` 为 33
- [ ] `versionCode` 和 `versionName` 正确
- [ ] `applicationId` 正确

### ✅ 权限配置
- [ ] `AndroidManifest.xml` 中包含所有需要的权限
- [ ] 权限与 `manifest.json` 中的配置一致

### ✅ 资源文件
- [ ] `app/src/main/assets/` 目录存在
- [ ] UniApp 资源文件完整

### ✅ 网络配置
- [ ] 如果使用 HTTP，已配置网络安全配置
- [ ] 如果使用 HTTPS，证书配置正确

### ✅ 签名配置
- [ ] Release 版本已配置签名
- [ ] 签名密钥库文件存在且可访问

---

## 第八部分：快速检查命令

在 Android Studio 的 Terminal 中执行以下命令进行快速检查：

```bash
# 检查 Gradle 版本
./gradlew -v

# 检查项目配置
./gradlew tasks

# 清理项目
./gradlew clean

# 检查依赖
./gradlew dependencies
```

---

## 总结

UniApp 项目在 Android Studio 中需要特别注意：

1. **JDK 版本：** 必须使用 JDK 8 或 JDK 11（不要用 JDK 17+）
2. **SDK 版本：** 必须与 manifest.json 中的配置一致
3. **Gradle 版本：** 建议使用 7.5+，但不要超过 8.0
4. **权限配置：** 确保所有权限都已添加到 AndroidManifest.xml
5. **资源文件：** 确保 UniApp 的资源文件完整
6. **网络配置：** 如果使用 HTTP，需要配置网络安全配置

按照以上配置，应该可以成功打包 UniApp 项目。


