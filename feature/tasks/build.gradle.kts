plugins {
    id("ant.kmp.feature")
    alias(libs.plugins.hotswan.compiler)
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(libs.datetime.wheel.picker)
    }
    sourceSets.commonTest.dependencies {
        implementation(project(":core:domain"))
        implementation(libs.androidx.lifecycle.viewmodel)
        implementation(libs.compose.foundation)
    }
}
