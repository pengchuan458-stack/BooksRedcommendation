package com.example.lessiondesign;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecommendationAdapter
        extends RecyclerView.Adapter<RecommendationAdapter.VH> {

    public static final int MODE_LIST  = 0;
    public static final int MODE_STATS = 1;

    private final List<Map<String, Object>> data;
    private final Context context;
    private int mode = MODE_LIST;

    public RecommendationAdapter(List<Map<String, Object>> data,
                                 Context context) {
        this.data    = data;
        this.context = context;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_recommendation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Map<String, Object> item = data.get(position);

        if (mode == MODE_STATS) {
            // 统计排序模式
            Map<String, Object> book = (Map<String, Object>) item.get("book");
            int count = ((Double) item.get("count")).intValue();
            holder.tvTitle.setText((String) book.get("title"));
            holder.tvAuthor.setText("作者：" +
                    book.getOrDefault("author", "未知"));
            holder.tvCount.setText("推荐 " + count + " 次");
            holder.tvReason.setText("出版社：" +
                    book.getOrDefault("publisher", ""));
            holder.tvStatus.setText("");
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);

        } else {
            // 推荐列表模式
            Map<String, Object> book = (Map<String, Object>) item.get("book");
            Map<String, Object> user = (Map<String, Object>) item.get("user");
            holder.tvTitle.setText((String) book.get("title"));
            holder.tvAuthor.setText("推荐人：" +
                    user.getOrDefault("realName", "未知"));
            holder.tvReason.setText("理由：" +
                    item.getOrDefault("reason", "无"));

            int status = ((Double) item.get("status")).intValue();
            String[] statusText = {"⏳ 待审核", "✅ 已采购", "❌ 已拒绝"};
            holder.tvStatus.setText(statusText[status]);
            holder.tvCount.setText("");

            long recId = ((Double) item.get("id")).longValue();
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);

            holder.btnApprove.setOnClickListener(v ->
                    updateStatus(recId, 1, position));
            holder.btnReject.setOnClickListener(v ->
                    updateStatus(recId, 2, position));
        }
    }

    private void updateStatus(long recId, int status, int position) {
        Map<String, Integer> body = new HashMap<>();
        body.put("status", status);

        RetrofitClient.getApi().updateStatus(recId, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call,
                                           Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            data.get(position).put("status", (double) status);
                            notifyItemChanged(position);
                            Toast.makeText(context, "状态已更新",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call,
                                          Throwable t) {
                        Toast.makeText(context, "更新失败",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAuthor, tvReason, tvStatus, tvCount;
        Button btnApprove, btnReject;

        VH(View v) {
            super(v);
            tvTitle    = v.findViewById(R.id.tvTitle);
            tvAuthor   = v.findViewById(R.id.tvAuthor);
            tvReason   = v.findViewById(R.id.tvReason);
            tvStatus   = v.findViewById(R.id.tvStatus);
            tvCount    = v.findViewById(R.id.tvCount);
            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject  = v.findViewById(R.id.btnReject);
        }
    }
}