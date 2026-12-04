package com.example.lectureroom_test;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ShareActivity extends BaseActivity {

    public static final String EXTRA_RESERVATION_ID = "extra_reservation_id";

    private static final int COLOR_PLACEHOLDER = 0xFFC1C1C1;

    private RecyclerView rvSharePosts;
    private ShareFullPostAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share);
        setupBottomNav(NavTab.HOME);

        findViewById(R.id.ivBack).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.ivEdit).setOnClickListener(v -> showWritePostDialog(null, null));

        rvSharePosts = findViewById(R.id.rvSharePosts);
        rvSharePosts.setLayoutManager(new LinearLayoutManager(this));
        refreshList();

        String presetReservationId = getIntent().getStringExtra(EXTRA_RESERVATION_ID);
        if (!TextUtils.isEmpty(presetReservationId)) {
            ReservationDetail preset = ReservationRepository.getInstance().getById(presetReservationId);
            if (preset != null) {
                showWritePostDialog(preset, null);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<MainSharePost> posts = SharePostRepository.getInstance().getPosts();
        if (adapter == null) {
            adapter = new ShareFullPostAdapter(posts, new ShareFullPostAdapter.OnPostActionListener() {
                @Override
                public void onEdit(MainSharePost post) {
                    showWritePostDialog(null, post);
                }

                @Override
                public void onDelete(MainSharePost post) {
                    confirmDeletePost(post);
                }
            });
            rvSharePosts.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    private void confirmDeletePost(MainSharePost post) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_delete_post, null);
        TextView btnDelete = dialogView.findViewById(R.id.btnDialogDelete);
        TextView btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        android.app.Dialog dialog = DialogUtils.buildDimmedDialog(this, dialogView);

        btnDelete.setOnClickListener(v -> {
            SharePostRepository.getInstance().removeById(post.getId());
            ReservationRepository.getInstance().clearSharePostId(post.getId());
            refreshList();
            dialog.dismiss();
        });
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showWritePostDialog(ReservationDetail presetReservation, MainSharePost editingPost) {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_write_share_post, null);

        Dialog dialog = DialogUtils.buildDimmedBottomSheetDialog(this, dialogView);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etRoom = dialogView.findViewById(R.id.etRoom);
        TextView tvDate = dialogView.findViewById(R.id.tvDate);
        EditText etStartTime = dialogView.findViewById(R.id.etStartTime);
        EditText etEndTime = dialogView.findViewById(R.id.etEndTime);
        EditText etPurpose = dialogView.findViewById(R.id.etPurpose);
        EditText etMaxCount = dialogView.findViewById(R.id.etMaxCount);
        TextView tvSave = dialogView.findViewById(R.id.tvSave);

        tvSave.setText(editingPost != null ? "수정" : "저장");

        List<TextView> categoryChips = new ArrayList<>();
        categoryChips.add(dialogView.findViewById(R.id.chipFree));
        categoryChips.add(dialogView.findViewById(R.id.chipMeeting));
        categoryChips.add(dialogView.findViewById(R.id.chipTalk));
        categoryChips.add(dialogView.findViewById(R.id.chipStudy));

        List<String> selectedTags = new ArrayList<>();
        int[] selectedDate = new int[3];

        Runnable validate = () -> updateSaveState(
                tvSave, etTitle, etRoom, tvDate, etStartTime, etEndTime, etPurpose, etMaxCount, selectedTags);

        if (presetReservation != null) {
            etRoom.setText(presetReservation.getRoom());
            etRoom.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            etRoom.setEnabled(false);

            String dottedDate = presetReservation.getDate().replace("-", ".");
            String[] parts = dottedDate.split("\\.");
            if (parts.length == 3) {
                selectedDate[0] = Integer.parseInt(parts[0]);
                selectedDate[1] = Integer.parseInt(parts[1]);
                selectedDate[2] = Integer.parseInt(parts[2]);
            }
            tvDate.setText(dottedDate);
            tvDate.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            tvDate.setEnabled(false);

            etStartTime.setText(String.format(Locale.getDefault(), "%02d:%02d",
                    presetReservation.getStartHour(), presetReservation.getStartMinute()));
            etEndTime.setText(String.format(Locale.getDefault(), "%02d:%02d",
                    presetReservation.getEndHour(), presetReservation.getEndMinute()));
            etStartTime.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            etEndTime.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            etStartTime.setEnabled(false);
            etEndTime.setEnabled(false);

            if (!TextUtils.isEmpty(presetReservation.getReason())) {
                etPurpose.setText(presetReservation.getReason());
                etPurpose.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            }
        }

        if (editingPost != null) {
            etTitle.setText(editingPost.getTitle());

            etRoom.setText(editingPost.getRoom());
            etRoom.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));

            String dottedDate = editingPost.getDate();
            String[] parts = dottedDate.split("\\.");
            if (parts.length == 3) {
                try {
                    selectedDate[0] = Integer.parseInt(parts[0]);
                    selectedDate[1] = Integer.parseInt(parts[1]);
                    selectedDate[2] = Integer.parseInt(parts[2]);
                } catch (NumberFormatException ignored) {}
            }
            tvDate.setText(dottedDate);
            tvDate.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));

            String[] timeParts = editingPost.getTime().split("~");
            if (timeParts.length == 2) {
                etStartTime.setText(timeParts[0].trim());
                etEndTime.setText(timeParts[1].trim());
            }
            etStartTime.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
            etEndTime.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));

            etPurpose.setText(editingPost.getPurpose());
            etPurpose.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));

            etMaxCount.setText(String.valueOf(editingPost.getMaxCount()));
            etMaxCount.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));

            for (TextView chip : categoryChips) {
                String tagName = chip.getText().toString();
                if (editingPost.getTags().contains(tagName)) {
                    selectedTags.add(tagName);
                }
            }
        }

        for (TextView chip : categoryChips) {
            String tagName = chip.getText().toString();
            boolean preselected = selectedTags.contains(tagName);
            styleCategoryChip(chip, tagName, preselected);
            chip.setOnClickListener(v -> {
                boolean nowSelected = !selectedTags.contains(tagName);
                if (nowSelected) {
                    selectedTags.add(tagName);
                } else {
                    selectedTags.remove(tagName);
                }
                styleCategoryChip(chip, tagName, nowSelected);
                validate.run();
            });
        }

        if (presetReservation == null) {
            tvDate.setOnClickListener(v -> {
                Calendar calendar = TimeUtils.nowInKst();
                int y = selectedDate[0] != 0 ? selectedDate[0] : calendar.get(Calendar.YEAR);
                int m = selectedDate[1] != 0 ? selectedDate[1] - 1 : calendar.get(Calendar.MONTH);
                int d = selectedDate[2] != 0 ? selectedDate[2] : calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog picker = new DatePickerDialog(this, (view, pickedYear, pickedMonth, pickedDay) -> {
                    selectedDate[0] = pickedYear;
                    selectedDate[1] = pickedMonth + 1;
                    selectedDate[2] = pickedDay;
                    tvDate.setText(String.format(Locale.getDefault(), "%04d.%02d.%02d",
                            pickedYear, pickedMonth + 1, pickedDay));
                    tvDate.setTextColor(ContextCompat.getColor(this, R.color.brand_blue));
                    validate.run();
                }, y, m, d);

                picker.getDatePicker().setMinDate(TimeUtils.todayMinDateMillisForPicker());
                picker.show();
            });
        }

        TextWatcher watcher = simpleWatcher(() -> {
            applyBlueIfFilled(etRoom);
            applyBlueIfFilled(etStartTime);
            applyBlueIfFilled(etEndTime);
            applyBlueIfFilled(etPurpose);
            applyBlueIfFilled(etMaxCount);
            validate.run();
        });
        etTitle.addTextChangedListener(simpleWatcher(validate));
        etRoom.addTextChangedListener(watcher);
        etStartTime.addTextChangedListener(watcher);
        etEndTime.addTextChangedListener(watcher);
        etPurpose.addTextChangedListener(watcher);
        etMaxCount.addTextChangedListener(watcher);

        validate.run();

        tvSave.setOnClickListener(v -> {
            if (!tvSave.isSelected()) return;

            String title = etTitle.getText().toString().trim();
            String room = etRoom.getText().toString().trim();
            String date = tvDate.getText().toString().trim();
            String startTime = etStartTime.getText().toString().trim();
            String endTime = etEndTime.getText().toString().trim();
            String time = startTime + " ~ " + endTime;
            String purpose = etPurpose.getText().toString().trim();

            int maxCount;
            try {
                maxCount = Integer.parseInt(etMaxCount.getText().toString().trim());
            } catch (NumberFormatException e) {
                maxCount = 1;
            }
            if (maxCount < 1) maxCount = 1;

            if (editingPost != null) {

                MainSharePost updatedPost = new MainSharePost(
                        editingPost.getAuthor(), room, date, time, purpose, title,
                        new ArrayList<>(selectedTags), editingPost.getCurrentCount(), maxCount);

                updatedPost.setCreatedAt(editingPost.getCreatedAt());
                SharePostRepository.getInstance().replacePost(editingPost.getId(), updatedPost);
                refreshList();
                dialog.dismiss();
                return;
            }

            MainSharePost newPost = new MainSharePost(
                    UserSession.getInstance().getDisplayAuthor(), room, date, time, purpose, title,
                    new ArrayList<>(selectedTags), 1, maxCount);

            SharePostRepository.getInstance().addPost(newPost);

            if (presetReservation != null) {

                presetReservation.setSharePostId(newPost.getId());
                ReservationRepository.getInstance().linkSharePost(presetReservation.getId(), newPost.getId());
            } else {

                ReservationDetail matching = ReservationRepository.getInstance()
                        .findPendingShareReservationForRoom(room);
                if (matching != null) {
                    matching.setSharePostId(newPost.getId());
                    ReservationRepository.getInstance().linkSharePost(matching.getId(), newPost.getId());
                }
            }

            refreshList();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void styleCategoryChip(TextView chip, String tagName, boolean selected) {
        chip.setBackgroundResource(MainSharePost.drawableForTag(tagName, selected));
        chip.setTextColor(selected
                ? ContextCompat.getColor(this, R.color.white)
                : ContextCompat.getColor(this, MainSharePost.colorForTag(tagName)));
    }

    private void applyBlueIfFilled(EditText field) {
        boolean filled = !TextUtils.isEmpty(field.getText().toString().trim());
        field.setTextColor(filled
                ? ContextCompat.getColor(this, R.color.brand_blue)
                : COLOR_PLACEHOLDER);
    }

    private void updateSaveState(TextView tvSave, EditText etTitle, EditText etRoom, TextView tvDate,
                                 EditText etStartTime, EditText etEndTime, EditText etPurpose, EditText etMaxCount,
                                 List<String> selectedTags) {
        boolean valid = !TextUtils.isEmpty(etTitle.getText().toString().trim())
                && !TextUtils.isEmpty(etRoom.getText().toString().trim())
                && !isPlaceholder(tvDate, "0000.00.00")
                && !TextUtils.isEmpty(etStartTime.getText().toString().trim())
                && !TextUtils.isEmpty(etEndTime.getText().toString().trim())
                && !TextUtils.isEmpty(etPurpose.getText().toString().trim())
                && !TextUtils.isEmpty(etMaxCount.getText().toString().trim())
                && !selectedTags.isEmpty();

        tvSave.setSelected(valid);
        tvSave.setTextColor(valid
                ? ContextCompat.getColor(this, R.color.brand_green)
                : COLOR_PLACEHOLDER);
    }

    private boolean isPlaceholder(TextView view, String placeholder) {
        return placeholder.equals(view.getText().toString().trim());
    }

    private TextWatcher simpleWatcher(Runnable onChanged) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                onChanged.run();
            }
        };
    }
}