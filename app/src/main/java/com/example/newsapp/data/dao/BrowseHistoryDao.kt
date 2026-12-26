package com.example.newsapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.newsapp.data.entity.BrowseHistory

@Dao
interface BrowseHistoryDao {
    @Insert
    fun insertHistory(history: BrowseHistory)

    @Query(
        "SELECT * FROM browse_history WHERE userId = :userId AND id IN " +
            "(SELECT MAX(id) FROM browse_history WHERE userId = :userId GROUP BY newsId) " +
            "ORDER BY viewTime DESC LIMIT :limit"
    )
    fun getRecentByUser(userId: Int, limit: Int): List<BrowseHistory>

    @Query("SELECT COUNT(DISTINCT newsId) FROM browse_history WHERE userId = :userId")
    fun countDistinctByUser(userId: Int): Int

    @Query("DELETE FROM browse_history WHERE userId = :userId")
    fun clearByUser(userId: Int)

    /** 删除新闻时清理对应浏览记录 */
    @Query("DELETE FROM browse_history WHERE newsId = :newsId")
    fun deleteByNewsId(newsId: String)
}
