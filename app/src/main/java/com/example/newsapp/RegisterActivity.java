package com.example.newsapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.newsapp.viewmodel.UserViewModel;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegUsername, etRegPassword;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        etRegUsername = findViewById(R.id.etRegUsername);
        etRegPassword = findViewById(R.id.etRegPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnBackToLogin = findViewById(R.id.btnBackToLogin);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // 监听注册结果
        userViewModel.registerResult.observe(this, success -> {
            if (success != null && success) {
                Toast.makeText(this, "注册成功！请登录", Toast.LENGTH_SHORT).show();
                finish(); // 注册成功，关闭当前页面，自动回到登录页
            } else {
                Toast.makeText(this, "注册失败：用户名已存在", Toast.LENGTH_SHORT).show();
            }
        });

        // 注册按钮点击
        btnRegister.setOnClickListener(v -> {
            String username = etRegUsername.getText().toString().trim();
            String password = etRegPassword.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
                return;
            }

            userViewModel.register(username, password);
        });

        // 返回登录按钮
        btnBackToLogin.setOnClickListener(v -> finish());
    }
}