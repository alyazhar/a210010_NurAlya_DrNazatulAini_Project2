package com.example.a210010_nuralya_drnazatulaini_project2.model.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "poll_table")
data class PollEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val question: String,
    val option1: String,
    val option2: String,
    val option3: String,

    val vote1: Int = 0,
    val vote2: Int = 0,
    val vote3: Int = 0,

    val impactInfo: String,
    val userHasVoted: Boolean = false,

    // Voting deadline in milliseconds (epoch time). Null = no deadline.
    val deadlineMillis: Long? = null
)
