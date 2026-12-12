# Keep Retrofit API interfaces and Moshi @Json DTOs for release minification safety
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep Moshi Kotlin data classes & Json annotations
-keepclassmembers class com.example.data.remote.** {
    *;
}
-keepclassmembers class com.example.data.model.** {
    *;
}
-keep class kotlin.Metadata { *; }
