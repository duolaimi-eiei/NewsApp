package com.example.newsapp

import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.viewmodel.UserViewModel

class RegisterActivity : AppCompatActivity() {
    private lateinit var etRegUsername: EditText
    private lateinit var etRegPassword: EditText
    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        etRegUsername = findViewById(R.id.etRegUsername)
        etRegPassword = findViewById(R.id.etRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)

        userViewModel = ViewModelProvider(this).get(UserViewModel::class.java)

        // 监听注册结果
        userViewModel.registerResult.observe(this) { success ->
            if (success != null && success) {
                Toast.makeText(this, "注册成功！请登录", Toast.LENGTH_SHORT).show()
                finish() // 注册成功，关闭当前页面，自动回到登录页
            } else {
                Toast.makeText(this, "注册失败：用户名已存在", Toast.LENGTH_SHORT).show()
            }
        }

        // 注册按钮点击
        btnRegister.setOnClickListener {
            val username = etRegUsername.text.toString().trim()
            val password = etRegPassword.text.toString().trim()

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            userViewModel.register(username, password)
        }

        // 返回登录按钮
        btnBackToLogin.setOnClickListener { finish() }
    }
}
