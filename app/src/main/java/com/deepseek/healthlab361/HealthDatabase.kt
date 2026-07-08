package com.deepseek.healthlab361

import android.content.Context
import androidx.room.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM hydration_logs WHERE date >= :startOfDay")
    fun getHydrationLogsForDay(startOfDay: Long): Flow<List<HydrationLog>>

    @Insert
    suspend fun insertHydrationLog(log: HydrationLog)

    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfile)
}

@Database(entities = [HydrationLog::class, UserProfile::class], version = 1, exportSchema = false)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: HealthDatabase? = null

        fun getDatabase(context: Context): HealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    "health_lab_361_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Composable
fun DatabaseStatusCard(modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(8.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Database Status", style = MaterialTheme.typography.titleMedium)
            Text("Name: health_lab_361_db")
            Text("Version: 1")
            Text("Tables: hydration_logs, user_profile")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DatabaseStatusPreview() {
    HealthLab361Theme {
        DatabaseStatusCard()
    }
}
