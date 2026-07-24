# Pixora specific ProGuard/R8 rules

# Keep domain models from being obfuscated or removed as they are mapped by Firebase RTDB
-keep class uz.kmax.pixora.domain.** { *; }

# Keep Firebase Database properties annotations
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
}

# Google Play Billing Library keep rules
-keep class com.android.billingclient.api.** { *; }

# Remove Log calls in release build
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** e(...);
    public static *** w(...);
}

# --- Ads Mediation & SDKs Fixes ---

# Meta (Facebook) Ads Fix
-dontwarn com.facebook.infer.annotation.**
-keep class com.facebook.ads.** { *; }

# Unity Ads Fix
-keep class com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-dontwarn com.unity3d.services.**

# ironSource Fix
-keepclassmembers class * {
    @com.ironsource.sdk.utils.SDKUtils$* <fields>;
    @com.ironsource.sdk.utils.SDKUtils$* <methods>;
}
-keep class com.ironsource.** { *; }
-dontwarn com.ironsource.**

# Yandex Ads Fix
-keep class com.yandex.mobile.ads.** { *; }
-dontwarn com.yandex.mobile.ads.**

# AdMob & Google Play Services
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
