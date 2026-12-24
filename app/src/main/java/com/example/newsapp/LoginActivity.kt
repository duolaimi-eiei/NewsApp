package com.example.newsapp

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.util.UserPrefs
import com.example.newsapp.viewmodel.UserViewModel

class LoginActivity : AppCompatActivity() {
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoRegister = findViewById<Button>(R.id.btnGoRegister)

        // 获取 ViewModel
        userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

        // 监听登录结果
        userViewModel.loginResult.observe(this) { user ->
            if (user != null) {
                Toast.makeText(this, "登录成功！欢迎 ${user.username}", Toast.LENGTH_SHORT).show()
                // 登录成功后，将用户信息存入 ViewModel 供全局使用
                userViewModel.setCurrentUser(user)
                // 记住当前用户，下次启动时按 ID 查库恢复会话
                UserPrefs.saveCurrentUserId(this, user.id)

                // 登录成功后跳转到主页 (MainActivity)
                navigateToMain()
            } else {
                Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show()
            }
        }

        // 监听自动登录结果
        userViewModel.autoLoginResult.observe(this) { user ->
            if (user == null) {
                // 本地记录已失效（如用户被删除），清除后留在登录页
                UserPrefs.clear(this)
            } else {
                userViewModel.setCurrentUser(user)
                navigateToMain()
            }
        }

        // 本地有登录态时自动恢复
        UserPrefs.getCurrentUserId(this)?.let { userId ->
            userViewModel.loadUserById(userId)
        }

        // 登录按钮点击事件
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 调用 ViewModel 的登录方法
            userViewModel.login(username, password)
        }

        // 去注册按钮点击事件
        btnGoRegister.setOnClickListener {
            // 跳转到注册页面
            val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
        finish()
    }
}
