package com.example.lectureroom_test;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends BaseActivity {

    private static final String TAG = "LoginActivity";

    private static final String EMAIL_DOMAIN = "@lectureroom.app";

    static final String PREFS_NAME = "login_prefs";
    private static final String KEY_SAVED_ID = "saved_student_id";
    private static final String KEY_SAVED_PW = "saved_password";

    EditText etStudentId, etPassword;
    TextInputLayout tilPassword;
    Button btnLogin;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        etStudentId = findViewById(R.id.etStudentId);
        etPassword = findViewById(R.id.etPassword);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);

        etStudentId.setOnClickListener(v -> etStudentId.requestFocus());
        tilPassword.setOnClickListener(v -> {
            etPassword.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(etPassword, InputMethodManager.SHOW_IMPLICIT);
            }
        });

        etStudentId.setBackgroundResource(R.drawable.bg_edittext_normal);
        etPassword.setBackgroundResource(R.drawable.bg_edittext_normal);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        etStudentId.setText(prefs.getString(KEY_SAVED_ID, ""));
        etPassword.setText(prefs.getString(KEY_SAVED_PW, ""));

        etStudentId.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String studentId = s.toString().trim();
                if (studentId.matches("\\d{7}")) {
                    etStudentId.setBackgroundResource(R.drawable.bg_edittext_normal);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnLogin.setOnClickListener(v -> {
            String studentId = etStudentId.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (!studentId.matches("\\d{7}")) {
                etStudentId.setBackgroundResource(R.drawable.bg_edittext_error);
                return;
            }
            etStudentId.setBackgroundResource(R.drawable.bg_edittext_normal);

            if (password.isEmpty()) {
                etPassword.setBackgroundResource(R.drawable.bg_edittext_error);
                return;
            }
            etPassword.setBackgroundResource(R.drawable.bg_edittext_normal);

            btnLogin.setEnabled(false);
            checkStudentDirectory(studentId, password);
        });
    }

    private void checkStudentDirectory(String studentId, String password) {
        StudentDirectoryRepository.getInstance().lookup(studentId, new StudentDirectoryRepository.LookupCallback() {
            @Override
            public void onResult(boolean found, String name, String directoryPassword) {
                if (!found) {
                    checkAssistantDirectory(studentId, password);
                    return;
                }

                if (!password.equals(directoryPassword)) {
                    btnLogin.setEnabled(true);
                    etPassword.setBackgroundResource(R.drawable.bg_edittext_error);
                    return;
                }

                saveRememberedLogin(studentId, password);
                attachAuthSession(studentId, password, name, false);
            }

            @Override
            public void onError(Exception e) {
                btnLogin.setEnabled(true);
                Log.e(TAG, "학생 명부 조회 실패", e);
                ToastUtils.show(LoginActivity.this, "로그인 중 오류가 발생했습니다. 다시 시도해주세요.");
            }
        });
    }

    private void checkAssistantDirectory(String assistantId, String password) {
        AssistantDirectoryRepository.getInstance().lookup(assistantId, new AssistantDirectoryRepository.LookupCallback() {
            @Override
            public void onResult(boolean found, String name, String directoryPassword) {
                if (!found) {

                    btnLogin.setEnabled(true);
                    etStudentId.setBackgroundResource(R.drawable.bg_edittext_error);
                    return;
                }

                if (!password.equals(directoryPassword)) {
                    btnLogin.setEnabled(true);
                    etPassword.setBackgroundResource(R.drawable.bg_edittext_error);
                    return;
                }

                saveRememberedLogin(assistantId, password);
                attachAuthSession(assistantId, password, name, true);
            }

            @Override
            public void onError(Exception e) {
                btnLogin.setEnabled(true);
                Log.e(TAG, "조교 명부 조회 실패", e);
                ToastUtils.show(LoginActivity.this, "로그인 중 오류가 발생했습니다. 다시 시도해주세요.");
            }
        });
    }

    private void attachAuthSession(String studentId, String password, String name, boolean isAssistant) {

        String email = (isAssistant ? "ta-" + studentId : studentId) + EMAIL_DOMAIN;

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, createTask -> {
                    if (createTask.isSuccessful()) {

                        btnLogin.setEnabled(true);
                        proceedToMain(createTask.getResult().getUser(), studentId, name, isAssistant);
                        return;
                    }

                    if (!(createTask.getException() instanceof FirebaseAuthUserCollisionException)) {

                        btnLogin.setEnabled(true);
                        Log.e(TAG, "내부 인증 세션 생성 실패", createTask.getException());
                        ToastUtils.show(this, "로그인 중 오류가 발생했습니다.");
                        return;
                    }

                    auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(this, signInTask -> {
                                btnLogin.setEnabled(true);
                                if (signInTask.isSuccessful()) {
                                    proceedToMain(signInTask.getResult().getUser(), studentId, name, isAssistant);
                                } else {

                                    Log.e(TAG, "내부 인증 세션 로그인 실패", signInTask.getException());
                                    ToastUtils.show(this, "로그인 중 오류가 발생했습니다.");
                                }
                            });
                });
    }

    private void saveRememberedLogin(String studentId, String password) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_SAVED_ID, studentId)
                .putString(KEY_SAVED_PW, password)
                .apply();
    }

    private void proceedToMain(FirebaseUser user, String studentId, String name, boolean isAssistant) {
        UserSession.getInstance().setUid(user != null ? user.getUid() : null);
        UserSession.getInstance().setUser(name, studentId, isAssistant);

        NotificationPushWatcher.start();

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
