plugins {
    alias(libs.plugins.androidLibrary)
    id("mishkax.build-logic")
}

android {
    namespace = "io.github.recrivenvi.mishkax.hiddenapi"

    compileSdk {
        version = release(ProjectConfig.Android.COMPILE_SDK) {
            minorApiLevel = ProjectConfig.Android.COMPILE_SDK_MINOR
        }
    }
    defaultConfig {
        minSdk = ProjectConfig.Android.MIN_SDK
    }
}
