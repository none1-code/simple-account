import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// 从 local.properties 读取 API Key（local.properties 已在 .gitignore 中，不会被提交到 Git）
fun getLocalProperty(key: String): String {
    val properties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        properties.load(localPropertiesFile.inputStream())
    }
    return properties.getProperty(key) ?: ""
}

android {
    namespace = "com.example.accounting"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.accounting"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 将 DeepSeek API Key 注入 BuildConfig（安全：local.properties 不会被提交）
        buildConfigField("String", "DEEPSEEK_API_KEY", "\"${getLocalProperty("DEEPSEEK_API_KEY")}\"")
    }

    // 启用 BuildConfig 生成（AGP 8.x 默认关闭）
    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.cardview) // CardView 支持
    implementation(libs.swiperefreshlayout) // 下拉刷新支持
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}