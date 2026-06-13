package com.example.a210010_nuralya_drnazatulaini_project2.model.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface  PollDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoll(poll: PollEntity)

    @Update
    suspend fun updatePoll(poll: PollEntity)

    @Query("SELECT * FROM poll_table")
    fun getAllPolls(): Flow<List<PollEntity>>

    @Query("SELECT COUNT(*) FROM poll_table")
    suspend fun getPollCount(): Int
}
