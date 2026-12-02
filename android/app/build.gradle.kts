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
        versionCode = 1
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
