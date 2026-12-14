plugins {
    id("com.android.application")
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
    id("com.splunk.rum-okhttp3-auto-plugin") version "2.2.2"
    id("com.splunk.rum-httpurlconnection-auto-plugin") version "2.2.2"
}

// Either jetifier has to be disabled or bytebuddy version forced for network interception to work.
configurations
    .matching { it.name.contains("ByteBuddyClasspath", ignoreCase = true) }
    .all {
        resolutionStrategy {
            force("net.bytebuddy:byte-buddy:1.14.12")
        }
    }

// AGP resolves Netty and Kotlin separately for the app's host-side Unified Test Platform.
configurations.matching { it.name.startsWith("_internal-unified-test-platform") }.configureEach {
    dependencyConstraints.add(project.dependencies.constraints.create("org.jetbrains.kotlin:kotlin-stdlib:2.5.0") {
        because("CVE-2026-135284")
    })

    resolutionStrategy.eachDependency {
        if (requested.group == "io.netty") {
            useVersion("4.1.139.Final")
            because("CVE-2026-142443, CVE-2026-142444")
        }
    }
}

android {
    namespace = "com.splunk.rum.flutter.example"
    compileSdk = 36
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    defaultConfig {
        // TODO: Specify your own unique Application ID (https://developer.android.com/studio/build/application-id.html).
        applicationId = "com.splunk.rum.flutter.example"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        minSdk = 24  // Required by splunk_otel_flutter library
        targetSdk = flutter.targetSdkVersion
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    buildTypes {
        release {
            // TODO: Add your own signing config for the release build.
            // Signing with the debug keys for now, so `flutter run --release` works.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies{
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okio:okio:3.4.0")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.3")
}

flutter {
    source = "../.."
}
