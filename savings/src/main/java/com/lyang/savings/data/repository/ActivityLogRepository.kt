package com.lyang.savings.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.lyang.savings.data.local.entity.ActivityLog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class ActivityLogRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val uidFlow: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun getLogsCollection(uid: String): com.google.firebase.firestore.CollectionReference {
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR).toString()
        return firestore.collection("users").document(uid)
            .collection("years").document(year)
            .collection("activity_logs")
    }

    private fun getLegacyLogsCollection(uid: String) = 
        firestore.collection("users").document(uid).collection("activity_logs")

    fun getRecentLogs(limit: Int = 20): Flow<List<ActivityLog>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            callbackFlow {
                val currentYearLogs = mutableListOf<ActivityLog>()
                val legacyLogs = mutableListOf<ActivityLog>()

                fun emitCombined() {
                    val combined = (currentYearLogs + legacyLogs)
                        .sortedByDescending { it.timestamp }
                        .take(limit)
                    trySend(combined)
                }

                val yearListener = getLogsCollection(uid)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(limit.toLong())
                    .addSnapshotListener { snapshot, error ->
                        if (error == null && snapshot != null) {
                            currentYearLogs.clear()
                            currentYearLogs.addAll(snapshot.toObjects(ActivityLog::class.java))
                            emitCombined()
                        }
                    }

                val legacyListener = getLegacyLogsCollection(uid)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(limit.toLong())
                    .addSnapshotListener { snapshot, error ->
                        if (error == null && snapshot != null) {
                            legacyLogs.clear()
                            legacyLogs.addAll(snapshot.toObjects(ActivityLog::class.java))
                            emitCombined()
                        }
                    }

                awaitClose {
                    yearListener.remove()
                    legacyListener.remove()
                }
            }
        }
    }
    
    suspend fun logActivity(log: ActivityLog) {
        val uid = auth.currentUser?.uid ?: return
        val collection = getLogsCollection(uid)
        val docRef = collection.document()
        docRef.set(log.copy(id = docRef.id)).await()
    }
}
