-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class ru.netschool.md3.data.model.**$$serializer { *; }
-keepclassmembers class ru.netschool.md3.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class ru.netschool.md3.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-dontwarn okhttp3.**
-dontwarn okio.**
