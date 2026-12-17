plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ec.edu.uteq.revistas"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ec.edu.uteq.revistas"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.recyclerview)
    implementation(libs.volley)
    implementation(libs.glide)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.circleimageview)
}
