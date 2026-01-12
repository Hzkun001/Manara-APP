# Google Play Services Location
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.**

# Google Maps (jika dipakai)
-keep class com.google.android.gms.maps.** { *; }
-dontwarn com.google.android.gms.maps.**

# Jika pakai Places
-keep class com.google.android.libraries.places.** { *; }
-dontwarn com.google.android.libraries.places.**
