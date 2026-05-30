package com.example.lessiondesign;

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

public class RegisterActivity extends AppCompatActivity {

    EditText etUsername, etPassword, etRealName, etStudentId;
    Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername  = findViewById(R.id.etUsername);
        etPassword  = findViewById(R.id.etPassword);
        etRealName  = findViewById(R.id.etRealName);
        etStudentId = findViewById(R.id.etStudentId);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String username  = etUsername.getText().toString().trim();
        String password  = etPassword.getText().toString().trim();
        String realName  = etRealName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "用户名和密码不能为空",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("username",  username);
        body.put("password",  password);
        body.put("realName",  realName);
        body.put("studentId", studentId);

        RetrofitClient.getApi().register(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call,
                                           Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Map<String, Object> data = response.body();
                            Toast.makeText(RegisterActivity.this,
                                    (String) data.get("message"),
                                    Toast.LENGTH_SHORT).show();
                            if (Boolean.TRUE.equals(data.get("success"))) finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(RegisterActivity.this,
                                "网络错误：" + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}