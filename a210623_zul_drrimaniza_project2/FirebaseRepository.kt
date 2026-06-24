package com.example.a210623_zul_drrimaniza_project2

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// ── Data model for a community post ─────────────────────
data class CommunityPost(
    val userName: String = "",
    val task: String = "",
    val emoji: String = "",
    val date: String = "",
    val photoPath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class FirebaseRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collectionName = "community_validations"

    // Push a validated reminder to Firestore - called when user taps "Validate"
    suspend fun pushValidatedProof(post: CommunityPost): Boolean {
        return try {
            db.collection(collectionName)
                .add(post)
                .await()
            true
        } catch (e: Exception) {
            // Network error, Firebase not configured, etc - fail gracefully
            false
        }
    }

    // Fetch all community posts for CommunityBoard screen
    suspend fun getCommunityPosts(): List<CommunityPost> {
        return try {
            val snapshot = db.collection(collectionName)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(CommunityPost::class.java)
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
