plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
dependencies { implementation("androidx.core:core-ktx:1.15.0") }
android {
 namespace="tj.shohin.tasbih"
 compileSdk=35
 compileOptions {
  sourceCompatibility=JavaVersion.VERSION_17
  targetCompatibility=JavaVersion.VERSION_17
 }
 kotlinOptions { jvmTarget="17" }
 defaultConfig {
  applicationId="tj.shohin.tasbih"
  minSdk=26
  targetSdk=35
  versionCode=1
  versionName="1.0.0"
 }
}
