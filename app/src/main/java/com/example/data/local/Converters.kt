package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.BacklogStatus
import com.example.data.model.LibraryStatus

class Converters {
    @TypeConverter
    fun fromLibraryStatus(status: LibraryStatus?): String? = status?.name

    @TypeConverter
    fun toLibraryStatus(value: String?): LibraryStatus? =
        value?.let { runCatching { LibraryStatus.valueOf(it) }.getOrDefault(LibraryStatus.FAVORITE) }

    @TypeConverter
    fun fromBacklogStatus(status: BacklogStatus?): String? = status?.name

    @TypeConverter
    fun toBacklogStatus(value: String?): BacklogStatus? =
        value?.let { runCatching { BacklogStatus.valueOf(it) }.getOrDefault(BacklogStatus.NEXT_UP) }
}
