package com.example.data.database

import androidx.room.*

@Dao
interface MetadataDao {
    @Query("SELECT value FROM metadata WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetadata(metadata: MetadataEntity)
}
