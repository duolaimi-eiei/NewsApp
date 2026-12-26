package com.example.newsapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.data.entity.News
import com.example.newsapp.data.entity.NewsNote
import com.example.newsapp.data.entity.User
import com.example.newsapp.data.repository.InteractionRepository
import com.example.newsapp.viewmodel.FavoriteViewModel
import com.example.newsapp.viewmodel.InteractionViewModel
import com.example.newsapp.viewmodel.NewsViewModel
import com.example.newsapp.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 新闻详情页（B 模块，Kotlin）。
 * 收藏按钮通过 A 的 FavoriteViewModel 切换；点赞/笔记/浏览历史/分享为 B 模块本地功能。
 */
class NewsDetailActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var favoriteViewModel: FavoriteViewModel
    private lateinit var userViewModel: UserViewModel
    private lateinit var interactionViewModel: InteractionViewModel

    private lateinit var btnFavorite: Button
    private lateinit var btnLike: Button
    private lateinit var etNote: EditText
    private lateinit var notesContainer: LinearLayout
    private lateinit var tvNotesEmpty: TextView

    private var currentNews: News? = null
    private var currentUser: User? = null
    private var isFavorited = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_detail)

        val newsId = intent.getStringExtra(NewsListActivity.EXTRA_NEWS_ID)
        if (newsId.isNullOrBlank()) {
            Toast.makeText(this, "新闻不存在", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnFavorite = findViewById(R.id.btnFavorite)
        btnLike = findViewById(R.id.btnLike)
        etNote = findViewById(R.id.etNote)
        notesContainer = findViewById(R.id.notesContainer)
        tvNotesEmpty = findViewById(R.id.tvNotesEmpty)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]
        favoriteViewModel = ViewModelProvider(this)[FavoriteViewModel::class.java]
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]
        interactionViewModel = ViewModelProvider(this)[InteractionViewModel::class.java]

        currentUser = userViewModel.getCurrentUser()
        if (currentUser == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        val user = currentUser!!

        newsViewModel.currentNews.observe(this) { news ->
            if (news == null) return@observe
            currentNews = news
            bindNews(news)
            favoriteViewModel.checkFavorite(user.id, news.id)
            interactionViewModel.loadLikeState(news.id, user.id)
            interactionViewModel.loadNotes(news.id, user.id)
            interactionViewModel.recordView(news.id, user.id)
        }

        favoriteViewModel.favoriteStatus.observe(this) { status ->
            status?.let { updateFavoriteButton(it) }
        }
        favoriteViewModel.toggleResult.observe(this) { result ->
            if (result == null) return@observe
            updateFavoriteButton(result)
            Toast.makeText(this, if (result) "已收藏" else "已取消收藏", Toast.LENGTH_SHORT).show()
        }

        interactionViewModel.likeState.observe(this) { state ->
            state?.let { updateLikeButton(it) }
        }

        interactionViewModel.notes.observe(this) { list ->
            renderNotes(list ?: emptyList())
        }

        btnFavorite.setOnClickListener {
            val news = currentNews ?: return@setOnClickListener
            favoriteViewModel.toggleFavorite(user.id, news.id)
        }

        btnLike.setOnClickListener {
            val news = currentNews ?: return@setOnClickListener
            interactionViewModel.toggleLike(news.id, user.id)
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            val news = currentNews ?: return@setOnClickListener
            val shareText = "${news.title}\n\n${news.content}"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, news.title)
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            try {
                startActivity(Intent.createChooser(intent, "分享新闻"))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "当前设备没有可用的分享应用", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAddNote).setOnClickListener {
            val news = currentNews ?: return@setOnClickListener
            val text = etNote.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "请先写下笔记内容", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            interactionViewModel.addNote(news.id, user.id, text) {
                etNote.text.clear()
                Toast.makeText(this, "笔记已保存", Toast.LENGTH_SHORT).show()
            }
        }

        newsViewModel.loadNewsById(newsId)
    }

    private fun bindNews(news: News) {
        findViewById<ImageView>(R.id.ivDetailCover)
            .setImageResource(NewsCover.forNews(news.category, news.id))
        findViewById<TextView>(R.id.tvDetailCoverCategory).text = news.category.ifBlank { "未分类" }
        findViewById<TextView>(R.id.tvDetailTitle).text = news.title
        findViewById<TextView>(R.id.tvDetailAuthor).text = "来源：${news.author.ifBlank { "未知来源" }}"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        findViewById<TextView>(R.id.tvDetailDate).text = dateFormat.format(Date(news.publishTime))
        findViewById<TextView>(R.id.tvDetailContent).text = news.content
    }

    private fun updateFavoriteButton(favorited: Boolean) {
        isFavorited = favorited
        btnFavorite.text = if (favorited) "已收藏" else "收藏"
        btnFavorite.setBackgroundColor(
            resources.getColor(
                if (favorited) R.color.news_text_secondary else R.color.news_primary,
                theme
            )
        )
    }

    private fun updateLikeButton(state: InteractionRepository.LikeState) {
        btnLike.text = "♥ 点赞 ${state.count}"
        btnLike.setBackgroundColor(
            resources.getColor(
                if (state.isLiked) R.color.news_accent else R.color.news_primary,
                theme
            )
        )
        btnLike.setTextColor(
            resources.getColor(
                if (state.isLiked) R.color.news_text_primary else R.color.white,
                theme
            )
        )
    }

    private fun renderNotes(list: List<NewsNote>) {
        notesContainer.removeAllViews()
        tvNotesEmpty.visibility = if (list.isEmpty()) TextView.VISIBLE else TextView.GONE
        val news = currentNews ?: return
        val user = currentUser ?: return
        val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        for (note in list) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundResource(R.drawable.news_category_bg)
            }
            val tv = TextView(this).apply {
                text = "${note.content}\n${timeFormat.format(Date(note.createTime))}"
                textSize = 13f
                setTextColor(resources.getColor(R.color.news_text_primary, theme))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val btnDel = Button(this).apply {
                text = "删除"
                textSize = 11f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            btnDel.setOnClickListener { interactionViewModel.deleteNote(note, news.id, user.id) }
            row.addView(tv)
            row.addView(btnDel)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
            notesContainer.addView(row, lp)
        }
    }
}
