package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY sequenceNumber ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE sequenceNumber = :sequenceNumber LIMIT 1")
    suspend fun getUserBySequenceNumber(sequenceNumber: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(TRIM(ffUid)) = LOWER(TRIM(:ffUid)) LIMIT 1")
    suspend fun getUserByFfUid(ffUid: String): UserEntity?

    @Query("SELECT MAX(sequenceNumber) FROM users")
    fun observeMaxSequenceNumber(): Flow<Long?>

    @Query("SELECT MAX(sequenceNumber) FROM users")
    suspend fun getMaxSequenceNumber(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY CASE status WHEN 'LIVE' THEN 0 WHEN 'UPCOMING' THEN 1 ELSE 2 END, createdAt DESC")
    fun observeAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun countTournaments(): Int

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Long): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tournaments: List<TournamentEntity>)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Delete
    suspend fun deleteTournament(tournament: TournamentEntity)
}

@Dao
interface RegistrationDao {
    @Query("SELECT * FROM registrations ORDER BY slotNumber ASC")
    fun observeAllRegistrations(): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserRegistrations(userId: String): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId AND userId = :userId LIMIT 1")
    suspend fun getUserRegistration(tournamentId: Long, userId: String): RegistrationEntity?

    @Query("SELECT COUNT(*) FROM registrations WHERE tournamentId = :tournamentId")
    suspend fun countForTournament(tournamentId: Long): Int

    @Query("SELECT * FROM registrations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RegistrationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRegistration(registration: RegistrationEntity): Long

    @Update
    suspend fun updateRegistration(registration: RegistrationEntity)
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM wallet_transactions ORDER BY CASE status WHEN 'PENDING' THEN 0 ELSE 1 END, createdAt DESC")
    fun observeAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserTransactions(userId: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WalletTransactionEntity?

    @Query("SELECT * FROM wallet_transactions WHERE type = 'DEPOSIT' AND method = :method AND referenceCode = :trxId AND status = :status LIMIT 1")
    suspend fun findDepositByMethodTrxStatus(method: String, trxId: String, status: String): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity): Long

    @Update
    suspend fun updateTransaction(tx: WalletTransactionEntity)
}

@Dao
interface VerifiedPaymentTokenDao {
    @Query("SELECT * FROM verified_payment_tokens ORDER BY isClaimed ASC, createdAt DESC")
    fun observeAllTokens(): Flow<List<VerifiedPaymentTokenEntity>>

    @Query("SELECT * FROM verified_payment_tokens WHERE method = :method AND trxId = :trxId LIMIT 1")
    suspend fun getByMethodAndTrxId(method: String, trxId: String): VerifiedPaymentTokenEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertToken(token: VerifiedPaymentTokenEntity): Long

    @Update
    suspend fun updateToken(token: VerifiedPaymentTokenEntity)

    @Delete
    suspend fun deleteToken(token: VerifiedPaymentTokenEntity)
}
