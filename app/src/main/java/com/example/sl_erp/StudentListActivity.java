package com.example.sl_erp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sl_erp.adapters.StudentAdapter;
import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Student;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class StudentListActivity extends AppCompatActivity implements StudentAdapter.OnStudentClickListener {

    private RecyclerView rvStudents;
    private EditText etSearch;
    private LinearLayout emptyState, chipContainer;
    private TextView tvStudentCount;
    private FloatingActionButton fabAddStudent;
    private ImageView btnBack;

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupRecyclerView();
        setupSearch();
        setupNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void initViews() {
        rvStudents = findViewById(R.id.rvStudents);
        etSearch = findViewById(R.id.etSearch);
        emptyState = findViewById(R.id.emptyState);
        chipContainer = findViewById(R.id.chipContainer);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        fabAddStudent = findViewById(R.id.fabAddStudent);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        List<Student> students = dbHelper.getAllStudents();
        adapter = new StudentAdapter(students, this, dbHelper);
        rvStudents.setAdapter(adapter);
        updateUI(students.size());
        buildFilterChips();
    }

    private void refreshData() {
        List<Student> students;
        if ("All".equals(currentFilter)) {
            students = dbHelper.getAllStudents();
        } else {
            students = dbHelper.getStudentsByClass(currentFilter);
        }
        adapter.updateData(students);
        updateUI(students.size());
        buildFilterChips();
    }

    private void updateUI(int count) {
        tvStudentCount.setText(String.valueOf(count));
        if (count == 0) {
            emptyState.setVisibility(View.VISIBLE);
            rvStudents.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvStudents.setVisibility(View.VISIBLE);
        }
    }

    private void buildFilterChips() {
        chipContainer.removeAllViews();

        // "All" chip
        addChip("All", "All".equals(currentFilter));

        // Class chips from DB
        List<String> classes = dbHelper.getAllClassSections();
        for (String cls : classes) {
            addChip(cls, cls.equals(currentFilter));
        }
    }

    private void addChip(String label, boolean active) {
        TextView chip = new TextView(this);
        chip.setText(label);
        chip.setTextSize(13);
        chip.setPadding(dpToPx(18), dpToPx(8), dpToPx(18), dpToPx(8));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dpToPx(34));
        params.setMarginEnd(dpToPx(8));
        chip.setLayoutParams(params);
        chip.setGravity(android.view.Gravity.CENTER);

        if (active) {
            chip.setBackgroundResource(R.drawable.bg_chip_active);
            chip.setTextColor(getColor(R.color.text_on_accent));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setTextColor(getColor(R.color.text_tertiary));
        }

        chip.setOnClickListener(v -> {
            currentFilter = label;
            refreshData();
        });

        chipContainer.addView(chip);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
                updateUI(adapter.getItemCount());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupNavigation() {
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        fabAddStudent.setOnClickListener(v -> {
            startActivity(new Intent(this, AddStudentActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    public void onStudentClick(Student student) {
        Intent intent = new Intent(this, StudentDetailActivity.class);
        intent.putExtra("student_id", student.getStudentId());
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
