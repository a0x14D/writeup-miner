package com.writeup.miner.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.writeup.miner.data.local.dao.ArticleDao
import com.writeup.miner.data.local.entity.ArticleEntity

@Database(
    entities = [ArticleEntity::class],
    version = 2,
    exportSchema = false
)
abstract class WriteupDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao

    companion object {
        const val DATABASE_NAME = "writeup_miner.db"
    }
}
