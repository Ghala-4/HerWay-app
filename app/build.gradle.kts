plugins {
    id("com.android.application")
    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.herway3"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.herway3"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
}
dependencies {
    // Material3 library
    implementation("com.google.android.material:material:1.10.0")
    
    // RecyclerView and CardView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    
    // Firebase BoM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))
    
    // Firebase dependencies (versions managed by BoM)
    implementation("com.google.firebase:firebase-analytics")
    // لو هتستخدم Firestore:
    implementation("com.google.firebase:firebase-firestore")
    // لو هتستخدم Auth:
    implementation("com.google.firebase:firebase-auth")
    // لو هتستخدم Realtime Database:
    implementation("com.google.firebase:firebase-database")
    androidTestImplementation ("androidx.test.ext:junit:1.1.5")
    androidTestImplementation ("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation ("androidx.test:core:1.5.0")
    androidTestImplementation ("androidx.test:runner:1.5.2")
    androidTestImplementation ("androidx.test:rules:1.5.0")
    androidTestImplementation ("androidx.test:monitor:1.6.0")
    testImplementation ("junit:junit:4.13.2")




}