package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BareActEntity::class,
        ActSectionEntity::class,
        StudyBookEntity::class,
        PyqPaperEntity::class,
        PyqQuestionEntity::class,
        CurrentAffairEntity::class,
        LectureEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NyayaDatabase : RoomDatabase() {
    abstract fun nyayaDao(): NyayaDao

    companion object {
        @Volatile
        private var INSTANCE: NyayaDatabase? = null

        fun getInstance(context: Context): NyayaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NyayaDatabase::class.java,
                    "nyaya_prep_offline.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class OfflineLibraryRepository(private val dao: NyayaDao) {
    val bareActs = dao.observeBareActs()
    val allSections = dao.observeAllSections()
    val books = dao.observeBooks()
    val pyqPapers = dao.observePyqPapers()
    val currentAffairs = dao.observeCurrentAffairs()
    val lectures = dao.observeLectures()

    fun observeSectionsForAct(actId: String) = dao.observeSectionsForAct(actId)
    fun searchSections(query: String) = dao.searchSections(query)
    suspend fun getBareActById(actId: String) = dao.getBareActById(actId)
    suspend fun getQuestionsForPaper(paperId: String) = dao.getQuestionsForPaper(paperId)

    suspend fun ensureSeeded() {
        if (dao.countBareActs() == 0) {
            dao.insertBareActs(NyayaSeedDataLibrary.bareActs)
            dao.insertSections(NyayaSeedDataLibrary.sections)
            dao.insertBooks(NyayaSeedDataLibrary.books)
            dao.insertPyqPapers(NyayaSeedDataPractice.pyqPapers)
            dao.insertPyqQuestions(NyayaSeedDataPractice.pyqQuestions)
            dao.insertCurrentAffairs(NyayaSeedDataPractice.currentAffairs)
            dao.insertLectures(NyayaSeedDataPractice.lectures)
        }
    }
}
