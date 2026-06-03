# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keep class com.opnsense.wol.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn org.bouncycastle.**
-dontwarn com.google.errorprone.**