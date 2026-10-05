# CarDashForge ProGuard / R8 Rules

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt & Dagger
-keep class * extends dagger.hilt.internal.UnsafeCasts
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}
-keep class **_HiltModules*

# Kotlin Coroutines
-keepclassmembers class kotlinx.coroutines.android.HandlerDispatcher {
    <init>(...);
}

# Coil Image Loader
-keep class coil3.** { *; }

# Keep Data Models for DataStore & Room
-keep class com.qilabs.cardashforge.domain.model.** { *; }
-keep class com.qilabs.cardashforge.data.trip.** { *; }
