package com.loseweight.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.loseweight.fragment.WeightRecordFragment
import com.loseweight.util.PreferencesManager

class WeightRecordPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

    private val preferencesManager = PreferencesManager(fragmentActivity)

    override fun getItemCount(): Int {
        // 如果有情侣关系，显示2个tab，否则只显示1个
        return if (preferencesManager.getPartnerId() != null) 2 else 1
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> WeightRecordFragment.newInstance(false) // 自己的体重
            1 -> WeightRecordFragment.newInstance(true)   // 情侣的体重
            else -> WeightRecordFragment.newInstance(false)
        }
    }

    fun refreshData() {
        // 通知所有fragment刷新数据
        notifyDataSetChanged()
    }
}

