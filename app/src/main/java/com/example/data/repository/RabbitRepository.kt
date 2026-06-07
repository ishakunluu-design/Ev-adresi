package com.example.data.repository

import com.example.data.database.PersonDao
import com.example.data.database.MetadataDao
import com.example.data.database.PersonEntity
import com.example.data.database.MetadataEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class RabbitRepository(
    private val personDao: PersonDao,
    private val metadataDao: MetadataDao
) {
    fun getPersons(period: String): Flow<List<PersonEntity>> {
        return personDao.getPersonsByPeriod(period)
    }

    suspend fun addPerson(name: String, period: String) {
        val newPerson = PersonEntity(
            name = name.trim(),
            count = 0,
            period = period
        )
        personDao.insertPerson(newPerson)
    }

    suspend fun updateCount(person: PersonEntity, newCount: Int) {
        // Enforce counts >= 0
        val sanitizedCount = if (newCount < 0) 0 else newCount
        personDao.updatePerson(person.copy(count = sanitizedCount))
    }

    suspend fun deletePerson(person: PersonEntity) {
        personDao.deletePerson(person)
    }

    suspend fun clearPeriod(period: String) {
        personDao.clearPeriod(period)
    }

    suspend fun checkAndResetNewYear(): Boolean {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val lastCheckedYearStr = metadataDao.getValue("last_checked_year")
        
        if (lastCheckedYearStr == null) {
            // First time running, save current year
            metadataDao.insertMetadata(MetadataEntity("last_checked_year", currentYear.toString()))
            return false
        }
        
        val lastCheckedYear = lastCheckedYearStr.toIntOrNull() ?: currentYear
        if (currentYear > lastCheckedYear) {
            // It's a new year! Wiping all data as requested.
            personDao.clearAll()
            // Save current year as the last checked year
            metadataDao.insertMetadata(MetadataEntity("last_checked_year", currentYear.toString()))
            return true // Reset occurred
        }
        return false
    }

    suspend fun forceNewYearReset() {
        personDao.clearAll()
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        metadataDao.insertMetadata(MetadataEntity("last_checked_year", currentYear.toString()))
    }
}
