package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        TournamentEntity::class,
        RegistrationEntity::class,
        WalletTransactionEntity::class,
        VerifiedPaymentTokenEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class FlcoDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun registrationDao(): RegistrationDao
    abstract fun walletTransactionDao(): WalletTransactionDao
    abstract fun verifiedPaymentTokenDao(): VerifiedPaymentTokenDao

    companion object {
        @Volatile
        private var INSTANCE: FlcoDatabase? = null

        fun getInstance(context: Context): FlcoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlcoDatabase::class.java,
                    "flco_tournament.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
