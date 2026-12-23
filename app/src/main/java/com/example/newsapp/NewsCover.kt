package com.example.newsapp

/**
 * 新闻封面映射（B 模块）：按分类匹配本地矢量封面图，不联网。
 * 用户自己新增的新闻若分类未知，则按新闻 id 稳定映射到其中一张，保证一定有封面。
 */
object NewsCover {
    private val CATEGORY_COVERS = mapOf(
        "科技" to R.drawable.news_cover_tech,
        "校园" to R.drawable.news_cover_campus,
        "生活" to R.drawable.news_cover_life,
        "体育" to R.drawable.news_cover_sports,
        "财经" to R.drawable.news_cover_finance,
        "文化" to R.drawable.news_cover_culture
    )
    private val ALL_COVERS = intArrayOf(
        R.drawable.news_cover_tech,
        R.drawable.news_cover_campus,
        R.drawable.news_cover_life,
        R.drawable.news_cover_sports,
        R.drawable.news_cover_finance,
        R.drawable.news_cover_culture
    )

    fun forNews(category: String?, newsId: String): Int {
        if (!category.isNullOrBlank()) {
            CATEGORY_COVERS[category]?.let { return it }
        }
        val index = Math.floorMod(newsId.hashCode(), ALL_COVERS.size)
        return ALL_COVERS[index]
    }
}
