package com.lyang.savings.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.lyang.savings.data.local.dao.BankDao
import com.lyang.savings.data.local.entity.SavingAccount
import com.lyang.savings.data.local.entity.SavingAccountWithBank
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class SavingAccountRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val bankDao: BankDao
) {
    private val uidFlow: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun getAccountsCollection(uid: String) = 
        firestore.collection("users").document(uid).collection("saving_accounts")

    fun getAllAccounts(): Flow<List<SavingAccount>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            callbackFlow {
                val listener = getAccountsCollection(uid).orderBy("depositDate", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            android.util.Log.e("SavingAccountRepository", "Firestore error: ${error.message}")
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val accounts = snapshot.toObjects(SavingAccount::class.java)
                            trySend(accounts)
                        }
                    }
                awaitClose { listener.remove() }
            }
        }
    }

    fun getAllAccountsWithBank(): Flow<List<SavingAccountWithBank>> {
        val accountsFlow = getAllAccounts()
        val banksFlow = bankDao.getAllBanks()
        
        return combine(accountsFlow, banksFlow) { accounts, banks ->
            accounts.mapNotNull { account ->
                val bank = banks.find { it.id == account.bankId }
                if (bank != null) {
                    SavingAccountWithBank(account, bank)
                } else null
            }
        }
    }

    fun getAccountsByBank(bankId: Long): Flow<List<SavingAccount>> = uidFlow.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            callbackFlow {
                val listener = getAccountsCollection(uid).whereEqualTo("bankId", bankId)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            android.util.Log.e("SavingAccountRepository", "Firestore error: ${error.message}")
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val accounts = snapshot.toObjects(SavingAccount::class.java)
                            trySend(accounts)
                        }
                    }
                awaitClose { listener.remove() }
            }
        }
    }

    suspend fun getAccountById(id: String): SavingAccount? {
        if (id.isEmpty()) return null
        val uid = auth.currentUser?.uid ?: return null
        val doc = getAccountsCollection(uid).document(id).get().await()
        return doc.toObject(SavingAccount::class.java)
    }

    suspend fun insertAccount(account: SavingAccount) {
        val uid = auth.currentUser?.uid ?: return
        val collection = getAccountsCollection(uid)
        val docRef = if (account.id.isEmpty()) collection.document() else collection.document(account.id)
        val finalAccount = if (account.id.isEmpty()) account.copy(id = docRef.id) else account
        docRef.set(finalAccount).await()
    }

    suspend fun updateAccount(account: SavingAccount) {
        if (account.id.isEmpty()) return
        val uid = auth.currentUser?.uid ?: return
        getAccountsCollection(uid).document(account.id).set(account).await()
    }

    suspend fun deleteAccount(account: SavingAccount) {
        if (account.id.isEmpty()) return
        val uid = auth.currentUser?.uid ?: return
        getAccountsCollection(uid).document(account.id).delete().await()
    }
}
