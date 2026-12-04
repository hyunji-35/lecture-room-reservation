package com.example.lectureroom_test;

// 로그인한 사용자 정보(이름/학번)를 앱 전역에서 관리
public class UserSession {

    private static UserSession instance;

    // 로그인 전 기본값(예시). 로그인하면 LoginActivity에서 setUser()로 실제 값이 들어간다.
    private String name = "홍길동";
    private String studentId = "0000000";

    private String uid;

    private boolean assistant = false;

    private UserSession() {}

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public String getName() { return name; }
    public String getStudentId() { return studentId; }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public boolean isAssistant() { return assistant; }

    public void setUser(String name, String studentId) {
        setUser(name, studentId, false);
    }

    public void setUser(String name, String studentId, boolean assistant) {
        this.name = name;
        this.studentId = studentId;
        this.assistant = assistant;
    }

    public void clear() {
        this.uid = null;
        this.assistant = false;
    }

    public String getDisplayAuthor() {
        return name + "(" + studentId + ")";
    }
}
