plugins {
    id("com.android.application")
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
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
    namespace = "com.splunk.rum.flutter.root.exampleapp.root_example_app"
    compileSdk = flutter.compileSdkVersion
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
        applicationId = "com.splunk.rum.flutter.root.exampleapp.root_example_app"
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

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.3")
}

flutter {
    source = "../.."
}
