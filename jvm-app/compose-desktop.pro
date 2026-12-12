# ServiceLoader reads META-INF/services/<service name>; adaptresourcefilenames only maps slash paths.
-keepnames class coil3.util.FetcherServiceLoaderTarget
-keepnames class coil3.util.DecoderServiceLoaderTarget
-keepnames class io.ktor.client.HttpClientEngineContainer
-keepnames class io.ktor.serialization.kotlinx.KotlinxSerializationExtensionProvider
-keepnames class org.slf4j.spi.SLF4JServiceProvider
-keep class * implements coil3.util.FetcherServiceLoaderTarget { <init>(); }
-keep class * implements coil3.util.DecoderServiceLoaderTarget { <init>(); }
-keep class * implements io.ktor.client.HttpClientEngineContainer { <init>(); }
-keep class * implements io.ktor.serialization.kotlinx.KotlinxSerializationExtensionProvider { <init>(); }
-keep class * implements kotlinx.coroutines.internal.MainDispatcherFactory { <init>(); }
-keep class * implements org.slf4j.spi.SLF4JServiceProvider { <init>(); }

# Atomic field updaters (atomicfu, Ktor, Okio) look their fields up by name.
-keepclassmembers class * {
    volatile <fields>;
}

# Class.getEnumConstants() calls values() reflectively.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# DataStore's shaded protobuf reads message fields reflectively.
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# JNA binds native functions to interface methods by name (composemediaplayer, FileKit).
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.Library { *; }
-keep class * implements com.sun.jna.Callback { *; }
-keep class * extends com.sun.jna.Structure { *; }
-keep class io.github.kdroidfilter.composemediaplayer.** { *; }
-keep class io.github.vinceglb.filekit.** { *; }

# ICU4J loads its data and implementation classes by name.
-keep class com.ibm.icu.** { *; }

# Kotzilla reads its generated configuration reflectively.
-keep class io.kotzilla.** { *; }

-dontwarn com.sun.jna.**
-dontwarn com.ibm.icu.**
-dontwarn io.ktor.**
-dontwarn org.slf4j.**

-printmapping build/proguard/mapping.txt
