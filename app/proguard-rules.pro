# ProGuard rules for The Balance Bite

# Keep Room entities
-keep class com.balancebite.data.entity.** { *; }

# Keep Firebase Auth and Firestore models
-keepclassmembers class * {
    @com.google.firebase.firestore.ServerTimestamp *;
}

-keep class com.google.firebase.firestore.** { *; }

# Keep MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Keep Gson
-keep class com.google.gson.** { *; }

# Keep Android Navigation
-keep class androidx.navigation.** { *; }

# Keep the Application class and its descendants (to be safe)
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Fragment
-keep public class * extends androidx.fragment.app.Fragment
-keep public class * extends android.app.Service

# Keep Stripe and don't warn about missing optional dependencies
-keep class com.stripe.** { *; }
-dontwarn com.stripe.**
