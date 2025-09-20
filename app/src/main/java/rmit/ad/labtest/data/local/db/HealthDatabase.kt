package rmit.ad.labtest.data.local.db

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import rmit.ad.labtest.data.local.converter.Converters
import rmit.ad.labtest.data.local.dao.MetricDao
import rmit.ad.labtest.data.local.entity.MetricEntity

@Database(
    entities = [MetricEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun metricDao(): MetricDao
}
