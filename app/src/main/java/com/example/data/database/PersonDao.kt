package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM persons WHERE period = :period ORDER BY name ASC")
    fun getPersonsByPeriod(period: String): Flow<List<PersonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonEntity)

    @Update
    suspend fun updatePerson(person: PersonEntity)

    @Delete
    suspend fun deletePerson(person: PersonEntity)

    @Query("DELETE FROM persons WHERE period = :period")
    suspend fun clearPeriod(period: String)

    @Query("DELETE FROM persons")
    suspend fun clearAll()

    @Query("UPDATE persons SET count = 0")
    suspend fun resetAllCounts()
}
