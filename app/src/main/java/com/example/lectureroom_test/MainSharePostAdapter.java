package com.example.lectureroom_test;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MainSharePostAdapter extends RecyclerView.Adapter<MainSharePostAdapter.PostViewHolder> {

    private List<MainSharePost> postList;

    public MainSharePostAdapter(List<MainSharePost> postList) {
        this.postList = postList;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_share_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        MainSharePost post = postList.get(position);

        holder.tvAuthor.setText(post.getAuthorNameOnly());
        holder.tvDate.setText(post.getDate());
        holder.tvTitle.setText(post.getTitle());
        holder.tvCount.setText(post.getCountText());

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            context.startActivity(new Intent(context, ShareActivity.class));
        });
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvDate, tvTitle, tvCount;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCount = itemView.findViewById(R.id.tvCount);
        }
    }
}
