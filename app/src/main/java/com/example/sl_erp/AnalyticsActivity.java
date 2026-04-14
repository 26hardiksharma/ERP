package com.example.sl_erp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.sl_erp.database.DatabaseHelper;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private TextView tvMean, tvMedian, tvMode, tvStdDev, tvMin, tvMax;
    private TextView tvInsightAvg, tvInsightTop, tvInsightWeak;
    private TextView tabBar, tabPie, tabLine, tabHistogram;
    private TextView tvChartPlaceholder;
    private FrameLayout chartContainer;
    private ImageView btnBack;

    private DatabaseHelper dbHelper;
    private List<Marks> allMarks;
    private List<Student> allStudents;

    // Chart color palette (matches our dark theme accents)
    private int colorAccentPrimary;
    private int colorAccentSecondary;
    private int colorSuccess;
    private int colorWarning;
    private int colorError;
    private int colorGradeAPlus;
    private int colorGradeA;
    private int colorGradeB;
    private int colorGradeC;
    private int colorGradeD;
    private int colorGradeF;
    private int colorTextPrimary;
    private int colorTextTertiary;
    private int colorBgCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        dbHelper = DatabaseHelper.getInstance(this);
        initColors();
        initViews();
        setupChartTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        loadStats();
        showBarChart(); // Default chart
    }

    private void initColors() {
        colorAccentPrimary = ContextCompat.getColor(this, R.color.accent_primary);
        colorAccentSecondary = ContextCompat.getColor(this, R.color.accent_secondary);
        colorSuccess = ContextCompat.getColor(this, R.color.success);
        colorWarning = ContextCompat.getColor(this, R.color.warning);
        colorError = ContextCompat.getColor(this, R.color.error);
        colorGradeAPlus = ContextCompat.getColor(this, R.color.grade_a_plus);
        colorGradeA = ContextCompat.getColor(this, R.color.grade_a);
        colorGradeB = ContextCompat.getColor(this, R.color.grade_b);
        colorGradeC = ContextCompat.getColor(this, R.color.grade_c);
        colorGradeD = ContextCompat.getColor(this, R.color.grade_d);
        colorGradeF = ContextCompat.getColor(this, R.color.grade_f);
        colorTextPrimary = ContextCompat.getColor(this, R.color.text_primary);
        colorTextTertiary = ContextCompat.getColor(this, R.color.text_tertiary);
        colorBgCard = ContextCompat.getColor(this, R.color.bg_card);
    }

    private void initViews() {
        tvMean = findViewById(R.id.tvMean);
        tvMedian = findViewById(R.id.tvMedian);
        tvMode = findViewById(R.id.tvMode);
        tvStdDev = findViewById(R.id.tvStdDev);
        tvMin = findViewById(R.id.tvMin);
        tvMax = findViewById(R.id.tvMax);
        tvInsightAvg = findViewById(R.id.tvInsightAvg);
        tvInsightTop = findViewById(R.id.tvInsightTop);
        tvInsightWeak = findViewById(R.id.tvInsightWeak);
        tabBar = findViewById(R.id.tabBar);
        tabPie = findViewById(R.id.tabPie);
        tabLine = findViewById(R.id.tabLine);
        tabHistogram = findViewById(R.id.tabHistogram);
        tvChartPlaceholder = findViewById(R.id.tvChartPlaceholder);
        chartContainer = findViewById(R.id.chartContainer);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadData() {
        allMarks = dbHelper.getAllMarks();
        allStudents = dbHelper.getAllStudents();
    }

    private void loadStats() {
        List<Double> averages = dbHelper.getAllAverages();

        if (averages.isEmpty()) {
            tvMean.setText("—");
            tvMedian.setText("—");
            tvMode.setText("—");
            tvStdDev.setText("—");
            tvMin.setText("—");
            tvMax.setText("—");
            tvInsightAvg.setText("—");
            tvInsightTop.setText("—");
            tvInsightWeak.setText("0");
            return;
        }

        // Mean
        double sum = 0;
        for (double avg : averages) sum += avg;
        double mean = sum / averages.size();
        tvMean.setText(String.format("%.1f", mean));

        // Median
        List<Double> sorted = new ArrayList<>(averages);
        Collections.sort(sorted);
        double median;
        int size = sorted.size();
        if (size % 2 == 0) {
            median = (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            median = sorted.get(size / 2);
        }
        tvMedian.setText(String.format("%.1f", median));

        // Mode
        Map<Integer, Integer> freqMap = new HashMap<>();
        for (double avg : averages) {
            int rounded = (int) Math.round(avg);
            freqMap.put(rounded, freqMap.getOrDefault(rounded, 0) + 1);
        }
        int modeValue = 0;
        int maxFreq = 0;
        for (Map.Entry<Integer, Integer> entry : freqMap.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                modeValue = entry.getKey();
            }
        }
        tvMode.setText(String.valueOf(modeValue));

        // Standard Deviation
        double varianceSum = 0;
        for (double avg : averages) {
            varianceSum += Math.pow(avg - mean, 2);
        }
        double stdDev = Math.sqrt(varianceSum / averages.size());
        tvStdDev.setText(String.format("%.1f", stdDev));

        // Min / Max
        tvMin.setText(String.format("%.0f", sorted.get(0)));
        tvMax.setText(String.format("%.0f", sorted.get(sorted.size() - 1)));

        // Insights
        tvInsightAvg.setText(String.format("%.1f%%", mean));

        int topStudentId = dbHelper.getTopScorerStudentId();
        if (topStudentId > 0) {
            Student topStudent = dbHelper.getStudentById(topStudentId);
            if (topStudent != null) {
                tvInsightTop.setText(topStudent.getName());
            } else {
                tvInsightTop.setText("—");
            }
        } else {
            tvInsightTop.setText("—");
        }

        int weakCount = dbHelper.getWeakStudentCount();
        tvInsightWeak.setText(String.valueOf(weakCount));
    }

    // ══════════════════════════════════════════════
    //  CHART TAB SWITCHING
    // ══════════════════════════════════════════════

    private void setupChartTabs() {
        TextView[] tabs = {tabBar, tabPie, tabLine, tabHistogram};

        tabBar.setOnClickListener(v -> {
            activateTab(tabs, tabBar);
            showBarChart();
        });
        tabPie.setOnClickListener(v -> {
            activateTab(tabs, tabPie);
            showPieChart();
        });
        tabLine.setOnClickListener(v -> {
            activateTab(tabs, tabLine);
            showLineChart();
        });
        tabHistogram.setOnClickListener(v -> {
            activateTab(tabs, tabHistogram);
            showHistogramChart();
        });

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void activateTab(TextView[] tabs, TextView activeTab) {
        for (TextView t : tabs) {
            t.setBackgroundResource(R.drawable.bg_chip);
            t.setTextColor(colorTextTertiary);
        }
        activeTab.setBackgroundResource(R.drawable.bg_chip_active);
        activeTab.setTextColor(ContextCompat.getColor(this, R.color.text_on_accent));
    }

    // ══════════════════════════════════════════════
    //  BAR CHART — Student Averages
    // ══════════════════════════════════════════════

    private void showBarChart() {
        chartContainer.removeAllViews();

        if (allMarks.isEmpty()) {
            showPlaceholder("Add students to see the bar chart");
            return;
        }
        tvChartPlaceholder.setVisibility(View.GONE);

        BarChart barChart = new BarChart(this);
        chartContainer.addView(barChart, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        List<Integer> barColors = new ArrayList<>();

        for (int i = 0; i < allMarks.size(); i++) {
            Marks m = allMarks.get(i);
            entries.add(new BarEntry(i, (float) m.getAverage()));
            barColors.add(getGradeColor(m.getGrade()));

            // Find student name
            Student s = findStudentById(m.getStudentId());
            labels.add(s != null ? getShortName(s.getName()) : "S" + (i + 1));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Average %");
        dataSet.setColors(barColors);
        dataSet.setValueTextColor(colorTextPrimary);
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.0f", value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChart.setData(barData);
        styleBarChart(barChart, labels);
        barChart.animateY(800);
        barChart.invalidate();
    }

    private void styleBarChart(BarChart chart, List<String> labels) {
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.getDescription().setEnabled(false);
        chart.setFitBars(true);
        chart.setExtraBottomOffset(12f);

        // X Axis
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(colorTextTertiary);
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setLabelRotationAngle(-30f);

        // Y Axis Left
        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setTextColor(colorTextTertiary);
        leftAxis.setTextSize(10f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#1AFFFFFF"));
        leftAxis.setDrawAxisLine(false);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);

        // Y Axis Right
        chart.getAxisRight().setEnabled(false);

        // Legend
        Legend legend = chart.getLegend();
        legend.setTextColor(colorTextTertiary);
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.CIRCLE);

        chart.setTouchEnabled(true);
        chart.setPinchZoom(false);
        chart.setDoubleTapToZoomEnabled(false);
    }

    // ══════════════════════════════════════════════
    //  PIE CHART — Grade Distribution
    // ══════════════════════════════════════════════

    private void showPieChart() {
        chartContainer.removeAllViews();

        if (allMarks.isEmpty()) {
            showPlaceholder("Add students to see grade distribution");
            return;
        }
        tvChartPlaceholder.setVisibility(View.GONE);

        PieChart pieChart = new PieChart(this);
        chartContainer.addView(pieChart, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        // Count grades
        Map<String, Integer> gradeCounts = new HashMap<>();
        String[] gradeOrder = {"A+", "A", "B", "C", "D", "F"};
        for (String g : gradeOrder) gradeCounts.put(g, 0);

        for (Marks m : allMarks) {
            String grade = m.getGrade();
            gradeCounts.put(grade, gradeCounts.getOrDefault(grade, 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (String grade : gradeOrder) {
            int count = gradeCounts.get(grade);
            if (count > 0) {
                entries.add(new PieEntry(count, grade));
                colors.add(getGradeColor(grade));
            }
        }

        // Add pass/fail if needed
        int passCount = dbHelper.getPassCount();
        int failCount = dbHelper.getFailCount();

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(8f);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.0f", value);
            }
        });

        PieData pieData = new PieData(dataSet);

        pieChart.setData(pieData);
        stylePieChart(pieChart);
        pieChart.animateY(800);
        pieChart.invalidate();
    }

    private void stylePieChart(PieChart chart) {
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(colorBgCard);
        chart.setHoleRadius(45f);
        chart.setTransparentCircleRadius(50f);
        chart.setTransparentCircleColor(colorBgCard);
        chart.setTransparentCircleAlpha(80);
        chart.getDescription().setEnabled(false);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);
        chart.setEntryLabelTextSize(11f);
        chart.setEntryLabelColor(Color.WHITE);
        chart.setExtraOffsets(8f, 8f, 8f, 8f);

        // Center text
        chart.setDrawCenterText(true);
        chart.setCenterText("Grades");
        chart.setCenterTextColor(colorTextPrimary);
        chart.setCenterTextSize(14f);

        // Legend
        Legend legend = chart.getLegend();
        legend.setTextColor(colorTextTertiary);
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(10f);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setXEntrySpace(12f);
    }

    // ══════════════════════════════════════════════
    //  LINE CHART — Student Performance Trend
    // ══════════════════════════════════════════════

    private void showLineChart() {
        chartContainer.removeAllViews();

        if (allMarks.isEmpty()) {
            showPlaceholder("Add students to see performance trends");
            return;
        }
        tvChartPlaceholder.setVisibility(View.GONE);

        LineChart lineChart = new LineChart(this);
        chartContainer.addView(lineChart, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        // Subject-wise averages across all students
        float avgS1 = 0, avgS2 = 0, avgS3 = 0, avgS4 = 0, avgS5 = 0;
        for (Marks m : allMarks) {
            avgS1 += m.getSubject1();
            avgS2 += m.getSubject2();
            avgS3 += m.getSubject3();
            avgS4 += m.getSubject4();
            avgS5 += m.getSubject5();
        }
        int count = allMarks.size();
        avgS1 /= count; avgS2 /= count; avgS3 /= count; avgS4 /= count; avgS5 /= count;

        // Class average line
        List<Entry> avgEntries = new ArrayList<>();
        avgEntries.add(new Entry(0, avgS1));
        avgEntries.add(new Entry(1, avgS2));
        avgEntries.add(new Entry(2, avgS3));
        avgEntries.add(new Entry(3, avgS4));
        avgEntries.add(new Entry(4, avgS5));

        LineDataSet avgDataSet = new LineDataSet(avgEntries, "Class Average");
        avgDataSet.setColor(colorAccentPrimary);
        avgDataSet.setCircleColor(colorAccentPrimary);
        avgDataSet.setCircleHoleColor(colorBgCard);
        avgDataSet.setLineWidth(2.5f);
        avgDataSet.setCircleRadius(5f);
        avgDataSet.setCircleHoleRadius(3f);
        avgDataSet.setValueTextColor(colorTextPrimary);
        avgDataSet.setValueTextSize(10f);
        avgDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        avgDataSet.setDrawFilled(true);
        avgDataSet.setFillColor(colorAccentPrimary);
        avgDataSet.setFillAlpha(25);
        avgDataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.0f", value);
            }
        });

        // If we have a top student, show their line too
        LineData lineData;
        int topId = dbHelper.getTopScorerStudentId();
        if (topId > 0 && allMarks.size() > 1) {
            Marks topMarks = dbHelper.getMarksByStudentId(topId);
            Student topStudent = dbHelper.getStudentById(topId);
            if (topMarks != null && topStudent != null) {
                List<Entry> topEntries = new ArrayList<>();
                topEntries.add(new Entry(0, topMarks.getSubject1()));
                topEntries.add(new Entry(1, topMarks.getSubject2()));
                topEntries.add(new Entry(2, topMarks.getSubject3()));
                topEntries.add(new Entry(3, topMarks.getSubject4()));
                topEntries.add(new Entry(4, topMarks.getSubject5()));

                LineDataSet topDataSet = new LineDataSet(topEntries, topStudent.getName());
                topDataSet.setColor(colorSuccess);
                topDataSet.setCircleColor(colorSuccess);
                topDataSet.setCircleHoleColor(colorBgCard);
                topDataSet.setLineWidth(2f);
                topDataSet.setCircleRadius(4f);
                topDataSet.setCircleHoleRadius(2.5f);
                topDataSet.setValueTextColor(colorSuccess);
                topDataSet.setValueTextSize(10f);
                topDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
                topDataSet.enableDashedLine(10f, 5f, 0f);
                topDataSet.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.format("%.0f", value);
                    }
                });

                lineData = new LineData(avgDataSet, topDataSet);
            } else {
                lineData = new LineData(avgDataSet);
            }
        } else {
            lineData = new LineData(avgDataSet);
        }

        lineChart.setData(lineData);
        styleLineChart(lineChart);
        lineChart.animateX(1000);
        lineChart.invalidate();
    }

    private void styleLineChart(LineChart chart) {
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setDrawGridBackground(false);
        chart.getDescription().setEnabled(false);
        chart.setExtraBottomOffset(12f);

        String[] subjects = {"Math", "Science", "English", "History", "CS"};

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(colorTextTertiary);
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(subjects));

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setTextColor(colorTextTertiary);
        leftAxis.setTextSize(10f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#1AFFFFFF"));
        leftAxis.setDrawAxisLine(false);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);

        chart.getAxisRight().setEnabled(false);

        Legend legend = chart.getLegend();
        legend.setTextColor(colorTextTertiary);
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.LINE);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);

        chart.setTouchEnabled(true);
        chart.setPinchZoom(false);
    }

    // ══════════════════════════════════════════════
    //  HISTOGRAM — Score Distribution
    // ══════════════════════════════════════════════

    private void showHistogramChart() {
        chartContainer.removeAllViews();

        if (allMarks.isEmpty()) {
            showPlaceholder("Add students to see score distribution");
            return;
        }
        tvChartPlaceholder.setVisibility(View.GONE);

        BarChart histChart = new BarChart(this);
        chartContainer.addView(histChart, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        // Bucket averages into ranges: 0-10, 10-20, ..., 90-100
        int[] buckets = new int[10];
        for (Marks m : allMarks) {
            int bucket = Math.min((int) (m.getAverage() / 10), 9);
            buckets[bucket]++;
        }

        List<BarEntry> entries = new ArrayList<>();
        List<Integer> barColors = new ArrayList<>();
        String[] rangeLabels = {"0-10", "10-20", "20-30", "30-40", "40-50",
                "50-60", "60-70", "70-80", "80-90", "90-100"};

        for (int i = 0; i < 10; i++) {
            entries.add(new BarEntry(i, buckets[i]));
            // Color gradient from red (low) to green (high)
            if (i < 4) barColors.add(colorError);
            else if (i < 5) barColors.add(colorWarning);
            else if (i < 7) barColors.add(colorAccentSecondary);
            else if (i < 9) barColors.add(colorSuccess);
            else barColors.add(colorGradeAPlus);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Students");
        dataSet.setColors(barColors);
        dataSet.setValueTextColor(colorTextPrimary);
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return value > 0 ? String.format("%.0f", value) : "";
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);

        histChart.setData(barData);

        // Style
        histChart.setBackgroundColor(Color.TRANSPARENT);
        histChart.setDrawGridBackground(false);
        histChart.setDrawBorders(false);
        histChart.getDescription().setEnabled(false);
        histChart.setFitBars(true);
        histChart.setExtraBottomOffset(16f);

        XAxis xAxis = histChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(colorTextTertiary);
        xAxis.setTextSize(9f);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(rangeLabels));
        xAxis.setLabelRotationAngle(-45f);

        YAxis leftAxis = histChart.getAxisLeft();
        leftAxis.setTextColor(colorTextTertiary);
        leftAxis.setTextSize(10f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#1AFFFFFF"));
        leftAxis.setDrawAxisLine(false);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);

        histChart.getAxisRight().setEnabled(false);

        Legend legend = histChart.getLegend();
        legend.setTextColor(colorTextTertiary);
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.SQUARE);

        histChart.setTouchEnabled(true);
        histChart.setPinchZoom(false);
        histChart.setDoubleTapToZoomEnabled(false);
        histChart.animateY(800);
        histChart.invalidate();
    }

    // ══════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════

    private void showPlaceholder(String text) {
        chartContainer.removeAllViews();
        TextView placeholder = new TextView(this);
        placeholder.setText(text);
        placeholder.setTextColor(colorTextTertiary);
        placeholder.setTextSize(14f);
        placeholder.setGravity(android.view.Gravity.CENTER);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        chartContainer.addView(placeholder, params);
    }

    private int getGradeColor(String grade) {
        switch (grade) {
            case "A+": return colorGradeAPlus;
            case "A":  return colorGradeA;
            case "B":  return colorGradeB;
            case "C":  return colorGradeC;
            case "D":  return colorGradeD;
            default:   return colorGradeF;
        }
    }

    private Student findStudentById(int studentId) {
        for (Student s : allStudents) {
            if (s.getStudentId() == studentId) return s;
        }
        return null;
    }

    private String getShortName(String name) {
        if (name.length() <= 6) return name;
        String[] parts = name.split(" ");
        if (parts.length > 1) {
            return parts[0].substring(0, Math.min(3, parts[0].length())) + ".";
        }
        return name.substring(0, 5) + ".";
    }
}
