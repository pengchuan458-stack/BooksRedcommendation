package com.example.lessiondesign;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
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

public class MyRecommendationsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvEmpty;
    Button btnBack;
    List<Map<String, Object>> dataList = new ArrayList<>();
    MyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_recommendations);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);
        btnBack      = findViewById(R.id.btnBack);

        adapter = new MyAdapter(dataList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        loadMyRecommendations();
    }

    private void loadMyRecommendations() {
        SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
        long userId = sp.getLong("userId", 0);

        RetrofitClient.getApi().getUserRecommendations(userId)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            dataList.clear();
                            dataList.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            // 没有记录时显示提示
                            if (dataList.isEmpty()) {
                                tvEmpty.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                tvEmpty.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call,
                                          Throwable t) {
                        Toast.makeText(MyRecommendationsActivity.this,
                                "加载失败：" + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // 内部适配器
    class MyAdapter extends RecyclerView.Adapter<MyAdapter.VH> {

        List<Map<String, Object>> data;

        MyAdapter(List<Map<String, Object>> data) {
            this.data = data;
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(MyRecommendationsActivity.this)
                    .inflate(R.layout.item_my_recommendation, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            Map<String, Object> item = data.get(position);
            Map<String, Object> book = (Map<String, Object>) item.get("book");

            // 书名
            holder.tvTitle.setText((String) book.get("title"));

            // 作者
            String author = (String) book.getOrDefault("author", "");
            holder.tvAuthor.setText(author.isEmpty() ? "" : "作者：" + author);

            // 出版社
            String publisher = (String) book.getOrDefault("publisher", "");
            holder.tvPublisher.setText(
                    publisher.isEmpty() ? "" : "出版社：" + publisher);

            // 推荐理由
            String reason = (String) item.getOrDefault("reason", "");
            holder.tvReason.setText(
                    reason.isEmpty() ? "未填写推荐理由" : "推荐理由：" + reason);

            // 状态
            int status = ((Double) item.get("status")).intValue();
            String[] statusText = {"⏳ 待审核", "✅ 已采购", "❌ 已拒绝"};
            int[] statusColor   = {0xFFFF8C00, 0xFF388E3C, 0xFFD32F2F};
            holder.tvStatus.setText(statusText[status]);
            holder.tvStatus.setTextColor(statusColor[status]);

            // 推荐时间
            String date = (String) item.getOrDefault("createdAt", "");
            if (date.length() > 10) date = date.substring(0, 10);
            holder.tvDate.setText(date);
        }

        @Override
        public int getItemCount() { return data.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTitle, tvAuthor, tvPublisher,
                    tvReason, tvStatus, tvDate;

            VH(View v) {
                super(v);
                tvTitle     = v.findViewById(R.id.tvTitle);
                tvAuthor    = v.findViewById(R.id.tvAuthor);
                tvPublisher = v.findViewById(R.id.tvPublisher);
                tvReason    = v.findViewById(R.id.tvReason);
                tvStatus    = v.findViewById(R.id.tvStatus);
                tvDate      = v.findViewById(R.id.tvDate);
            }
        }
    }
}