package com.loseweight

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.loseweight.adapter.WeightRecordPagerAdapter
import com.loseweight.fragment.WeightRecordFragment
import com.loseweight.util.PreferencesManager

class MainActivity : AppCompatActivity() {
    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var fab: FloatingActionButton
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var pagerAdapter: WeightRecordPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        try {
            preferencesManager = PreferencesManager(this)
            tabLayout = findViewById(R.id.tabLayout)
            viewPager = findViewById(R.id.viewPager)
            fab = findViewById(R.id.fab)

            setSupportActionBar(findViewById(R.id.toolbar))

            fab.setOnClickListener {
                showFabMenu()
            }

            // 检查用户是否已创建
            if (preferencesManager.getUserId() == null) {
                // 延迟显示对话框，确保视图已完全初始化
                viewPager.post {
                    showUserInfoDialog()
                }
            } else {
                setupViewPager()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "应用启动失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private var tabLayoutMediator: TabLayoutMediator? = null
    
    private fun setupViewPager() {
        // 清除之前的tab mediator
        tabLayoutMediator?.detach()
        
        pagerAdapter = WeightRecordPagerAdapter(this)
        viewPager.adapter = pagerAdapter

        tabLayoutMediator = TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = getString(R.string.my_weight)
                1 -> tab.text = getString(R.string.partner_weight)
            }
        }.also { it.attach() }
    }
    
    private fun refreshFragments() {
        try {
            val fragments = supportFragmentManager.fragments
            fragments.forEach { fragment ->
                if (fragment is WeightRecordFragment && fragment.isAdded) {
                    fragment.refresh()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showFabMenu() {
        val options = arrayOf(
            getString(R.string.add_weight),
            getString(R.string.certify),
            getString(R.string.edit_profile)
        )

        AlertDialog.Builder(this)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showAddWeightDialog()
                    1 -> showCertifyDialog()
                    2 -> showUserInfoDialog()
                }
            }
            .show()
    }

    private fun showAddWeightDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_weight, null)
        val etWeight = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etWeight)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.submit)) { _, _ ->
                val weightText = etWeight.text?.toString()
                if (weightText.isNullOrEmpty()) {
                    Toast.makeText(this, "请输入体重", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val weight = weightText.toDoubleOrNull()
                if (weight == null || weight <= 0) {
                    Toast.makeText(this, "请输入有效的体重", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                addWeight(weight)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showCertifyDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_certify, null)
        val btnCreateCode = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCreateCode)
        val btnJoinCode = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnJoinCode)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnCreateCode.setOnClickListener {
            dialog.dismiss()
            createCoupleCode()
        }

        btnJoinCode.setOnClickListener {
            dialog.dismiss()
            showJoinCodeDialog()
        }

        dialog.show()
    }

    private fun showJoinCodeDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_join_code, null)
        val etCode = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCode)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.submit)) { _, _ ->
                val code = etCode.text?.toString()
                if (code.isNullOrEmpty() || code.length != 6) {
                    Toast.makeText(this, "请输入6位口令码", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                joinCouple(code)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showUserInfoDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_user_info, null)
        val etUsername = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etUsername)
        val etHeight = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etHeight)

        // 填充已有数据
        preferencesManager.getUsername()?.let { etUsername.setText(it) }
        preferencesManager.getHeight()?.let { etHeight.setText(it.toString()) }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val username = etUsername.text?.toString()
                if (username.isNullOrEmpty()) {
                    Toast.makeText(this, "请输入用户名", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val height = etHeight.text?.toString()?.toDoubleOrNull()

                saveUserInfo(username, height)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .setCancelable(false)
            .show()
    }

    private fun createUser(username: String, height: Double?) {
        val viewModel = WeightRecordFragment.ViewModel()
        viewModel.createUser(username, height) { success, user ->
            if (success && user != null) {
                preferencesManager.saveUserId(user.id)
                preferencesManager.saveUsername(user.username)
                user.height?.let { preferencesManager.saveHeight(it) }
                runOnUiThread {
                    try {
                        setupViewPager()
                        Toast.makeText(this, "用户创建成功", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "设置失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "用户创建失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveUserInfo(username: String, height: Double?) {
        val userId = preferencesManager.getUserId()
        if (userId == null) {
            createUser(username, height)
        } else {
            preferencesManager.saveUsername(username)
            height?.let { preferencesManager.saveHeight(it) }
            Toast.makeText(this, "信息已保存", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addWeight(weight: Double) {
        val userId = preferencesManager.getUserId() ?: return
        val viewModel = WeightRecordFragment.ViewModel()
        viewModel.addWeight(userId, weight) { success ->
            if (success) {
                runOnUiThread {
                    Toast.makeText(this, "体重记录已添加", Toast.LENGTH_SHORT).show()
                    // 刷新fragment数据
                    refreshFragments()
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun createCoupleCode() {
        val userId = preferencesManager.getUserId() ?: return
        val viewModel = WeightRecordFragment.ViewModel()
        viewModel.createCoupleCode(userId) { success, code ->
            if (success) {
                runOnUiThread {
                    Toast.makeText(this, "口令码: $code", Toast.LENGTH_LONG).show()
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "创建失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun joinCouple(code: String) {
        val userId = preferencesManager.getUserId() ?: return
        val viewModel = WeightRecordFragment.ViewModel()
        viewModel.joinCouple(userId, code) { success, partnerId ->
            if (success && partnerId != null) {
                preferencesManager.savePartnerId(partnerId)
                runOnUiThread {
                    try {
                        Toast.makeText(this, "认证成功！", Toast.LENGTH_SHORT).show()
                        // 重新设置ViewPager以显示第二个tab
                        setupViewPager()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "设置失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "认证失败，请检查口令码", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_refresh -> {
                refreshFragments()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}

