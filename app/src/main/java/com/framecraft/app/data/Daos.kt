package com.framecraft.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers")
    suspend fun getAll(): List<CustomerEntity>

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(entity: CustomerEntity): Long

    @Delete
    suspend fun delete(entity: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects")
    suspend fun getAll(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: Long): ProjectEntity?

    @Upsert
    suspend fun upsert(entity: ProjectEntity): Long

    @Delete
    suspend fun delete(entity: ProjectEntity)

    @Query("DELETE FROM projects")
    suspend fun deleteAll()
}

@Dao
interface DesignDao {
    @Query("SELECT * FROM designs ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<WindowDesignEntity>>

    @Query("SELECT * FROM designs WHERE projectId = :projectId ORDER BY id ASC")
    fun observeForProject(projectId: Long): Flow<List<WindowDesignEntity>>

    @Query("SELECT * FROM designs")
    suspend fun getAll(): List<WindowDesignEntity>

    @Query("SELECT * FROM designs WHERE projectId = :projectId ORDER BY id ASC")
    suspend fun getForProject(projectId: Long): List<WindowDesignEntity>

    @Upsert
    suspend fun upsert(entity: WindowDesignEntity): Long

    @Delete
    suspend fun delete(entity: WindowDesignEntity)

    @Query("DELETE FROM designs")
    suspend fun deleteAll()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM key_value_settings WHERE key = :key")
    fun observe(key: String): Flow<KeyValueEntity?>

    @Query("SELECT * FROM key_value_settings WHERE key = :key")
    suspend fun get(key: String): KeyValueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entity: KeyValueEntity)
}
