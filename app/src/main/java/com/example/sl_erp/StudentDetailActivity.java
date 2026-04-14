package com.example.sl_erp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.utils.FileHelper;
import com.example.sl_erp.utils.PdfHelper;
import com.google.android.material.button.MaterialButton;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvInitial, tvStudentName, tvRollClass, tvResultBadge;
    private TextView tvGrade, tvAverage, tvAttendance;
    private TextView tvAge, tvGender, tvContact;
    private TextView tvSubject1, tvSubject2, tvSubject3, tvSubject4, tvSubject5;
    private TextView tvTotal, tvRemarks;
    private MaterialButton btnEdit, btnDelete, btnShare, btnExportPdf;
    private ImageView btnBack;

    private DatabaseHelper dbHelper;
    private int studentId = -1;
    private Student student;
    private Marks marks;
    private boolean isStudentView = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        dbHelper = DatabaseHelper.getInstance(this);
        studentId = getIntent().getIntExtra("student_id", -1);
        isStudentView = getIntent().getBooleanExtra("is_student_view", false);

        initViews();
        setupActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentData();
    }

    private void initViews() {
        tvInitial = findViewById(R.id.tvInitial);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvRollClass = findViewById(R.id.tvRollClass);
        tvResultBadge = findViewById(R.id.tvResultBadge);
        tvGrade = findViewById(R.id.tvGrade);
        tvAverage = findViewById(R.id.tvAverage);
        tvAttendance = findViewById(R.id.tvAttendance);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvContact = findViewById(R.id.tvContact);
        tvSubject1 = findViewById(R.id.tvSubject1);
        tvSubject2 = findViewById(R.id.tvSubject2);
        tvSubject3 = findViewById(R.id.tvSubject3);
        tvSubject4 = findViewById(R.id.tvSubject4);
        tvSubject5 = findViewById(R.id.tvSubject5);
        tvTotal = findViewById(R.id.tvTotal);
        tvRemarks = findViewById(R.id.tvRemarks);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnShare = findViewById(R.id.btnShare);
        btnExportPdf = findViewById(R.id.btnExportPdf);
        btnBack = findViewById(R.id.btnBack);

        // Hide edit/delete for student view
        if (isStudentView) {
            btnEdit.setVisibility(android.view.View.GONE);
            btnDelete.setVisibility(android.view.View.GONE);
            // Keep Share and Export PDF visible for students
        }
    }

    private void loadStudentData() {
        if (studentId <= 0) {
            Toast.makeText(this, "Student not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        student = dbHelper.getStudentById(studentId);
        if (student == null) {
            Toast.makeText(this, "Student not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        marks = dbHelper.getMarksByStudentId(studentId);

        // Personal info
        String initial = student.getName().substring(0, 1).toUpperCase();
        tvInitial.setText(initial);
        tvStudentName.setText(student.getName());
        tvRollClass.setText("Roll: " + student.getRollNumber() + " • Class: " + student.getClassSection());
        tvAge.setText(String.valueOf(student.getAge()));
        tvGender.setText(student.getGender());
        tvContact.setText(student.getContact());

        // Academic info
        if (marks != null) {
            tvGrade.setText(marks.getGrade());
            tvAverage.setText(String.format("%.0f%%", marks.getAverage()));
            tvAttendance.setText(marks.getAttendance() + "%");

            tvResultBadge.setText(marks.getResultStatus());
            if ("PASS".equals(marks.getResultStatus())) {
                tvResultBadge.setBackgroundResource(R.drawable.bg_badge_pass);
                tvResultBadge.setTextColor(getColor(R.color.success));
            } else {
                tvResultBadge.setBackgroundResource(R.drawable.bg_badge_fail);
                tvResultBadge.setTextColor(getColor(R.color.error));
            }

            tvSubject1.setText(String.valueOf(marks.getSubject1()));
            tvSubject2.setText(String.valueOf(marks.getSubject2()));
            tvSubject3.setText(String.valueOf(marks.getSubject3()));
            tvSubject4.setText(String.valueOf(marks.getSubject4()));
            tvSubject5.setText(String.valueOf(marks.getSubject5()));
            tvTotal.setText(marks.getTotal() + " / 500");
            tvRemarks.setText(marks.getRemarks() != null && !marks.getRemarks().isEmpty()
                    ? marks.getRemarks() : "—");
        } else {
            tvGrade.setText("—");
            tvAverage.setText("—");
            tvAttendance.setText("—");
            tvResultBadge.setText("N/A");
            tvSubject1.setText("—");
            tvSubject2.setText("—");
            tvSubject3.setText("—");
            tvSubject4.setText("—");
            tvSubject5.setText("—");
            tvTotal.setText("—");
            tvRemarks.setText("—");
        }
    }

    private void setupActions() {
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddStudentActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this, R.style.Theme_SLERP)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_msg)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        dbHelper.deleteMarksByStudentId(studentId);
                        dbHelper.deleteStudent(studentId);
                        Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        btnShare.setOnClickListener(v -> {
            // Export file
            FileHelper.exportStudentReport(this, student, marks);

            // Share via implicit intent
            String shareText = FileHelper.generateShareText(student, marks);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Student Report - " + student.getName());
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share Report"));
        });

        btnExportPdf.setOnClickListener(v -> {
            if (student == null) {
                Toast.makeText(this, "Student data not available", Toast.LENGTH_SHORT).show();
                return;
            }
            java.io.File pdfFile = PdfHelper.generateGradeReport(this, student, marks);
            if (pdfFile != null) {
                Toast.makeText(this, "PDF report generated", Toast.LENGTH_SHORT).show();
                PdfHelper.openPdf(this, pdfFile);
            } else {
                Toast.makeText(this, "Failed to generate PDF", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
