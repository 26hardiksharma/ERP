package com.example.sl_erp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sl_erp.R;
import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> students;
    private List<Student> studentsFiltered;
    private final OnStudentClickListener listener;
    private final DatabaseHelper dbHelper;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }

    public StudentAdapter(List<Student> students, OnStudentClickListener listener,
                          DatabaseHelper dbHelper) {
        this.students = students;
        this.studentsFiltered = new ArrayList<>(students);
        this.listener = listener;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentsFiltered.get(position);
        holder.bind(student);
    }

    @Override
    public int getItemCount() {
        return studentsFiltered.size();
    }

    /**
     * Filter students by search query.
     */
    public void filter(String query) {
        studentsFiltered.clear();
        if (query == null || query.trim().isEmpty()) {
            studentsFiltered.addAll(students);
        } else {
            String lower = query.toLowerCase().trim();
            for (Student s : students) {
                if (s.getName().toLowerCase().contains(lower) ||
                        s.getRollNumber().toLowerCase().contains(lower)) {
                    studentsFiltered.add(s);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Filter students by class section.
     */
    public void filterByClass(String classSection) {
        studentsFiltered.clear();
        if (classSection == null || classSection.isEmpty() || classSection.equals("All")) {
            studentsFiltered.addAll(students);
        } else {
            for (Student s : students) {
                if (s.getClassSection().equals(classSection)) {
                    studentsFiltered.add(s);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Update the full dataset.
     */
    public void updateData(List<Student> newStudents) {
        this.students = newStudents;
        this.studentsFiltered = new ArrayList<>(newStudents);
        notifyDataSetChanged();
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvInitial, tvStudentName, tvRollNo, tvClass, tvGrade, tvAverage;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvRollNo = itemView.findViewById(R.id.tvRollNo);
            tvClass = itemView.findViewById(R.id.tvClass);
            tvGrade = itemView.findViewById(R.id.tvGrade);
            tvAverage = itemView.findViewById(R.id.tvAverage);
        }

        void bind(Student student) {
            // Name & initial
            tvStudentName.setText(student.getName());
            String initial = student.getName().substring(0, 1).toUpperCase();
            tvInitial.setText(initial);

            // Roll & class
            tvRollNo.setText("Roll: " + student.getRollNumber());
            tvClass.setText(student.getClassSection());

            // Marks (fetch from DB)
            Marks marks = dbHelper.getMarksByStudentId(student.getStudentId());
            if (marks != null) {
                tvGrade.setText(marks.getGrade());
                tvAverage.setText(String.format("%.0f%%", marks.getAverage()));

                // Color the grade
                int gradeColor;
                switch (marks.getGrade()) {
                    case "A+": gradeColor = R.color.grade_a_plus; break;
                    case "A":  gradeColor = R.color.grade_a; break;
                    case "B":  gradeColor = R.color.grade_b; break;
                    case "C":  gradeColor = R.color.grade_c; break;
                    case "D":  gradeColor = R.color.grade_d; break;
                    default:   gradeColor = R.color.grade_f; break;
                }
                tvGrade.setTextColor(itemView.getContext().getColor(gradeColor));
            } else {
                tvGrade.setText("—");
                tvAverage.setText("N/A");
                tvGrade.setTextColor(itemView.getContext().getColor(R.color.text_tertiary));
            }

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(student);
                }
            });
        }
    }
}
