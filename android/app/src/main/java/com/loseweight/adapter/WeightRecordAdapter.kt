package com.loseweight.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.loseweight.R
import com.loseweight.model.WeightRecord
import java.text.SimpleDateFormat
import java.util.*

class WeightRecordAdapter : ListAdapter<WeightRecord, WeightRecordAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weight_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvWeight: TextView = itemView.findViewById(R.id.tvWeight)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)

        fun bind(record: WeightRecord) {
            tvWeight.text = "${record.weight} kg"
            
            // 格式化日期
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                val date = inputFormat.parse(record.recordedAt)
                tvDate.text = date?.let { outputFormat.format(it) } ?: record.recordedAt
            } catch (e: Exception) {
                tvDate.text = record.recordedAt
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<WeightRecord>() {
        override fun areItemsTheSame(oldItem: WeightRecord, newItem: WeightRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WeightRecord, newItem: WeightRecord): Boolean {
            return oldItem == newItem
        }
    }
}

