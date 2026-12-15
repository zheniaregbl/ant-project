plugins {
    id("ant.kmp.feature")
    alias(libs.plugins.hotswan.compiler)
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(libs.datetime.wheel.picker)
    }
}
