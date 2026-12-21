package com.example.newsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.R

/**
 * 新闻分类筛选适配器（B 模块）。
 * 单选：当前选中的分类高亮，点击后回调 [onCategorySelected]。
 */
class CategoryAdapter(
    private val onCategorySelected: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    private val items = mutableListOf<String>()
    private var selectedIndex = 0

    /** 传入分类列表，列表首项固定为“全部” */
    fun submitList(categories: List<String>) {
        items.clear()
        items.add("全部")
        items.addAll(categories.filter { it.isNotBlank() })
        selectedIndex = 0
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.tvCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.text.text = items[position]
        holder.text.isSelected = position == selectedIndex
        holder.itemView.setOnClickListener {
            val previous = selectedIndex
            selectedIndex = position
            notifyItemChanged(previous)
            notifyItemChanged(position)
            onCategorySelected(items[position])
        }
    }

    override fun getItemCount(): Int = items.size
}
