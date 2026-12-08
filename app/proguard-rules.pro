-keepattributes *Annotation*

-keep @interface dev.danielc.fudge.CalledFromNative

-keep @dev.danielc.fudge.CalledFromNative class * { *; }

-keepclasseswithmembers class * {
    @dev.danielc.fudge.CalledFromNative <methods>;
}

-keepclasseswithmembers class * {
    @dev.danielc.fudge.CalledFromNative <fields>;
}

-keepclasseswithmembers class * {
    @dev.danielc.fudge.CalledFromNative <init>(...);
}

-keep class androidx.tracing.Trace { *; }
-keep class kotlin.LazyKt { *; }
#-keep class dev.danielc.fudge.Runtime { *; }
#-keep class dev.danielc.fudge.MainActivityKt {
#    *** startModule(...);
#}
#-keep class dev.danielc.fudge.ModuleInstance {
#    *** isConnected();
#    getCurrentScreen();
#}