package com.loseweight.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.loseweight.R
import com.loseweight.adapter.WeightRecordAdapter
import com.loseweight.api.ApiClient
import com.loseweight.model.WeightRecord
import com.loseweight.util.PreferencesManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class WeightRecordFragment : Fragment() {
    private var isPartner: Boolean = false
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: TextView
    private lateinit var adapter: WeightRecordAdapter
    private lateinit var preferencesManager: PreferencesManager

    companion object {
        private const val ARG_IS_PARTNER = "is_partner"

        fun newInstance(isPartner: Boolean): WeightRecordFragment {
            val fragment = WeightRecordFragment()
            val args = Bundle()
            args.putBoolean(ARG_IS_PARTNER, isPartner)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            isPartner = it.getBoolean(ARG_IS_PARTNER, false)
        }
        preferencesManager = PreferencesManager(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_weight_record, container, false)
        recyclerView = view.findViewById(R.id.recyclerView)
        tvNoData = view.findViewById(R.id.tvNoData)

        // 初始化适配器
        adapter = WeightRecordAdapter()
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        
        // 初始化空列表，避免 RecyclerView 警告
        adapter.submitList(emptyList())

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadWeightRecords()
    }

    private fun loadWeightRecords() {
        val userId = if (isPartner) {
            preferencesManager.getPartnerId()
        } else {
            preferencesManager.getUserId()
        }

        if (userId == null) {
            if (isPartner) {
                tvNoData.text = getString(R.string.no_couple)
                tvNoData.visibility = View.VISIBLE
            } else {
                tvNoData.visibility = View.VISIBLE
            }
            return
        }

        lifecycleScope.launch {
            try {
                if (!isAdded) return@launch
                val response = ViewModel().getWeightRecords(userId)
                if (!isAdded) return@launch
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val records = response.body()?.data ?: emptyList()
                    if (isAdded) {
                        adapter.submitList(records)
                        tvNoData.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
                    }
                } else {
                    if (isAdded) {
                        tvNoData.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (isAdded) {
                    tvNoData.visibility = View.VISIBLE
                    // 不显示错误信息，避免打扰用户
                }
            }
        }
    }

    fun refresh() {
        loadWeightRecords()
    }

    class ViewModel {
        private val apiService = ApiClient.apiService

        suspend fun getWeightRecords(userId: String) =
            apiService.getWeightRecords(userId)

        suspend fun createUser(username: String, height: Double?) =
            apiService.createUser(com.loseweight.model.CreateUserRequest(username, height))

        suspend fun addWeight(userId: String, weight: Double) =
            apiService.addWeight(com.loseweight.model.AddWeightRequest(userId, weight))

        suspend fun createCoupleCode(userId: String) =
            apiService.createCoupleCode(com.loseweight.model.CreateCoupleRequest("", userId))

        suspend fun joinCouple(userId: String, code: String) =
            apiService.joinCouple(com.loseweight.model.CreateCoupleRequest(code, userId))

        fun createUser(
            username: String,
            height: Double?,
            callback: (Boolean, com.loseweight.model.User?) -> Unit
        ) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val response = createUser(username, height)
                    if (response.isSuccessful && response.body()?.success == true) {
                        callback(true, response.body()?.data)
                    } else {
                        callback(false, null)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    callback(false, null)
                }
            }
        }

        fun addWeight(userId: String, weight: Double, callback: (Boolean) -> Unit) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val response = addWeight(userId, weight)
                    callback(response.isSuccessful && response.body()?.success == true)
                } catch (e: Exception) {
                    e.printStackTrace()
                    callback(false)
                }
            }
        }

        fun createCoupleCode(userId: String, callback: (Boolean, String?) -> Unit) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val response = createCoupleCode(userId)
                    if (response.isSuccessful && response.body()?.success == true) {
                        callback(true, response.body()?.data?.code)
                    } else {
                        callback(false, null)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    callback(false, null)
                }
            }
        }

        fun joinCouple(userId: String, code: String, callback: (Boolean, String?) -> Unit) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val response = joinCouple(userId, code)
                    if (response.isSuccessful && response.body()?.success == true) {
                        val couple = response.body()?.data
                        val partnerId = if (couple?.user1Id == userId) {
                            couple.user2Id
                        } else {
                            couple?.user1Id
                        }
                        callback(true, partnerId)
                    } else {
                        callback(false, null)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    callback(false, null)
                }
            }
        }
    }
}

