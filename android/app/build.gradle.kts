plugins {
    id("com.android.application")
}

android {
    namespace = "com.qiang.stockh5"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.qiang.stockh5"
        minSdk = 24
        targetSdk = 34
        // versionCode 决定"能不能覆盖安装"和"要不要提示更新"，必须单调递增。
        // 约定：1000 + 修订号（1.0.05 → 1005）。改 app.py 的 APP_VERSION 时一起改这里。
        versionCode = 1005
        versionName = "1.0.05"       # 与 app.py 的 APP_VERSION 保持一致
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
