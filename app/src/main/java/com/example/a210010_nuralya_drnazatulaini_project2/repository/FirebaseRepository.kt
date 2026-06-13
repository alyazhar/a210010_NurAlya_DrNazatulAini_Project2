package com.example.a210010_nuralya_drnazatulaini_project2.repository

import com.example.a210010_nuralya_drnazatulaini_project2.model.database.PollEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    // Get Firestore instance
    private val db = FirebaseFirestore.getInstance()

    // Collection name in Firestore
    private val pollsCollection = db.collection("community_polls")

    // Upload a poll to Firestore cloud
    suspend fun syncPollToCloud(poll: PollEntity): Boolean {
        return try {
            val pollData = hashMapOf(
                "id" to poll.id,
                "question" to poll.question,
                "option1" to poll.option1,
                "option2" to poll.option2,
                "option3" to poll.option3,
                "vote1" to poll.vote1,
                "vote2" to poll.vote2,
                "vote3" to poll.vote3,
                "impactInfo" to poll.impactInfo,
                "syncedAt" to System.currentTimeMillis()
            )
            pollsCollection.document("poll_${poll.id}").set(pollData).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Fetch community polls from Firestore
    suspend fun getCommunityPolls(): List<Map<String, Any>> {
        return try {
            val snapshot = pollsCollection.get().await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
