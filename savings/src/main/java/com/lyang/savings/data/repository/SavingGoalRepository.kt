package com.lyang.savings.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.lyang.savings.data.local.entity.SavingGoal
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
class SavingGoalRepository @Inject constructor(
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

    private fun getGoalsCollection(uid: String) = 
        firestore.collection("users").document(uid).collection("saving_goals")

    fun getAllGoals(): Flow<List<SavingGoal>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            callbackFlow {
                val listener = getGoalsCollection(uid).orderBy("createdAt", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            android.util.Log.e("SavingGoalRepository", "Firestore error: ${error.message}")
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val goals = snapshot.toObjects(SavingGoal::class.java)
                            trySend(goals)
                        }
                    }
                awaitClose { listener.remove() }
            }
        }
    }
    
    suspend fun insertGoal(goal: SavingGoal) {
        val uid = auth.currentUser?.uid ?: return
        val collection = getGoalsCollection(uid)
        val docRef = if (goal.id.isEmpty()) collection.document() else collection.document(goal.id)
        val finalGoal = if (goal.id.isEmpty()) goal.copy(id = docRef.id) else goal
        docRef.set(finalGoal).await()
    }
    
    suspend fun deleteGoal(goal: SavingGoal) {
        if (goal.id.isEmpty()) return
        val uid = auth.currentUser?.uid ?: return
        getGoalsCollection(uid).document(goal.id).delete().await()
    }
}
