package rmit.ad.labtest.data.local.converter

import androidx.room.TypeConverter
import rmit.ad.labtest.domain.model.MetricType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {

    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? {
        return dateTime?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }

    @TypeConverter
    fun toLocalDateTime(dateTimeString: String?): LocalDateTime? {
        return dateTimeString?.let {
            LocalDateTime.parse(it, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        }
    }

    @TypeConverter
    fun fromMetricType(metricType: MetricType): String {
        return metricType.name
    }

    @TypeConverter
    fun toMetricType(metricTypeString: String): MetricType {
        return MetricType.valueOf(metricTypeString)
    }
}
