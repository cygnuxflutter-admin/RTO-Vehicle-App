-keep class org.wysaid.nativePort.** { *; }
-keep class androidx.appcompat.widget.** { *; }
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_adManager.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_Model.**

-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_Activity.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_Adapter.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_DataBase.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_Extra.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_utils.**
-dontwarn com.vehicle.information.trending.rtoexam.rto.Task_interfaces.**
-dontwarn com.facebook.infer.annotation.**
-dontwarn com.google.firebase.messaging.**
-dontwarn org.conscrypt.**
-keep class com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager** { *; }
-keep class com.vehicle.information.trending.rtoexam.rto.Task_adManager.** { *; }

# Strip verbose/debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
