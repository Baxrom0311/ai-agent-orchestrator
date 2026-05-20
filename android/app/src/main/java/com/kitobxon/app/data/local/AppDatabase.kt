package com.kitobxon.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

/**
 * Local Room cache. Currently used to back the home screen book list when the
 * device is offline or the API call fails. Kept intentionally small — only the
 * fields the UI actually renders are stored, and the cache is refreshed on
 * every successful network response.
 */
@Entity(tableName = "books")
data class CachedBook(
    @PrimaryKey val id: Long,
    val title: String,
    val author: String,
    val description: String?,
    val coverUrl: String?,
    val filePath: String?,
    val fileType: String?,
    val totalPages: Int?,
    val categoryId: Long?,
    val categoryName: String?,
    val tags: List<String>,
    @ColumnInfo(name = "cached_at") val cachedAt: Long,
)

class StringListConverter {
    @TypeConverter
    fun fromList(value: List<String>?): String =
        value.orEmpty().joinToString(separator = "\u0001")

    @TypeConverter
    fun toList(raw: String?): List<String> =
        if (raw.isNullOrEmpty()) emptyList() else raw.split('\u0001')
}

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(books: List<CachedBook>)

    /**
     * Search-and-filter compatible with [BookApi.list]. NULL parameters mean
     * "no filter". Search is case-insensitive on title or author.
     */
    @Query(
        """
        SELECT * FROM books
         WHERE (:categoryId IS NULL OR categoryId = :categoryId)
           AND (:search IS NULL
                OR title LIKE '%' || :search || '%' COLLATE NOCASE
                OR author LIKE '%' || :search || '%' COLLATE NOCASE)
         ORDER BY cached_at DESC
         LIMIT :limit OFFSET :skip
        """
    )
    suspend fun list(skip: Int, limit: Int, search: String?, categoryId: Long?): List<CachedBook>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun get(id: Long): CachedBook?

    @Query("DELETE FROM books")
    suspend fun clear()
}

@Database(entities = [CachedBook::class], version = 1, exportSchema = false)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}
