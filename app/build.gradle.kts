plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)

}

android {
    namespace = "com.example.tourease"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.tourease"
        minSdk = 28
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
        sourceCompatibility = JavaVersion.VERSION_1_10
        targetCompatibility = JavaVersion.VERSION_1_10
    }
    buildFeatures {
        viewBinding = true
    }


}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation (libs.firebase.firestore)
    implementation(libs.activity)

    implementation (libs.play.services.auth)
    implementation (libs.firebase.auth)
    implementation(libs.constraintlayout)
    implementation(libs.coordinatorlayout)
    implementation(libs.car.ui.lib)

    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.firebase.storage)
    implementation(libs.legacy.support.v4)
    implementation(libs.recyclerview)
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    implementation (libs.firebase.firestore.v24100)
    implementation ("com.stripe:stripe-android:20.45.0")
    implementation ("com.airbnb.android:lottie:6.4.0")
    implementation ("de.hdodenhof:circleimageview:3.1.0")
    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation ("com.google.zxing:core:3.5.2")


    implementation (libs.okhttp)
    implementation (libs.gson)




    implementation (libs.glide)
    implementation (libs.facebook.core)
    implementation (libs.facebook.android.sdk)
    implementation (libs.core.ktx)
    implementation (libs.firebase.firestore.v2471)

    annotationProcessor (libs.compiler)

    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}