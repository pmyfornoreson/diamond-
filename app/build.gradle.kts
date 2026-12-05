plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.diamond.island"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.diamond.island"
        minSdk = 29
        targetSdk = 34
        versionCode = 11
        versionName = "1.3.5"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}
dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:data"))
    implementation(project(":feature:pill"))
    implementation(project(":feature:notifications"))
    implementation(project(":feature:lockscreen"))
    implementation(project(":feature:controlpanel"))
    implementation(project(":feature:owl"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:themes"))
    implementation(project(":feature:widgets"))
    implementation(project(":feature:media"))
    implementation(project(":feature:calls"))
    implementation(project(":feature:health"))
    implementation(project(":feature:automation"))
    implementation(project(":feature:privacy"))
    implementation(project(":feature:productivity"))
    implementation(project(":feature:gestures"))
    implementation(project(":feature:game"))
    implementation(project(":feature:social"))
    implementation(project(":feature:notifintel"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.material3)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.glance)
    ksp(libs.hilt.compiler)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}