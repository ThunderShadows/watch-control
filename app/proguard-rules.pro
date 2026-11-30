# R8/minify is off (see app/build.gradle.kts). These rules are ready if it is
# turned on later: keep Room and GATT entry points.
-keep class com.watchcoach.app.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class com.watchcoach.app.ble.gloryfit.GloryFitClient { *; }
-keepclassmembers class * extends android.bluetooth.BluetoothGattCallback { *; }
