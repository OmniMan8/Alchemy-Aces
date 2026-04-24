plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.dashboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.dashboard"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("com.google.android.exoplayer:exoplayer:2.18.1")
implementation(libs.appcompat)
implementation(libs.material)
implementation(libs.activity)
implementation(libs.constraintlayout)
implementation(libs.play.services.tasks)
implementation(libs.firebase.firestore)
implementation(libs.firebase.database)
    implementation(libs.datastore.core.android)
    testImplementation(libs.junit)
androidTestImplementation(libs.ext.junit)
androidTestImplementation(libs.espresso.core)
implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore:25.1.1")
    implementation("com.google.firebase:firebase-auth:21.2.0")
    implementation("com.google.firebase:firebase-core:21.1.0")
    implementation ("androidx.work:work-runtime:2.8.1")
    implementation("com.google.firebase:firebase-messaging:23.1.1")
    implementation("com.google.firebase:firebase-analytics:21.2.0")
    implementation("androidx.core:core:1.9.0")
    implementation("com.google.firebase:firebase-messaging:23.4.0")
    implementation("androidx.work:work-runtime:2.9.0")
    implementation("com.google.firebase:firebase-firestore:24.2.0")
}

