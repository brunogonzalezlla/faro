# Keep JNI callback interface (called from native code)
-keep class io.github.brunogonzalezlla.faro.bridge.RaopCallbackHandler { *; }
-keep class * implements io.github.brunogonzalezlla.faro.bridge.RaopCallbackHandler { *; }
-keep class io.github.brunogonzalezlla.faro.bridge.LogListener { *; }
-keep class * implements io.github.brunogonzalezlla.faro.bridge.LogListener { *; }

# Keep NativeBridge native methods
-keep class io.github.brunogonzalezlla.faro.bridge.NativeBridge { *; }

# Release builds drop verbose and debug logging
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
