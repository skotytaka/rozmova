# kotlinx.serialization ships its own consumer rules; keep only what reflection needs here.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

# Strip verbose logging from release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
