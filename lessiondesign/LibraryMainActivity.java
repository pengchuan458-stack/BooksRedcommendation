package com.example.lessiondesign;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LibraryMainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnSortByCount, btnLogout;
    List<Map<String, Object>> dataList = new ArrayList<>();
    RecommendationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library_main);

        recyclerView   = findViewById(R.id.recyclerView);
        btnSortByCount = findViewById(R.id.btnSortByCount);
        btnLogout      = findViewById(R.id.btnLogout);

        adapter = new RecommendationAdapter(dataList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadAllRecommendations();

        btnSortByCount.setOnClickListener(v -> loadStats());

        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("user", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadAllRecommendations() {
        RetrofitClient.getApi().getAllRecommendations()
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            dataList.clear();
                            dataList.addAll(response.body());
                            adapter.setMode(RecommendationAdapter.MODE_LIST);
                            adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call,
                                          Throwable t) {
                        Toast.makeText(LibraryMainActivity.this,
                                "加载失败：" + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadStats() {
        RetrofitClient.getApi().getStats()
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            dataList.clear();
                            dataList.addAll(response.body());
                            adapter.setMode(RecommendationAdapter.MODE_STATS);
                            adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call,
                                          Throwable t) {
                        Toast.makeText(LibraryMainActivity.this,
                                "加载失败：" + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}