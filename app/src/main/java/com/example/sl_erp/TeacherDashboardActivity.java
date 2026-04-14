package com.example.sl_erp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Announcement;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.utils.PdfHelper;
import com.example.sl_erp.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TeacherDashboardActivity extends AppCompatActivity {

    private TextView tvTeacherName, tvTotalStudents, tvClassAvg, tvPassRate;
    private LinearLayout cardAddStudent, cardViewStudents, cardAnalytics, cardExportReport;
    private LinearLayout announcementsContainer, emptyAnnouncementsView;
    private MaterialButton btnNewAnnouncement;
    private FloatingActionButton fabAddStudent;
    private ImageView btnLogout;

    private DatabaseHelper dbHelper;
    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        dbHelper = DatabaseHelper.getInstance(this);
        prefManager = new PreferenceManager(this);

        initViews();
        setupNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStats();
        loadAnnouncements();
    }

    private void initViews() {
        tvTeacherName = findViewById(R.id.tvTeacherName);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvClassAvg = findViewById(R.id.tvClassAvg);
        tvPassRate = findViewById(R.id.tvPassRate);
        cardAddStudent = findViewById(R.id.cardAddStudent);
        cardViewStudents = findViewById(R.id.cardViewStudents);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        cardExportReport = findViewById(R.id.cardExportReport);
        announcementsContainer = findViewById(R.id.announcementsContainer);
        emptyAnnouncementsView = findViewById(R.id.emptyAnnouncementsView);
        btnNewAnnouncement = findViewById(R.id.btnNewAnnouncement);
        fabAddStudent = findViewById(R.id.fabAddStudent);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void refreshStats() {
        // Teacher name
        String username = prefManager.getUsername();
        tvTeacherName.setText(username != null && !username.isEmpty() ? username : "Teacher");

        // Stats
        int totalStudents = dbHelper.getStudentCount();
        tvTotalStudents.setText(String.valueOf(totalStudents));

        if (totalStudents > 0) {
            double classAvg = dbHelper.getClassAverage();
            tvClassAvg.setText(String.format("%.0f%%", classAvg));

            int passCount = dbHelper.getPassCount();
            int totalWithMarks = passCount + dbHelper.getFailCount();
            if (totalWithMarks > 0) {
                double passRate = (passCount * 100.0) / totalWithMarks;
                tvPassRate.setText(String.format("%.0f%%", passRate));
            } else {
                tvPassRate.setText("N/A");
            }
        } else {
            tvClassAvg.setText("0%");
            tvPassRate.setText("0%");
        }
    }

    private void loadAnnouncements() {
        List<Announcement> announcements = dbHelper.getAllAnnouncements();

        // Remove all dynamic announcement cards (keep the empty view)
        for (int i = announcementsContainer.getChildCount() - 1; i >= 0; i--) {
            View child = announcementsContainer.getChildAt(i);
            if (child.getId() != R.id.emptyAnnouncementsView) {
                announcementsContainer.removeViewAt(i);
            }
        }

        if (announcements.isEmpty()) {
            emptyAnnouncementsView.setVisibility(View.VISIBLE);
        } else {
            emptyAnnouncementsView.setVisibility(View.GONE);

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

            for (Announcement a : announcements) {
                View card = createAnnouncementCard(a, sdf, true);
                announcementsContainer.addView(card, announcementsContainer.getChildCount());
            }
        }
    }

    private View createAnnouncementCard(Announcement a, SimpleDateFormat sdf, boolean showDelete) {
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

        // Header row: class badge + timestamp + delete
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

        // Delete button for teachers
        if (showDelete) {
            ImageView deleteBtn = new ImageView(this);
            deleteBtn.setImageResource(R.drawable.ic_delete);
            deleteBtn.setColorFilter(getColor(R.color.text_tertiary));
            LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(dp(28), dp(28));
            deleteBtn.setLayoutParams(delParams);
            deleteBtn.setPadding(dp(4), dp(4), dp(4), dp(4));
            deleteBtn.setBackground(null);
            deleteBtn.setOnClickListener(v -> {
                new AlertDialog.Builder(this, R.style.Theme_SLERP)
                        .setTitle("Delete Announcement")
                        .setMessage("Remove this announcement?")
                        .setPositiveButton("Delete", (d, w) -> {
                            dbHelper.deleteAnnouncement(a.getId());
                            loadAnnouncements();
                        })
                        .setNegativeButton(getString(R.string.cancel), null)
                        .show();
            });
            header.addView(deleteBtn);
        }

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

    private void showNewAnnouncementDialog() {
        List<String> classes = dbHelper.getAllClassSections();
        if (classes.isEmpty()) {
            Toast.makeText(this, "No classes found. Add students first.", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_new_announcement, null);
        Spinner spinnerClass = dialogView.findViewById(R.id.spinnerClass);
        TextInputEditText etTitle = dialogView.findViewById(R.id.etAnnouncementTitle);
        TextInputEditText etMessage = dialogView.findViewById(R.id.etAnnouncementMessage);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, classes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(adapter);

        new AlertDialog.Builder(this, R.style.Theme_SLERP)
                .setTitle(R.string.new_announcement)
                .setView(dialogView)
                .setPositiveButton(R.string.announcement_post, (dialog, which) -> {
                    String selectedClass = spinnerClass.getSelectedItem() != null
                            ? spinnerClass.getSelectedItem().toString() : "";
                    String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
                    String message = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";

                    if (selectedClass.isEmpty() || title.isEmpty() || message.isEmpty()) {
                        Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Announcement announcement = new Announcement(
                            selectedClass, title, message, System.currentTimeMillis());
                    long result = dbHelper.addAnnouncement(announcement);

                    if (result > 0) {
                        Toast.makeText(this, "Announcement posted to " + selectedClass,
                                Toast.LENGTH_SHORT).show();
                        loadAnnouncements();
                    } else {
                        Toast.makeText(this, "Failed to post announcement", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void setupNavigation() {
        cardAddStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, AddStudentActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        fabAddStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, AddStudentActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        cardViewStudents.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentListActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        cardAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(this, AnalyticsActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        cardExportReport.setOnClickListener(v -> {
            List<Student> students = dbHelper.getAllStudents();
            if (students.isEmpty()) {
                Toast.makeText(this, "No students to export", Toast.LENGTH_SHORT).show();
                return;
            }

            // Build marks list in the same order as students
            List<Marks> marksList = new ArrayList<>();
            for (Student s : students) {
                marksList.add(dbHelper.getMarksByStudentId(s.getStudentId()));
            }

            File pdfFile = PdfHelper.generateAllStudentsReport(this, students, marksList);
            if (pdfFile != null) {
                Toast.makeText(this, "Report generated successfully", Toast.LENGTH_SHORT).show();
                PdfHelper.openPdf(this, pdfFile);
            } else {
                Toast.makeText(this, "Failed to generate report", Toast.LENGTH_SHORT).show();
            }
        });

        btnNewAnnouncement.setOnClickListener(v -> showNewAnnouncementDialog());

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
