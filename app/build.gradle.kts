plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.conquistafoco.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.conquistafoco.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val googleTestAppId = "ca-app-pub-3940256099942544~3347511713"
    val googleTestBannerId = "ca-app-pub-3940256099942544/9214589741"
    val releaseAdMobAppId = providers.gradleProperty("ADMOB_APP_ID").orNull
    val releaseAdMobBannerId = providers.gradleProperty("ADMOB_BANNER_ID").orNull

    buildTypes {
        debug {
            manifestPlaceholders["adMobAppId"] = googleTestAppId
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$googleTestBannerId\"")
            buildConfigField("boolean", "ADS_CONFIGURED", "true")
        }
        release {
            isMinifyEnabled = false
            // A release sem credenciais reais continua compilável, porém não solicita anúncios.
            manifestPlaceholders["adMobAppId"] = releaseAdMobAppId ?: googleTestAppId
            buildConfigField("String", "ADMOB_BANNER_ID", "\"${releaseAdMobBannerId.orEmpty()}\"")
            buildConfigField(
                "boolean",
                "ADS_CONFIGURED",
                (releaseAdMobAppId != null && releaseAdMobBannerId != null).toString(),
            )
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.09.01"))
    implementation("androidx.activity:activity-compose:1.12.4")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.9.5")
    implementation("androidx.datastore:datastore-preferences:1.2.0")
    implementation("androidx.work:work-runtime-ktx:2.10.5")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    implementation("com.google.android.gms:play-services-ads:25.4.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
    implementation("com.android.billingclient:billing-ktx:9.1.0")
    ksp("androidx.room:room-compiler:2.8.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.09.01"))
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }
