plugins {
    id("com.android.application")
}

android {
    namespace = "kr.ieumfish.ilryeok"
    compileSdk = 35

    defaultConfig {
        applicationId = "kr.ieumfish.ilryeok"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
