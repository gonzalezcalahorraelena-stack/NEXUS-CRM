package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DealEntity
import com.example.data.model.DealStage
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {
    @Query("SELECT * FROM deals ORDER BY createdAt DESC")
    fun getAllDeals(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE stage = :stage ORDER BY value DESC")
    fun getDealsByStage(stage: DealStage): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getDealsForClient(clientId: Long): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE id = :id")
    suspend fun getDealById(id: Long): DealEntity?

    @Query("SELECT SUM(value) FROM deals WHERE stage != 'LOST'")
    fun getTotalPipelineValue(): Flow<Double?>

    @Query("SELECT SUM(value) FROM deals WHERE stage = 'WON'")
    fun getWonRevenue(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeal(deal: DealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(deals: List<DealEntity>)

    @Update
    suspend fun updateDeal(deal: DealEntity)

    @Query("UPDATE deals SET stage = :stage, winProbabilityPercent = :probability WHERE id = :id")
    suspend fun updateDealStage(id: Long, stage: DealStage, probability: Int)

    @Delete
    suspend fun deleteDeal(deal: DealEntity)

    @Query("SELECT COUNT(*) FROM deals")
    suspend fun getDealCount(): Int
}
