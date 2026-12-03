# ProClarity Global (global.proclarity.app) - Release R8 Full Mode Rules

# ==============================================================================
# 1. Crash Reporting & Debug Line Mapping
# ==============================================================================
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# Preserve Kotlin metadata for reflection/serialization/KSP runtime checks
-keep class kotlin.Metadata { *; }

# ==============================================================================
# 2. Kotlinx Serialization (@Serializable Routes, DTOs, Companion Serializers)
# ==============================================================================
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Companion.serializer() and generated $$serializer classes for all @Serializable DTOs & routes
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static final <1>$Companion Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keep,includedescriptorclasses class <1>$$serializer { *; }

-keep class kotlinx.serialization.KSerializer { *; }
-keep class kotlinx.serialization.modules.** { *; }

# Preserve ProClarity domain DTOs and navigation route definitions
-keep class com.example.domain.model.** { *; }
-keep class com.example.ui.ProClarityRoutes { *; }

# ==============================================================================
# 3. Room Database Entities, DAOs, TypeConverters & Generated _Impl Classes
# ==============================================================================
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase$Migration { *; }
-keep class androidx.room.Room { *; }
-keep class androidx.room.RoomDatabase** { *; }
-keep class * extends androidx.sqlite.db.SupportSQLiteOpenHelper { *; }

# Keep all Room @Entity, @Dao, and @TypeConverter classes + generated _Impl bindings
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * implements com.example.data.local.*Dao { *; }
-keep class com.example.data.local.** { *; }
-keepnames class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# ==============================================================================
# 4. Retrofit Interfaces, OkHttp & Moshi DTOs (R8 Full Mode Safe)
# ==============================================================================
# Keep generic return types (Call<T>, Response<T>, Flow<T>) and HTTP method annotations
-keepattributes Signature,Exceptions
-keepclasseswithmembers,allowshrinking interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-keepclassmembers class okhttp3.** { *; }

# Moshi reflection / codegen adapters if enabled
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class * extends com.squareup.moshi.JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# ==============================================================================
# 5. Encrypted Storage, Android KeyStore & NDPA 2023 Consent Protection
# ==============================================================================
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-keepclassmembers class * extends com.google.crypto.tink.shaded.protobuf.GeneratedMessageLite { *; }
-dontwarn com.google.crypto.tink.**
-dontwarn javax.crypto.**

-keep class com.example.data.local.EncryptedPreferenceCipher { *; }
-keep class com.example.data.local.NdpaConsentManager { *; }
-keep class com.example.data.local.NdpaConsentState { *; }

# ==============================================================================
# 6. WorkManager, Coroutines & Enum Safety
# ==============================================================================
-keep class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.example.data.sync.SyncOutboxWorker { *; }

-keepclassmembers class * extends java.lang.Enum {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Ignore compile-time / optional JVM annotations
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
