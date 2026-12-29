// SPDX-License-Identifier: GPL-3.0-or-later
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "org.example.pdfsync"
    compileSdk = 35
    defaultConfig {
        applicationId = "org.example.pdfsync"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources.excludes += "META-INF/{LICENSE*,NOTICE*}" }
}
dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("commons-net:commons-net:3.11.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
