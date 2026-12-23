# Nakshatra on Watch Proguard Rules

-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

-keep class com.nakshatra.watch.data.** { *; }
-keep class com.nakshatra.watch.astronomy.** { *; }
-keep class com.nakshatra.watch.service.** { *; }
-keep class com.nakshatra.watch.viewmodel.** { *; }
