package com.example.sl_erp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddStudentActivity extends AppCompatActivity {

    private LinearLayout step1Container, step2Container;
    private ProgressBar progressBar;
    private TextView tvStepLabel, tvStepName, tvTitle;
    private MaterialButton btnNextAction, btnBackAction;
    private ImageView btnBackToolbar;

    // Step 1 fields
    private TextInputEditText etName, etRollNumber, etClassSection, etAge, etContact;
    private AutoCompleteTextView spinnerGender;

    // Step 2 fields
    private TextInputEditText etSubject1, etSubject2, etSubject3, etSubject4, etSubject5;
    private TextInputEditText etAttendance, etRemarks;

    private int currentStep = 1;
    private boolean isEditMode = false;
    private int editStudentId = -1;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupGenderDropdown();
        checkEditMode();
        setupButtons();
        updateStepUI();
    }

    private void initViews() {
        step1Container = findViewById(R.id.step1Container);
        step2Container = findViewById(R.id.step2Container);
        progressBar = findViewById(R.id.progressBar);
        tvStepLabel = findViewById(R.id.tvStepLabel);
        tvStepName = findViewById(R.id.tvStepName);
        tvTitle = findViewById(R.id.tvTitle);

        // Bottom buttons (MaterialButton IDs)
        btnNextAction = findViewById(R.id.btnNext);
        btnBackAction = findViewById(R.id.btnBackAction);
        btnBackToolbar = findViewById(R.id.btnBackToolbar);

        etName = findViewById(R.id.etName);
        etRollNumber = findViewById(R.id.etRollNumber);
        etClassSection = findViewById(R.id.etClassSection);
        etAge = findViewById(R.id.etAge);
        etContact = findViewById(R.id.etContact);
        spinnerGender = findViewById(R.id.spinnerGender);

        etSubject1 = findViewById(R.id.etSubject1);
        etSubject2 = findViewById(R.id.etSubject2);
        etSubject3 = findViewById(R.id.etSubject3);
        etSubject4 = findViewById(R.id.etSubject4);
        etSubject5 = findViewById(R.id.etSubject5);
        etAttendance = findViewById(R.id.etAttendance);
        etRemarks = findViewById(R.id.etRemarks);
    }

    private void setupGenderDropdown() {
        String[] genders = getResources().getStringArray(R.array.gender_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, genders);
        spinnerGender.setAdapter(adapter);
    }

    private void checkEditMode() {
        editStudentId = getIntent().getIntExtra("student_id", -1);
        if (editStudentId > 0) {
            isEditMode = true;
            tvTitle.setText(R.string.edit_student_title);
            loadStudentData();
        }
    }

    private void loadStudentData() {
        Student student = dbHelper.getStudentById(editStudentId);
        if (student != null) {
            etName.setText(student.getName());
            etRollNumber.setText(student.getRollNumber());
            etClassSection.setText(student.getClassSection());
            etAge.setText(String.valueOf(student.getAge()));
            spinnerGender.setText(student.getGender(), false);
            etContact.setText(student.getContact());

            Marks marks = dbHelper.getMarksByStudentId(editStudentId);
            if (marks != null) {
                etSubject1.setText(String.valueOf(marks.getSubject1()));
                etSubject2.setText(String.valueOf(marks.getSubject2()));
                etSubject3.setText(String.valueOf(marks.getSubject3()));
                etSubject4.setText(String.valueOf(marks.getSubject4()));
                etSubject5.setText(String.valueOf(marks.getSubject5()));
                etAttendance.setText(String.valueOf(marks.getAttendance()));
                etRemarks.setText(marks.getRemarks());
            }
        }
    }

    private void setupButtons() {
        btnNextAction.setOnClickListener(v -> {
            if (currentStep == 1) {
                if (validateStep1()) {
                    currentStep = 2;
                    updateStepUI();
                }
            } else {
                if (validateStep2()) {
                    saveStudent();
                }
            }
        });

        btnBackAction.setOnClickListener(v -> {
            if (currentStep == 2) {
                currentStep = 1;
                updateStepUI();
            }
        });

        // Toolbar back button
        btnBackToolbar.setOnClickListener(v -> onBackPressed());
    }

    @Override
    public void onBackPressed() {
        if (currentStep == 2) {
            currentStep = 1;
            updateStepUI();
        } else {
            super.onBackPressed();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void updateStepUI() {
        if (currentStep == 1) {
            step1Container.setVisibility(View.VISIBLE);
            step2Container.setVisibility(View.GONE);
            progressBar.setProgress(50);
            tvStepLabel.setText("Step 1 of 2");
            tvStepName.setText(R.string.step_personal);
            btnBackAction.setVisibility(View.INVISIBLE);
            btnNextAction.setText(R.string.btn_next);
            btnNextAction.setIconResource(R.drawable.ic_arrow_forward);
        } else {
            step1Container.setVisibility(View.GONE);
            step2Container.setVisibility(View.VISIBLE);
            progressBar.setProgress(100);
            tvStepLabel.setText("Step 2 of 2");
            tvStepName.setText(R.string.step_academic);
            btnBackAction.setVisibility(View.VISIBLE);
            btnNextAction.setText(R.string.btn_save);
            btnNextAction.setIcon(null);
        }
    }

    private boolean validateStep1() {
        String name = getEditText(etName);
        String roll = getEditText(etRollNumber);
        String cls = getEditText(etClassSection);
        String ageStr = getEditText(etAge);
        String gender = spinnerGender.getText().toString().trim();
        String contact = getEditText(etContact);

        if (ValidationUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(roll)) {
            etRollNumber.setError("Roll number is required");
            etRollNumber.requestFocus();
            return false;
        }
        // Check unique roll number
        if (isEditMode) {
            if (dbHelper.isRollNumberExistsForOther(roll, editStudentId)) {
                etRollNumber.setError("Roll number already exists");
                etRollNumber.requestFocus();
                return false;
            }
        } else {
            if (dbHelper.isRollNumberExists(roll)) {
                etRollNumber.setError("Roll number already exists");
                etRollNumber.requestFocus();
                return false;
            }
        }
        if (ValidationUtils.isEmpty(cls)) {
            etClassSection.setError("Class/Section is required");
            etClassSection.requestFocus();
            return false;
        }
        if (!ValidationUtils.isValidAge(ageStr)) {
            etAge.setError("Enter valid age (5-30)");
            etAge.requestFocus();
            return false;
        }
        if (ValidationUtils.isEmpty(gender)) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (ValidationUtils.isEmpty(contact)) {
            etContact.setError("Contact is required");
            etContact.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateStep2() {
        TextInputEditText[] subjectFields = {etSubject1, etSubject2, etSubject3, etSubject4, etSubject5};
        String[] subjectNames = {"Mathematics", "Science", "English", "History", "Computer Science"};

        for (int i = 0; i < subjectFields.length; i++) {
            String val = getEditText(subjectFields[i]);
            if (!ValidationUtils.isValidMarks(val)) {
                subjectFields[i].setError(subjectNames[i] + ": Enter 0-100");
                subjectFields[i].requestFocus();
                return false;
            }
        }

        String attendance = getEditText(etAttendance);
        if (!ValidationUtils.isValidAttendance(attendance)) {
            etAttendance.setError("Enter 0-100");
            etAttendance.requestFocus();
            return false;
        }

        return true;
    }

    private void saveStudent() {
        // Build student
        Student student = new Student(
                getEditText(etName),
                getEditText(etRollNumber),
                getEditText(etClassSection),
                ValidationUtils.parseIntSafe(getEditText(etAge)),
                spinnerGender.getText().toString().trim(),
                getEditText(etContact)
        );

        // Build marks
        Marks marks = new Marks(
                0, // studentId set below
                ValidationUtils.parseIntSafe(getEditText(etSubject1)),
                ValidationUtils.parseIntSafe(getEditText(etSubject2)),
                ValidationUtils.parseIntSafe(getEditText(etSubject3)),
                ValidationUtils.parseIntSafe(getEditText(etSubject4)),
                ValidationUtils.parseIntSafe(getEditText(etSubject5)),
                ValidationUtils.parseIntSafe(getEditText(etAttendance)),
                getEditText(etRemarks)
        );

        if (isEditMode) {
            student.setStudentId(editStudentId);
            dbHelper.updateStudent(student);

            marks.setStudentId(editStudentId);
            // Check if marks exist, update or insert
            Marks existing = dbHelper.getMarksByStudentId(editStudentId);
            if (existing != null) {
                dbHelper.updateMarks(marks);
            } else {
                dbHelper.addMarks(marks);
            }

            Toast.makeText(this, "Student updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            long studentId = dbHelper.addStudent(student);
            if (studentId > 0) {
                marks.setStudentId((int) studentId);
                dbHelper.addMarks(marks);

                // Register student user account (roll number + "student" as default DOB password)
                String dob = "student"; // Default password for student login
                dbHelper.registerStudentUser(student.getRollNumber(), dob);

                Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error adding student", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private String getEditText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
