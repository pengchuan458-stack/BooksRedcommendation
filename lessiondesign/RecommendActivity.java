package com.example.lessiondesign;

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

public class RecommendActivity extends AppCompatActivity {

    EditText etIsbn, etTitle, etAuthor, etPublisher, etReason;
    Button btnQueryIsbn, btnSubmit;
    Long savedBookId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommend);

        etIsbn       = findViewById(R.id.etIsbn);
        etTitle      = findViewById(R.id.etTitle);
        etAuthor     = findViewById(R.id.etAuthor);
        etPublisher  = findViewById(R.id.etPublisher);
        etReason     = findViewById(R.id.etReason);
        btnQueryIsbn = findViewById(R.id.btnQueryIsbn);
        btnSubmit    = findViewById(R.id.btnSubmit);

        // 接收扫码传来的ISBN
        String isbn = getIntent().getStringExtra("isbn");
        if (isbn != null) {
            etIsbn.setText(isbn);
            queryIsbn(isbn);
        }

        btnQueryIsbn.setOnClickListener(v ->
                queryIsbn(etIsbn.getText().toString().trim()));
        btnSubmit.setOnClickListener(v -> submitRecommendation());
    }

    private void queryIsbn(String isbn) {
        if (isbn.isEmpty()) return;

        RetrofitClient.getApi().getBookByIsbn(isbn)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call,
                                           Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Map<String, Object> data = response.body();
                            if (Boolean.TRUE.equals(data.get("success"))) {
                                Map<String, Object> book =
                                        (Map<String, Object>) data.get("book");
                                savedBookId =
                                        ((Double) book.get("id")).longValue();
                                etTitle.setText((String) book.get("title"));
                                etAuthor.setText(
                                        (String) book.getOrDefault("author", ""));
                                etPublisher.setText(
                                        (String) book.getOrDefault("publisher", ""));
                                Toast.makeText(RecommendActivity.this,
                                        "图书信息已自动填充", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(RecommendActivity.this,
                                        "未找到该ISBN，请手动填写",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(RecommendActivity.this,
                                "查询失败", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void submitRecommendation() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "书名不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        long userId = sp.getLong("userId", 0);

        if (savedBookId == null) {
            // 先新增图书再推荐
            Map<String, Object> bookBody = new HashMap<>();
            bookBody.put("isbn",      etIsbn.getText().toString().trim());
            bookBody.put("title",     title);
            bookBody.put("author",    etAuthor.getText().toString().trim());
            bookBody.put("publisher", etPublisher.getText().toString().trim());

            RetrofitClient.getApi().addBook(bookBody)
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call,
                                               Response<Map<String, Object>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Map<String, Object> bookData =
                                        (Map<String, Object>) response.body().get("book");
                                savedBookId =
                                        ((Double) bookData.get("id")).longValue();
                                doSubmitRec(userId);
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call,
                                              Throwable t) {
                            Toast.makeText(RecommendActivity.this,
                                    "提交失败", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            doSubmitRec(userId);
        }
    }

    private void doSubmitRec(long userId) {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("bookId", savedBookId);
        body.put("reason", etReason.getText().toString().trim());

        RetrofitClient.getApi().addRecommendation(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call,
                                           Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(RecommendActivity.this,
                                    (String) response.body().get("message"),
                                    Toast.LENGTH_LONG).show();
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(RecommendActivity.this,
                                "提交失败", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}