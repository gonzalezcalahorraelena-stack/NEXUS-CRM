package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CommercialDocEntity
import com.example.data.model.DocType
import kotlinx.coroutines.flow.Flow

@Dao
interface CommercialDocDao {
    @Query("SELECT * FROM commercial_docs ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<CommercialDocEntity>>

    @Query("SELECT * FROM commercial_docs WHERE docType = :type ORDER BY createdAt DESC")
    fun getDocumentsByType(type: DocType): Flow<List<CommercialDocEntity>>

    @Query("SELECT * FROM commercial_docs WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getDocumentsForClient(clientId: Long): Flow<List<CommercialDocEntity>>

    @Query("SELECT * FROM commercial_docs WHERE id = :id")
    suspend fun getDocumentById(id: Long): CommercialDocEntity?

    @Query("SELECT * FROM commercial_docs WHERE isCotejoVerified = 0")
    fun getPendingCotejoDocuments(): Flow<List<CommercialDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: CommercialDocEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(docs: List<CommercialDocEntity>)

    @Update
    suspend fun updateDocument(doc: CommercialDocEntity)

    @Query("UPDATE commercial_docs SET isCotejoVerified = :verified, cotejoNotes = :notes WHERE id = :id")
    suspend fun updateCotejoStatus(id: Long, verified: Boolean, notes: String)

    @Delete
    suspend fun deleteDocument(doc: CommercialDocEntity)

    @Query("SELECT COUNT(*) FROM commercial_docs")
    suspend fun getDocCount(): Int
}
