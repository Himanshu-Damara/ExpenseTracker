# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }

# DataStore
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep domain models (used in Room queries)
-keep class com.himanshu.expensetracker.domain.model.** { *; }
-keep class com.himanshu.expensetracker.data.local.entity.** { *; }
-keep class com.himanshu.expensetracker.data.local.dao.** { *; }

# Prevent stripping of enum classes
-keepclassmembers enum * { *; }
