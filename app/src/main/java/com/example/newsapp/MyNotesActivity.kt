package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.adapter.NoteAdapter
import com.example.newsapp.viewmodel.InteractionViewModel
import com.example.newsapp.viewmodel.UserViewModel

/**
 * 我的笔记页（B 模块）：按时间倒序展示用户写过的全部笔记，点击跳转对应新闻详情。
 */
class MyNotesActivity : AppCompatActivity() {

    private lateinit var interactionViewModel: InteractionViewModel
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var tvEmpty: TextView
    private var userId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_notes)

        val userViewModel = ViewModelProvider(this)[UserViewModel::class.java]
        val user = userViewModel.getCurrentUser()
        if (user == null) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        userId = user.id

        tvEmpty = findViewById(R.id.tvNotesEmpty)
        val recycler = findViewById<RecyclerView>(R.id.recyclerNotes)

        interactionViewModel = ViewModelProvider(this)[InteractionViewModel::class.java]
        noteAdapter = NoteAdapter { newsId ->
            val intent = Intent(this, NewsDetailActivity::class.java)
            intent.putExtra(NewsListActivity.EXTRA_NEWS_ID, newsId)
            startActivity(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = noteAdapter

        interactionViewModel.allNotes.observe(this) { list ->
            noteAdapter.submitList(list ?: emptyList())
            tvEmpty.visibility = if (list.isNullOrEmpty()) TextView.VISIBLE else TextView.GONE
        }

        interactionViewModel.loadAllNotes(userId)
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) interactionViewModel.loadAllNotes(userId)
    }
}
