package com.example.lessiondesign;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class ReaderMainActivity extends AppCompatActivity {

    Button btnScanISBN, btnManualRecommend, btnMyRecommendations, btnLogout;
    TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader_main);

        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        String realName = sp.getString("realName", "同学");

        tvWelcome            = findViewById(R.id.tvWelcome);
        btnScanISBN          = findViewById(R.id.btnScanISBN);
        btnManualRecommend   = findViewById(R.id.btnManualRecommend);
        btnMyRecommendations = findViewById(R.id.btnMyRecommendations);
        btnLogout            = findViewById(R.id.btnLogout);

        tvWelcome.setText("欢迎，" + realName);

        // 扫码推荐
        btnScanISBN.setOnClickListener(v -> {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setPrompt("将条形码对准扫描框");
            integrator.setOrientationLocked(false);
            integrator.initiateScan();
        });

        // 手动填写推荐
        btnManualRecommend.setOnClickListener(v ->
                startActivity(new Intent(this, RecommendActivity.class)));

        // 我的推荐记录
        btnMyRecommendations.setOnClickListener(v ->
                startActivity(new Intent(this, MyRecommendationsActivity.class)));

        // 退出登录
        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("user", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // 接收扫码结果
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result =
                IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            String isbn = result.getContents();
            Intent intent = new Intent(this, RecommendActivity.class);
            intent.putExtra("isbn", isbn);
            startActivity(intent);
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}