package com.example.tiendaderopa.data.local.dao

import androidx.room.*
import com.example.tiendaderopa.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE rut = :rut")
    suspend fun getUserByRut(rut: String): User?

    @Query("SELECT * FROM users WHERE rut = :rut AND password = :password")
    suspend fun login(rut: String, password: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Update
    suspend fun update(user: User)

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
}
