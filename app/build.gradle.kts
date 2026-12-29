// SPDX-License-Identifier: GPL-3.0-or-later
plugins { id("com.android.application")  }
android {
    namespace = "org.example.pdfsync"
    compileSdk = 37
    defaultConfig {
        applicationId = "org.example.pdfsync"
        minSdk = 26
        targetSdk = 37
        // Release builds take the version from the Git tag (see the release job).
        versionCode = System.getenv("VERSION_CODE")?.toInt() ?: 1
        versionName = System.getenv("VERSION_NAME") ?: "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        System.getenv("KEYSTORE_FILE")?.let { path ->
            create("release") {
                storeFile = file(path)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }
    buildTypes { release { signingConfig = signingConfigs.findByName("release") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    packaging { resources.excludes += "META-INF/{LICENSE*,NOTICE*}" }
}
dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("commons-net:commons-net:3.13.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
