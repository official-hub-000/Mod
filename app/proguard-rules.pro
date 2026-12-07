# Keep signing and patching classes available to reflection-free runtime use.
-keep class com.android.apksig.** { *; }
-dontwarn com.android.apksig.**
