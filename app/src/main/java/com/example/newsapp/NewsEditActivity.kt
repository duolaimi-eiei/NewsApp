package com.example.newsapp

import android.os.Bundle
import android.app.AlertDialog
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.data.entity.News
import com.example.newsapp.viewmodel.NewsViewModel

/**
 * 新闻编辑页（B 模块，Kotlin）。
 * 无 newsId 参数为新增模式；有则为修改模式，可删除。
 */
class NewsEditActivity : AppCompatActivity() {

    private lateinit var newsViewModel: NewsViewModel
    private lateinit var etTitle: EditText
    private lateinit var etCategory: EditText
    private lateinit var etAuthor: EditText
    private lateinit var etContent: EditText
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button
    private lateinit var tvEditTitle: TextView

    private var editingNews: News? = null
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_edit)

        etTitle = findViewById(R.id.etEditTitle)
        etCategory = findViewById(R.id.etEditCategory)
        etAuthor = findViewById(R.id.etEditAuthor)
        etContent = findViewById(R.id.etEditContent)
        btnSave = findViewById(R.id.btnSave)
        btnDelete = findViewById(R.id.btnDelete)
        tvEditTitle = findViewById(R.id.tvEditTitle)

        newsViewModel = ViewModelProvider(this)[NewsViewModel::class.java]

        val newsId = intent.getStringExtra(NewsManageActivity.EXTRA_EDIT_NEWS_ID)
        if (newsId != null) {
            isEditMode = true
            tvEditTitle.text = "修改新闻"
            btnDelete.visibility = Button.VISIBLE
            newsViewModel.currentNews.observe(this) { news ->
                if (news != null && editingNews == null) {
                    editingNews = news
                    fillForm(news)
                }
            }
            newsViewModel.loadNewsById(newsId)
        } else {
            tvEditTitle.text = "新增新闻"
        }

        newsViewModel.operationResult.observe(this) { success ->
            if (success == true) {
                Toast.makeText(this, if (isEditMode) "修改成功" else "新增成功", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnSave.setOnClickListener { save() }
        btnDelete.setOnClickListener { delete() }
    }

    private fun fillForm(news: News) {
        etTitle.setText(news.title)
        etCategory.setText(news.category)
        etAuthor.setText(news.author)
        etContent.setText(news.content)
    }

    private fun collectForm(): News? {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show()
            return null
        }
        if (content.isEmpty()) {
            Toast.makeText(this, "请输入正文内容", Toast.LENGTH_SHORT).show()
            return null
        }
        val category = etCategory.text.toString().trim().ifBlank { "未分类" }
        val author = etAuthor.text.toString().trim().ifBlank { "未知来源" }
        return News(
            editingNews?.id ?: "",
            title,
            content,
            category,
            author,
            editingNews?.publishTime ?: System.currentTimeMillis(),
            editingNews?.imageUrl ?: ""
        )
    }

    private fun save() {
        val news = collectForm() ?: return
        if (isEditMode) newsViewModel.updateNews(news) else newsViewModel.insertNews(news)
    }

    private fun delete() {
        val news = editingNews ?: return
        AlertDialog.Builder(this)
            .setTitle("删除新闻")
            .setMessage("确定要删除《${news.title}》吗？相关收藏、点赞、笔记和浏览记录也会一并删除。")
            .setNegativeButton("取消", null)
            .setPositiveButton("删除") { _, _ -> newsViewModel.deleteNews(news) }
            .show()
    }
}
