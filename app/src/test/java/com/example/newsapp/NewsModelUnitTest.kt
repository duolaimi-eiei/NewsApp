package com.example.newsapp

import com.example.newsapp.data.entity.News
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 新闻模块本地单元测试（B 模块）。
 * 验证 News 实体字段赋值与构造的正确性（纯 JVM，无需 Android 环境）。
 */
class NewsModelUnitTest {

    @Test
    fun news_constructor_keepsAllFields() {
        val news = News("id-1", "标题", "正文", "科技", "作者", 1000L, "url")
        assertEquals("id-1", news.id)
        assertEquals("标题", news.title)
        assertEquals("正文", news.content)
        assertEquals("科技", news.category)
        assertEquals("作者", news.author)
        assertEquals(1000L, news.publishTime)
        assertEquals("url", news.imageUrl)
    }

    @Test
    fun news_publishTime_ordering() {
        val older = News("a", "", "", "", "", 100L, "")
        val newer = News("b", "", "", "", "", 200L, "")
        assertTrue(newer.publishTime > older.publishTime)
    }
}
