package `in`.wizhy.wizhabit.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import `in`.wizhy.wizhabit.core.database.entity.XPTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface XpTransactionDao {
    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions WHERE date = :date")
    fun observeXpForDate(date: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_transactions")
    fun observeTotalXp(): Flow<Int>

    @Query("SELECT * FROM xp_transactions ORDER BY createdAtEpochMs DESC LIMIT :limit")
    fun observeRecentTransactions(limit: Int = 25): Flow<List<XPTransactionEntity>>

    @Query("SELECT * FROM xp_transactions WHERE referenceKey = :referenceKey LIMIT 1")
    suspend fun getByReferenceKey(referenceKey: String): XPTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(transaction: XPTransactionEntity): Long

    @Query("DELETE FROM xp_transactions WHERE referenceKey = :referenceKey")
    suspend fun deleteByReferenceKey(referenceKey: String)
}
