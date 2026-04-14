package com.example.sl_erp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Announcement;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.utils.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentDashboardActivity extends AppCompatActivity {

    private TextView tvStudentName, tvGrade, tvResultStatus, tvAverage, tvTotal, tvAttendance;
    private LinearLayout cardProfile, cardResults, cardAnalytics, subjectMarksContainer;
    private LinearLayout studentAnnouncementsContainer, emptyStudentAnnouncementsView;
    private ImageView btnLogout;

    private DatabaseHelper dbHelper;
    private PreferenceManager prefManager;
    private Student currentStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        dbHelper = DatabaseHelper.getInstance(this);
        prefManager = new PreferenceManager(this);

        initViews();
        setupNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentData();
        loadAnnouncements();
    }

    private void initViews() {
        tvStudentName = findViewById(R.id.tvStudentName);
        tvGrade = findViewById(R.id.tvGrade);
        tvResultStatus = findViewById(R.id.tvResultStatus);
        tvAverage = findViewById(R.id.tvAverage);
        tvTotal = findViewById(R.id.tvTotal);
        tvAttendance = findViewById(R.id.tvAttendance);
        cardProfile = findViewById(R.id.cardProfile);
        cardResults = findViewById(R.id.cardResults);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        subjectMarksContainer = findViewById(R.id.subjectMarksContainer);
        studentAnnouncementsContainer = findViewById(R.id.studentAnnouncementsContainer);
        emptyStudentAnnouncementsView = findViewById(R.id.emptyStudentAnnouncementsView);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadStudentData() {
        int studentId = prefManager.getStudentId();
        if (studentId > 0) {
            currentStudent = dbHelper.getStudentById(studentId);
        }
        if (currentStudent == null) {
            String rollNumber = prefManager.getUsername();
            currentStudent = dbHelper.getStudentByRollNumber(rollNumber);
        }

        if (currentStudent != null) {
            tvStudentName.setText(currentStudent.getName());

            Marks marks = dbHelper.getMarksByStudentId(currentStudent.getStudentId());
            if (marks != null) {
                tvGrade.setText(marks.getGrade());
                tvResultStatus.setText(marks.getResultStatus());
                tvAverage.setText(String.format("%.0f%%", marks.getAverage()));
                tvTotal.setText(marks.getTotal() + "/500");
                tvAttendance.setText(marks.getAttendance() + "%");

                if ("PASS".equals(marks.getResultStatus())) {
                    tvResultStatus.setBackgroundResource(R.drawable.bg_badge_pass);
                    tvResultStatus.setTextColor(getColor(R.color.success));
                } else {
                    tvResultStatus.setBackgroundResource(R.drawable.bg_badge_fail);
                    tvResultStatus.setTextColor(getColor(R.color.error));
                }
            } else {
                tvGrade.setText("—");
                tvResultStatus.setText("No data");
                tvAverage.setText("—");
                tvTotal.setText("—");
                tvAttendance.setText("—");
            }
        }
    }

    private void loadAnnouncements() {
        if (currentStudent == null) return;

        String classSection = currentStudent.getClassSection();
        List<Announcement> announcements = dbHelper.getAnnouncementsByClass(classSection);

        // Remove all dynamic announcement cards (keep the empty view)
        for (int i = studentAnnouncementsContainer.getChildCount() - 1; i >= 0; i--) {
            View child = studentAnnouncementsContainer.getChildAt(i);
            if (child.getId() != R.id.emptyStudentAnnouncementsView) {
                studentAnnouncementsContainer.removeViewAt(i);
            }
        }

        if (announcements.isEmpty()) {
            emptyStudentAnnouncementsView.setVisibility(View.VISIBLE);
        } else {
            emptyStudentAnnouncementsView.setVisibility(View.GONE);

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

            for (Announcement a : announcements) {
                View card = createAnnouncementCard(a, sdf);
                studentAnnouncementsContainer.addView(card,
                        studentAnnouncementsContainer.getChildCount());
            }
        }
    }

    private View createAnnouncementCard(Announcement a, SimpleDateFormat sdf) {
        // Card container
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(8);
        card.setLayoutParams(cardParams);

        // Header row: class badge + timestamp
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);

        // Class badge
        TextView classBadge = new TextView(this);
        classBadge.setText(a.getClassSection());
        classBadge.setTextSize(10);
        classBadge.setTextColor(getColor(R.color.accent_secondary));
        classBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        classBadge.setBackgroundResource(R.drawable.bg_chip);
        classBadge.setPadding(dp(10), dp(4), dp(10), dp(4));

        // Timestamp
        TextView time = new TextView(this);
        time.setText(sdf.format(new Date(a.getTimestamp())));
        time.setTextSize(11);
        time.setTextColor(getColor(R.color.text_tertiary));
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        timeParams.leftMargin = dp(10);
        time.setLayoutParams(timeParams);

        header.addView(classBadge);
        header.addView(time);
        card.addView(header);

        // Title
        TextView title = new TextView(this);
        title.setText(a.getTitle());
        title.setTextSize(14);
        title.setTextColor(getColor(R.color.text_primary));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(10);
        title.setLayoutParams(titleParams);
        card.addView(title);

        // Message
        TextView msg = new TextView(this);
        msg.setText(a.getMessage());
        msg.setTextSize(13);
        msg.setTextColor(getColor(R.color.text_secondary));
        msg.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        msgParams.topMargin = dp(4);
        msg.setLayoutParams(msgParams);
        card.addView(msg);

        return card;
    }

    private void setupNavigation() {
        cardProfile.setOnClickListener(v -> {
            if (currentStudent != null) {
                Intent intent = new Intent(this, StudentDetailActivity.class);
                intent.putExtra("student_id", currentStudent.getStudentId());
                intent.putExtra("is_student_view", true);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        cardResults.setOnClickListener(v -> {
            if (currentStudent != null) {
                Intent intent = new Intent(this, StudentDetailActivity.class);
                intent.putExtra("student_id", currentStudent.getStudentId());
                intent.putExtra("is_student_view", true);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        cardAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(this, AnalyticsActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this, R.style.Theme_SLERP)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        prefManager.logout();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
