package com.example.newsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.NewsCover
import com.example.newsapp.R
import com.example.newsapp.data.entity.News
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 新闻列表适配器（B 模块）。
 * 点击条目回调 [onItemClick]，由页面决定跳转详情；封面按分类匹配本地矢量图。
 */
class NewsAdapter(
    private val onItemClick: (News) -> Unit
) : RecyclerView.Adapter<NewsAdapter.ViewHolder>() {

    private val items = mutableListOf<News>()
    private val dateFormat = SimpleDateFormat("MM-dd", Locale.getDefault())

    fun submitList(list: List<News>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.ivNewsCover)
        val coverCategory: TextView = view.findViewById(R.id.tvNewsCategory)
        val title: TextView = view.findViewById(R.id.tvNewsTitle)
        val summary: TextView = view.findViewById(R.id.tvNewsSummary)
        val author: TextView = view.findViewById(R.id.tvNewsAuthor)
        val date: TextView = view.findViewById(R.id.tvNewsDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val news = items[position]
        holder.cover.setImageResource(NewsCover.forNews(news.category, news.id))
        val category = news.category.ifBlank { "未分类" }
        holder.coverCategory.text = category
        holder.title.text = news.title
        holder.summary.text = news.content
        holder.author.text = news.author.ifBlank { "未知来源" }
        holder.date.text = dateFormat.format(Date(news.publishTime))
        holder.itemView.setOnClickListener { onItemClick(news) }
    }

    override fun getItemCount(): Int = items.size
}
