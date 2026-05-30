package com.example.lessiondesign;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin, btnGoRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername    = findViewById(R.id.etUsername);
        etPassword    = findViewById(R.id.etPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void doLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "请填写用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        RetrofitClient.getApi().login(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = response.body();
                    boolean success = Boolean.TRUE.equals(data.get("success"));
                    if (success) {
                        SharedPreferences sp =
                                getSharedPreferences("user", MODE_PRIVATE);
                        sp.edit()
                                .putLong("userId",
                                        ((Double) data.get("userId")).longValue())
                                .putString("username",
                                        (String) data.get("username"))
                                .putInt("role",
                                        ((Double) data.get("role")).intValue())
                                .putString("realName",
                                        (String) data.getOrDefault("realName", ""))
                                .apply();

                        int role = ((Double) data.get("role")).intValue();
                        if (role == 1) {
                            startActivity(new Intent(LoginActivity.this,
                                    LibraryMainActivity.class));
                        } else {
                            startActivity(new Intent(LoginActivity.this,
                                    ReaderMainActivity.class));
                        }
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                (String) data.get("message"),
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(LoginActivity.this,
                        "网络错误：" + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}