package com.example.sl_erp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.models.User;
import com.example.sl_erp.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextView tabTeacher, tabStudent;
    private LinearLayout teacherFields, studentFields;
    private TextInputEditText etUsername, etPassword, etRollNumber, etStudentPassword;
    private CheckBox cbRemember;
    private MaterialButton btnLogin;

    private boolean isTeacherMode = true;
    private DatabaseHelper dbHelper;
    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(this);
        prefManager = new PreferenceManager(this);

        // Auto-login if session persists
        if (prefManager.isLoggedIn()) {
            navigateToNext();
            return;
        }

        setContentView(R.layout.activity_login);
        initViews();
        setupTabs();
        setupLogin();
    }

    private void navigateToNext() {
        Intent intent;
        if ("teacher".equals(prefManager.getRole())) {
            intent = new Intent(this, TeacherDashboardActivity.class);
        } else {
            intent = new Intent(this, StudentDashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void initViews() {
        tabTeacher = findViewById(R.id.tabTeacher);
        tabStudent = findViewById(R.id.tabStudent);
        teacherFields = findViewById(R.id.teacherFields);
        studentFields = findViewById(R.id.studentFields);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etRollNumber = findViewById(R.id.etRollNumber);
        etStudentPassword = findViewById(R.id.etStudentPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void setupTabs() {
        tabTeacher.setOnClickListener(v -> switchToTeacher());
        tabStudent.setOnClickListener(v -> switchToStudent());
    }

    private void switchToTeacher() {
        isTeacherMode = true;
        tabTeacher.setBackgroundResource(R.drawable.bg_chip_active);
        tabTeacher.setTextColor(getColor(R.color.text_on_accent));
        tabStudent.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        tabStudent.setTextColor(getColor(R.color.text_tertiary));
        teacherFields.setVisibility(View.VISIBLE);
        studentFields.setVisibility(View.GONE);
    }

    private void switchToStudent() {
        isTeacherMode = false;
        tabStudent.setBackgroundResource(R.drawable.bg_chip_active);
        tabStudent.setTextColor(getColor(R.color.text_on_accent));
        tabTeacher.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        tabTeacher.setTextColor(getColor(R.color.text_tertiary));
        teacherFields.setVisibility(View.GONE);
        studentFields.setVisibility(View.VISIBLE);
    }

    private void setupLogin() {
        btnLogin.setOnClickListener(v -> {
            if (isTeacherMode) {
                loginAsTeacher();
            } else {
                loginAsStudent();
            }
        });
    }

    private void loginAsTeacher() {
        String username = getEditText(etUsername);
        String password = getEditText(etPassword);

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = dbHelper.authenticateTeacher(username, password);
        if (user != null) {
            prefManager.createLoginSession(user.getUsername(), user.getRole(), user.getUserId());
            prefManager.setRememberMe(cbRemember.isChecked());

            Intent intent = new Intent(this, TeacherDashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void loginAsStudent() {
        String rollNo = getEditText(etRollNumber);
        String password = getEditText(etStudentPassword);

        if (rollNo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Student student = dbHelper.authenticateStudent(rollNo, password);
        if (student != null) {
            prefManager.createStudentSession(rollNo, student.getStudentId());
            prefManager.setRememberMe(cbRemember.isChecked());

            Intent intent = new Intent(this, StudentDashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        } else {
            Toast.makeText(this, "Invalid roll number or password", Toast.LENGTH_SHORT).show();
        }
    }

    private String getEditText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
