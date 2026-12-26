plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
}
android {
 namespace = "com.maxido.moviehouse"
 compileSdk = 35
 defaultConfig {
  applicationId = "com.maxido.moviehouse"
  minSdk = 24
  targetSdk = 35
  versionCode = 2
  versionName = "1.1.0"
  val apiUrl = providers.gradleProperty("moviehouseApiBaseUrl").orElse("https://example.invalid/").get()
  buildConfigField("String", "MOVIEHOUSE_API_BASE_URL", "\"$apiUrl\"")
 }
 buildFeatures { compose = true; buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 val bom = platform("androidx.compose:compose-bom:2024.12.01")
 implementation(bom)
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 implementation("com.squareup.okhttp3:okhttp:4.12.0")
 implementation("androidx.media3:media3-exoplayer:1.5.1")
 implementation("androidx.media3:media3-ui:1.5.1")
 implementation("io.coil-kt:coil-compose:2.7.0")
 debugImplementation("androidx.compose.ui:ui-tooling")
}
