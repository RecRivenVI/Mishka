plugins {
    alias(libs.plugins.androidLibrary)
    id("mishkax.build-logic")
}

android {
    namespace = "com.rosan.app_process"

    compileSdk {
        version = release(ProjectConfig.Android.COMPILE_SDK) {
            minorApiLevel = ProjectConfig.Android.COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        minSdk = ProjectConfig.Android.MIN_SDK
    }
}

dependencies {
    compileOnly(projects.hiddenApi)
    compileOnly(libs.androidx.annotation)

    implementation(libs.hiddenapibypass)
}
