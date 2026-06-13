package com.example.a210010_nuralya_drnazatulaini_project2.repository

import com.example.a210010_nuralya_drnazatulaini_project2.model.database.PollDao
import com.example.a210010_nuralya_drnazatulaini_project2.model.database.PollEntity
import kotlinx.coroutines.flow.Flow

class PollRepository(private val dao: PollDao) {

    val allPolls: Flow<List<PollEntity>> = dao.getAllPolls()

    suspend fun insertPoll(poll: PollEntity) = dao.insertPoll(poll)

    suspend fun updatePoll(poll: PollEntity) = dao.updatePoll(poll)
}