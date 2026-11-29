import java.util.Properties

plugins {
    id("com.android.application")
    id("dev.flutter.flutter-gradle-plugin")
}

// Signing key for the APKs published on GitHub. CI writes key.properties from
// repository secrets. Without the file (F-Droid, forks, fresh clones) release
// APKs are left unsigned, so whoever distributes them signs with their own key.
val keystorePropertiesFile = rootProject.file("key.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

android {
    namespace = "com.rk.budgetbuddy"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.rk.budgetbuddy"
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        // Both come from `version: <name>+<code>` in pubspec.yaml.
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("release") {
            // Keep R8 on (Flutter's default). It strips Flutter's unused Play Store
            // deferred-components classes, which reference Google's proprietary
            // Play Core library; F-Droid's APK scanner rejects builds that keep them.
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
        }
    }

    lint {
        // AGP 9.3's lint crashes on JDK 17 (NoSuchMethodError: List.removeLast(),
        // new in Java 21) while checking plugin code. Flutter, CI and F-Droid all
        // build with JDK 17, so skip the lint pass release builds run by default.
        checkReleaseBuilds = false
    }

    // AGP otherwise adds a dependency list to the APK signing block, encrypted
    // so that only Google can read it. F-Droid asks apps to leave it out.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

// AGP 9 built-in Kotlin: configured here rather than through `kotlinOptions`.
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}
