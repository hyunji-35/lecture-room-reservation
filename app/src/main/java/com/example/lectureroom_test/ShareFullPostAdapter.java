package com.example.lectureroom_test;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ShareFullPostAdapter extends RecyclerView.Adapter<ShareFullPostAdapter.PostViewHolder> {

    public interface OnPostActionListener {
        void onEdit(MainSharePost post);
        void onDelete(MainSharePost post);
    }

    private final List<MainSharePost> postList;
    private final OnPostActionListener listener;

    public ShareFullPostAdapter(List<MainSharePost> postList, OnPostActionListener listener) {
        this.postList = postList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_share_post_full, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        MainSharePost post = postList.get(position);

        holder.tvAuthor.setText(post.getAuthor());
        holder.tvHeaderDate.setText(post.getHeaderDateText());
        holder.tvTitle.setText(post.getTitle());
        holder.tvInfoRoom.setText("강의실: " + post.getRoom());
        holder.tvInfoDate.setText("날짜: " + post.getDate());
        holder.tvInfoTime.setText("시간: " + post.getTime());
        holder.tvInfoPurpose.setText("목적: " + post.getPurpose());
        holder.tvInfoMax.setText("최대 인원 수: " + post.getMaxCount() + "명");

        bindTags(holder, post);
        bindCount(holder, post);
        bindMenu(holder, post);
    }

    private void bindMenu(PostViewHolder holder, MainSharePost post) {
        boolean isOwner = post.getAuthor() != null
                && post.getAuthor().equals(UserSession.getInstance().getDisplayAuthor());

        holder.ivPostMenu.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        if (!isOwner) {
            holder.ivPostMenu.setOnClickListener(null);
            return;
        }

        holder.ivPostMenu.setOnClickListener(v -> {
            Context context = v.getContext();
            View popupView = LayoutInflater.from(context)
                    .inflate(R.layout.popup_share_post_actions, null);

            PopupWindow popup = new PopupWindow(popupView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true);
            popup.setElevation(4f);

            popupView.findViewById(R.id.actionEditPost).setOnClickListener(item -> {
                popup.dismiss();
                if (listener != null) listener.onEdit(post);
            });
            popupView.findViewById(R.id.actionDeletePost).setOnClickListener(item -> {
                popup.dismiss();
                if (listener != null) listener.onDelete(post);
            });

            float density = context.getResources().getDisplayMetrics().density;
            int rightMarginPx = (int) (RIGHT_MARGIN_DP * density);
            int screenWidth = context.getResources().getDisplayMetrics().widthPixels;

            int[] anchorLocation = new int[2];
            v.getLocationOnScreen(anchorLocation);

            popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int popupWidth = popupView.getMeasuredWidth();

            int desiredLeft = screenWidth - rightMarginPx - popupWidth;
            int xoff = desiredLeft - anchorLocation[0];

            popup.showAsDropDown(v, xoff, 0);
        });
    }

    private static final int RIGHT_MARGIN_DP = 14;

    private void bindTags(PostViewHolder holder, MainSharePost post) {
        holder.llTags.removeAllViews();
        for (String tag : post.getTags()) {
            TextView tvTag = (TextView) LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.item_tag_badge, holder.llTags, false);
            tvTag.setText(tag);
            tvTag.setBackgroundResource(MainSharePost.drawableForTag(tag, true));
            holder.llTags.addView(tvTag);
        }
    }

    private void bindCount(PostViewHolder holder, MainSharePost post) {
        holder.tvCount.setText(post.getCountText());

        boolean isOwner = post.getAuthor() != null
                && post.getAuthor().equals(UserSession.getInstance().getDisplayAuthor());

        applyCountState(holder.tvCount, post, isOwner);

        if (isOwner) {
            holder.tvCount.setOnClickListener(null);
            return;
        }

        holder.tvCount.setOnClickListener(v -> {
            if (post.toggleJoin()) {
                holder.tvCount.setText(post.getCountText());
                applyCountState(holder.tvCount, post, false);

                SharePostRepository.getInstance().updateCount(post.getId(), post.getCurrentCount());
            }
        });
    }

    private void applyCountState(TextView tvCount, MainSharePost post, boolean isOwner) {
        boolean disabled = isOwner || (post.isFull() && !post.isJoinedByViewer()) || post.isReservationPast();
        tvCount.setClickable(!disabled);
        tvCount.setAlpha(disabled ? 0.5f : 1f);
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvHeaderDate, tvTitle, tvInfoRoom, tvInfoDate, tvInfoTime, tvInfoPurpose, tvInfoMax, tvCount;
        LinearLayout llTags;
        ImageView ivPostMenu;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvHeaderDate = itemView.findViewById(R.id.tvHeaderDate);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvInfoRoom = itemView.findViewById(R.id.tvInfoRoom);
            tvInfoDate = itemView.findViewById(R.id.tvInfoDate);
            tvInfoTime = itemView.findViewById(R.id.tvInfoTime);
            tvInfoPurpose = itemView.findViewById(R.id.tvInfoPurpose);
            tvInfoMax = itemView.findViewById(R.id.tvInfoMax);
            tvCount = itemView.findViewById(R.id.tvCount);
            llTags = itemView.findViewById(R.id.llTags);
            ivPostMenu = itemView.findViewById(R.id.ivPostMenu);
        }
    }
}