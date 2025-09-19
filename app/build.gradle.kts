plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
}

android {
    namespace = "com.example.findmydevice"
    compileSdk = 35

    defaultConfig {
//        applicationId = "com.example.findmydevice"
        applicationId = "com.connect.clap.to.find.my.phone.finder.mobile.app"
        minSdk = 24
        targetSdk = 35
//        Samsung
        versionCode = 3
        versionName = "1.3.3"
//        Play Store
//        versionCode = 13
//        versionName = "11.3"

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    bundle {

        language {
            enableSplit = false
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.media3.common.ktx)
    implementation(libs.firebase.crashlytics)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.firebase.analytics)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("androidx.core:core-splashscreen:1.0.1")

    implementation("com.intuit.sdp:sdp-android:1.1.1")
    implementation("com.intuit.ssp:ssp-android:1.1.1")

    //View Pager
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    //    Permission Management
    implementation("com.karumi:dexter:6.2.3")

    // Navigation Component
    val navVersion = "2.8.8"
    implementation("androidx.navigation:navigation-fragment-ktx:$navVersion")
    implementation("androidx.navigation:navigation-ui-ktx:$navVersion")

    //    Lottie
    implementation("com.airbnb.android:lottie:6.2.0")

    implementation(project(":library"))

//    toggle
    implementation("com.github.angads25:toggle:1.1.0")

    implementation("com.github.bumptech.glide:glide:4.12.0")

    //Google Ads
    implementation("com.google.android.gms:play-services-ads:24.4.0")

//  Google In App Purchase
    implementation("com.android.billingclient:billing:6.0.1")
    implementation("com.android.billingclient:billing-ktx:6.0.1")

    implementation("org.tensorflow:tensorflow-lite-task-audio:0.2.0")

    implementation("androidx.media3:media3-exoplayer:1.3.1")

    implementation("com.google.android.play:review:2.0.2")
    implementation("com.google.android.play:review-ktx:2.0.2")


    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")


}