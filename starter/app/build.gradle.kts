plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.lordreset.fnb58.core"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        // Distinct id so the starter installs beside the real app it was
        // distilled from; rename to your own when you scaffold.
        applicationId = "com.lordreset.starter"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    sourceSets {
        // The shared component library lives at the repo root: one copy,
        // used by every scaffolded app. Kotlin does not care that the
        // package names do not match the folder names.
        getByName("main") {
            // One copy of the component library, minus the widget/wear pieces
            // that need Glance dependencies a phone starter does not carry.
            kotlin.srcDir(
                fileTree("../../components") {
                    include("**/*.kt")
                    exclude("**/GlanceWidgetTheme.kt")
                    exclude("**/BubbleAndFaceRoles.kt")
                    // Orphaned: imports a roundToIntPx helper that lives in another project.
                    exclude("**/SeekSlider.kt")
                },
            )
        }
    }

    sourceSets {
        // The library's own tests run against the same single copy of the sources.
        getByName("test") { kotlin.srcDir("../../tests") }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        // Compose UI and screenshot tests run on the JVM (Robolectric), no device needed.
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.maxHeapSize = "3g"
            it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 3)
            it.systemProperty("robolectric.graphicsMode", "NATIVE")
            it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
            // -Pshots=<dir> also writes a PNG of every part, screen and theme there.
            providers.gradleProperty("shots").orNull?.let { dir -> it.systemProperty("shots", dir) }
        }
    }
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
        )
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material3.adaptive:adaptive:1.3.0")
    implementation("androidx.window:window:1.5.0")
    implementation("dev.chrisbanes.haze:haze:2.0.0")
    implementation("dev.chrisbanes.haze:haze-blur:2.0.0")
    implementation("dev.chrisbanes.haze:haze-glass:2.0.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("com.google.zxing:core:3.6.0")
}
