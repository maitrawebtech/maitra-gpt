package com.maitra.maitragpt.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [ChatMessage::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MaitraDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
}
