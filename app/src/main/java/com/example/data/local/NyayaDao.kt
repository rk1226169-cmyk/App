package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NyayaDao {
    @Query("SELECT * FROM bare_acts ORDER BY category ASC, shortTitle ASC")
    fun observeBareActs(): Flow<List<BareActEntity>>

    @Query("SELECT * FROM bare_acts WHERE id = :actId")
    suspend fun getBareActById(actId: String): BareActEntity?

    @Query("SELECT * FROM act_sections WHERE actId = :actId ORDER BY sortOrder ASC")
    fun observeSectionsForAct(actId: String): Flow<List<ActSectionEntity>>

    @Query("SELECT * FROM act_sections WHERE title LIKE '%' || :query || '%' OR numberLabel LIKE '%' || :query || '%' OR bareText LIKE '%' || :query || '%' OR landmarkCases LIKE '%' || :query || '%' ORDER BY actId ASC, sortOrder ASC")
    fun searchSections(query: String): Flow<List<ActSectionEntity>>

    @Query("SELECT * FROM act_sections ORDER BY actId ASC, sortOrder ASC")
    fun observeAllSections(): Flow<List<ActSectionEntity>>

    @Query("SELECT * FROM study_books ORDER BY subject ASC, title ASC")
    fun observeBooks(): Flow<List<StudyBookEntity>>

    @Query("SELECT * FROM pyq_papers ORDER BY year DESC, title ASC")
    fun observePyqPapers(): Flow<List<PyqPaperEntity>>

    @Query("SELECT * FROM pyq_questions WHERE paperId = :paperId ORDER BY sortOrder ASC")
    suspend fun getQuestionsForPaper(paperId: String): List<PyqQuestionEntity>

    @Query("SELECT * FROM current_affairs ORDER BY sortOrder ASC")
    fun observeCurrentAffairs(): Flow<List<CurrentAffairEntity>>

    @Query("SELECT * FROM video_lectures ORDER BY sortOrder ASC")
    fun observeLectures(): Flow<List<LectureEntity>>

    @Query("SELECT COUNT(*) FROM bare_acts")
    suspend fun countBareActs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBareActs(items: List<BareActEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSections(items: List<ActSectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(items: List<StudyBookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqPapers(items: List<PyqPaperEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqQuestions(items: List<PyqQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrentAffairs(items: List<CurrentAffairEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLectures(items: List<LectureEntity>)
}
