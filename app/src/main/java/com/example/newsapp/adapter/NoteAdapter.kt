package com.example.newsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.R
import com.example.newsapp.data.entity.NewsNote
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 我的笔记适配器（B 模块）：展示笔记内容、关联新闻标题与时间，点击跳转对应新闻。
 */
class NoteAdapter(
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<NoteAdapter.ViewHolder>() {

    private val items = mutableListOf<Pair<NewsNote, String>>()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    fun submitList(list: List<Pair<NewsNote, String>>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val newsTitle: TextView? = view.findViewById(R.id.tvNoteNewsTitle)
        val content: TextView = view.findViewById(R.id.tvNoteContent)
        val time: TextView = view.findViewById(R.id.tvNoteTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (note, title) = items[position]
        holder.newsTitle?.text = title
        holder.content.text = note.content
        holder.time.text = dateFormat.format(Date(note.createTime))
        holder.itemView.setOnClickListener { onItemClick(note.newsId) }
    }

    override fun getItemCount(): Int = items.size
}
