package com.example.sl_erp.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Generates a professional-looking PDF grade report for a student
 * using Android's built-in PdfDocument API.
 */
public class PdfHelper {

    // Page dimensions (A4 Landscape for all-students table: 842 x 595)
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int LANDSCAPE_WIDTH = 842;
    private static final int LANDSCAPE_HEIGHT = 595;

    // Brand colors
    private static final int COLOR_PRIMARY = Color.parseColor("#6C63FF");
    private static final int COLOR_PRIMARY_DARK = Color.parseColor("#4A42CC");
    private static final int COLOR_SECONDARY = Color.parseColor("#00D9FF");
    private static final int COLOR_BG_DARK = Color.parseColor("#0D1117");
    private static final int COLOR_BG_CARD = Color.parseColor("#1C2333");
    private static final int COLOR_BG_CARD_ELEVATED = Color.parseColor("#222D3D");
    private static final int COLOR_TEXT_PRIMARY = Color.parseColor("#F0F6FC");
    private static final int COLOR_TEXT_SECONDARY = Color.parseColor("#B0BAC5");
    private static final int COLOR_TEXT_TERTIARY = Color.parseColor("#6E7A88");
    private static final int COLOR_DIVIDER = Color.parseColor("#2D3748");
    private static final int COLOR_SUCCESS = Color.parseColor("#00E676");
    private static final int COLOR_ERROR = Color.parseColor("#FF5252");
    private static final int COLOR_WARNING = Color.parseColor("#FFAB40");
    private static final int COLOR_ACCENT_GRADIENT_END = Color.parseColor("#00D9FF");
    private static final int COLOR_DETAINED_BG = Color.parseColor("#33FF5252");

    // Margins
    private static final float MARGIN_LEFT = 40f;
    private static final float MARGIN_RIGHT = 40f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT;

    // Landscape margins (tighter for more table room)
    private static final float L_MARGIN = 30f;

    /**
     * Generates a PDF report, saves it, and opens a share/view intent.
     * Returns the generated File, or null on failure.
     */
    public static File generateGradeReport(Context context, Student student, Marks marks) {
        if (student == null) return null;

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // Fill entire page with dark background
        Paint bgPaint = new Paint();
        bgPaint.setColor(COLOR_BG_DARK);
        canvas.drawRect(0, 0, PAGE_WIDTH, PAGE_HEIGHT, bgPaint);

        float yPos = 0;

        // ── Header with gradient bar ──
        yPos = drawHeader(canvas, yPos);

        // ── Student Profile Card ──
        yPos = drawProfileCard(canvas, student, marks, yPos);

        // ── Personal Information Card ──
        yPos = drawPersonalInfoCard(canvas, student, yPos);

        // ── Subject Marks Table ──
        yPos = drawMarksTable(canvas, marks, yPos);

        // ── Footer ──
        drawFooter(canvas);

        document.finishPage(page);

        // Save to internal storage
        String fileName = "grade_report_" + student.getRollNumber() + ".pdf";
        File dir = new File(context.getFilesDir(), "reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            fos.close();
            document.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            document.close();
            return null;
        }
    }

    // ══════════════════════════════════════════════════════════
    //  ALL STUDENTS REPORT — Multi-page landscape tabular PDF
    // ══════════════════════════════════════════════════════════

    /**
     * Generates a multi-page landscape PDF with a table of all students.
     * Columns: #, Name, Roll No, Math, Sci, Eng, Hist, CS, Total, Grade, Attend%, Status
     * Students with attendance < 75% are marked DETAINED in red.
     *
     * @param context  application context
     * @param students list of all students
     * @param marksList corresponding marks for each student (same order; null entries allowed)
     * @return the generated PDF file, or null on failure
     */
    public static File generateAllStudentsReport(Context context,
                                                  List<Student> students,
                                                  List<Marks> marksList) {
        if (students == null || students.isEmpty()) return null;

        PdfDocument document = new PdfDocument();
        int pageNumber = 0;

        // Table layout constants
        float tableLeft = L_MARGIN;
        float tableRight = LANDSCAPE_WIDTH - L_MARGIN;
        float tableWidth = tableRight - tableLeft;
        float rowHeight = 22f;
        float headerRowHeight = 28f;

        // Column widths (proportional)
        // #(25) Name(120) Roll(55) Math(42) Sci(42) Eng(42) Hist(42) CS(42) Total(45) Grade(40) Attend(45) Status(72)
        float[] colWidths = {25, 120, 55, 42, 42, 42, 42, 42, 45, 40, 48, 72};
        float[] colX = new float[colWidths.length];
        colX[0] = tableLeft;
        for (int i = 1; i < colWidths.length; i++) {
            colX[i] = colX[i - 1] + colWidths[i - 1];
        }

        // Calculate summary stats
        int totalStudents = students.size();
        int passCount = 0, failCount = 0, detainedCount = 0;
        double totalAvg = 0;
        int markedCount = 0;
        for (int i = 0; i < students.size(); i++) {
            Marks m = (i < marksList.size()) ? marksList.get(i) : null;
            if (m != null) {
                markedCount++;
                totalAvg += m.getAverage();
                if ("PASS".equals(m.getResultStatus())) passCount++;
                else failCount++;
                if (m.getAttendance() < 75) detainedCount++;
            }
        }
        double classAvg = markedCount > 0 ? totalAvg / markedCount : 0;

        // How many rows fit per page (first page has header + stats, subsequent pages just header)
        float firstPageContentStart = 170f; // after header + summary cards
        float otherPageContentStart = 80f;  // after header only
        float pageBottom = LANDSCAPE_HEIGHT - 40f; // leave room for footer

        int rowsOnFirstPage = (int) ((pageBottom - firstPageContentStart - headerRowHeight) / rowHeight);
        int rowsOnOtherPages = (int) ((pageBottom - otherPageContentStart - headerRowHeight) / rowHeight);

        int totalPages = 1;
        int remainingRows = students.size() - rowsOnFirstPage;
        if (remainingRows > 0) {
            totalPages += (int) Math.ceil((double) remainingRows / rowsOnOtherPages);
        }

        int studentIndex = 0;

        for (int pg = 0; pg < totalPages; pg++) {
            pageNumber = pg + 1;
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                    LANDSCAPE_WIDTH, LANDSCAPE_HEIGHT, pageNumber).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            // Dark background
            Paint bgPaint = new Paint();
            bgPaint.setColor(COLOR_BG_DARK);
            canvas.drawRect(0, 0, LANDSCAPE_WIDTH, LANDSCAPE_HEIGHT, bgPaint);

            // Gradient top bar
            Paint gradientPaint = new Paint();
            gradientPaint.setShader(new LinearGradient(
                    0, 0, LANDSCAPE_WIDTH, 0,
                    COLOR_PRIMARY, COLOR_SECONDARY,
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, LANDSCAPE_WIDTH, 5, gradientPaint);

            float y;

            if (pg == 0) {
                // ── First page: Title + Summary + Table ──
                y = drawAllStudentsHeader(canvas);
                y = drawSummaryCards(canvas, y, totalStudents, classAvg, passCount, failCount, detainedCount);
            } else {
                // ── Subsequent pages: just a mini header ──
                y = 30f;
                Paint titlePaint = createTextPaint(14, COLOR_TEXT_PRIMARY, true);
                canvas.drawText("EduTrack — All Students Report (cont.)", L_MARGIN, y, titlePaint);
                Paint pagePaint = createTextPaint(9, COLOR_TEXT_TERTIARY, false);
                pagePaint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText("Page " + pageNumber + " of " + totalPages,
                        LANDSCAPE_WIDTH - L_MARGIN, y, pagePaint);
                y += 20;

                // Divider
                Paint divPaint = new Paint();
                divPaint.setColor(COLOR_DIVIDER);
                divPaint.setStrokeWidth(1);
                canvas.drawLine(L_MARGIN, y, tableRight, y, divPaint);
                y += 15;
            }

            // ── Table Header Row ──
            y = drawTableHeader(canvas, y, colX, colWidths, headerRowHeight);

            // ── Data Rows ──
            int maxRows = (pg == 0) ? rowsOnFirstPage : rowsOnOtherPages;

            for (int r = 0; r < maxRows && studentIndex < students.size(); r++, studentIndex++) {
                Student s = students.get(studentIndex);
                Marks m = (studentIndex < marksList.size()) ? marksList.get(studentIndex) : null;
                boolean isAlternate = (r % 2 == 1);

                y = drawStudentRow(canvas, studentIndex + 1, s, m, y, colX, colWidths, rowHeight, isAlternate);
            }

            // ── Footer ──
            drawLandscapeFooter(canvas, pageNumber, totalPages);

            document.finishPage(page);
        }

        // Save
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "all_students_report_" + timestamp + ".pdf";
        File dir = new File(context.getFilesDir(), "reports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            document.writeTo(fos);
            fos.close();
            document.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            document.close();
            return null;
        }
    }

    // ── All Students Report: Drawing Helpers ──

    private static float drawAllStudentsHeader(Canvas canvas) {
        float y = 32f;

        Paint titlePaint = createTextPaint(20, COLOR_TEXT_PRIMARY, true);
        canvas.drawText("EduTrack", L_MARGIN, y, titlePaint);

        Paint subtitlePaint = createTextPaint(9, COLOR_TEXT_TERTIARY, false);
        subtitlePaint.setLetterSpacing(0.12f);
        canvas.drawText("ALL STUDENTS GRADE REPORT", L_MARGIN, y + 16, subtitlePaint);

        String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        Paint datePaint = createTextPaint(9, COLOR_TEXT_TERTIARY, false);
        datePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Generated: " + dateStr, LANDSCAPE_WIDTH - L_MARGIN, y, datePaint);

        y += 30;
        Paint divPaint = new Paint();
        divPaint.setColor(COLOR_DIVIDER);
        divPaint.setStrokeWidth(1);
        canvas.drawLine(L_MARGIN, y, LANDSCAPE_WIDTH - L_MARGIN, y, divPaint);

        return y + 12;
    }

    private static float drawSummaryCards(Canvas canvas, float startY,
                                          int totalStudents, double classAvg,
                                          int passCount, int failCount, int detainedCount) {
        float y = startY;
        float cardHeight = 50;
        float cardSpacing = 8;
        float totalWidth = LANDSCAPE_WIDTH - 2 * L_MARGIN;
        float cardWidth = (totalWidth - 4 * cardSpacing) / 5f;

        String[][] cards = {
                {"Total Students", String.valueOf(totalStudents)},
                {"Class Average", String.format("%.1f%%", classAvg)},
                {"Passed", String.valueOf(passCount)},
                {"Failed", String.valueOf(failCount)},
                {"Detained", String.valueOf(detainedCount)}
        };
        int[] cardColors = {COLOR_PRIMARY, COLOR_SECONDARY, COLOR_SUCCESS, COLOR_ERROR, COLOR_WARNING};

        for (int i = 0; i < 5; i++) {
            float cx = L_MARGIN + i * (cardWidth + cardSpacing);
            RectF rect = new RectF(cx, y, cx + cardWidth, y + cardHeight);

            // Card bg
            Paint cardBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            cardBg.setColor(COLOR_BG_CARD);
            canvas.drawRoundRect(rect, 8, 8, cardBg);

            // Left accent bar
            Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            accentPaint.setColor(cardColors[i]);
            canvas.drawRoundRect(new RectF(cx, y, cx + 4, y + cardHeight), 2, 2, accentPaint);

            // Value
            Paint valuePaint = createTextPaint(16, cardColors[i], true);
            canvas.drawText(cards[i][1], cx + 14, y + 22, valuePaint);

            // Label
            Paint labelPaint = createTextPaint(8, COLOR_TEXT_TERTIARY, false);
            canvas.drawText(cards[i][0], cx + 14, y + 38, labelPaint);
        }

        return y + cardHeight + 18;
    }

    private static float drawTableHeader(Canvas canvas, float y,
                                          float[] colX, float[] colWidths,
                                          float headerHeight) {
        float tableRight = LANDSCAPE_WIDTH - L_MARGIN;

        // Header background
        Paint headerBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerBg.setColor(Color.parseColor("#161B22"));
        RectF headerRect = new RectF(L_MARGIN, y, tableRight, y + headerHeight);
        canvas.drawRoundRect(headerRect, 6, 6, headerBg);

        String[] headers = {"#", "Name", "Roll No", "Math", "Sci", "Eng", "Hist", "CS", "Total", "Grade", "Attend%", "Status"};
        Paint headerText = createTextPaint(8, COLOR_SECONDARY, true);

        for (int i = 0; i < headers.length; i++) {
            float textX = colX[i] + 6;
            if (i >= 3 && i <= 8) {
                // Center-align numeric columns
                headerText.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(headers[i], colX[i] + colWidths[i] / 2, y + 17, headerText);
                headerText.setTextAlign(Paint.Align.LEFT);
            } else if (i == 10) {
                headerText.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(headers[i], colX[i] + colWidths[i] / 2, y + 17, headerText);
                headerText.setTextAlign(Paint.Align.LEFT);
            } else {
                canvas.drawText(headers[i], textX, y + 17, headerText);
            }
        }

        return y + headerHeight;
    }

    private static float drawStudentRow(Canvas canvas, int index,
                                         Student student, Marks marks,
                                         float y, float[] colX, float[] colWidths,
                                         float rowHeight, boolean isAlternate) {
        float tableRight = LANDSCAPE_WIDTH - L_MARGIN;
        boolean isDetained = marks != null && marks.getAttendance() < 75;

        // Alternate row background
        if (isAlternate) {
            Paint rowBg = new Paint();
            rowBg.setColor(Color.parseColor("#13171F"));
            canvas.drawRect(L_MARGIN, y, tableRight, y + rowHeight, rowBg);
        }

        // If detained, tint the row
        if (isDetained) {
            Paint detainedBg = new Paint();
            detainedBg.setColor(COLOR_DETAINED_BG);
            canvas.drawRect(L_MARGIN, y, tableRight, y + rowHeight, detainedBg);
        }

        float textY = y + 15;

        // # column
        Paint indexPaint = createTextPaint(8, COLOR_TEXT_TERTIARY, false);
        canvas.drawText(String.valueOf(index), colX[0] + 6, textY, indexPaint);

        // Name (truncate if too long)
        Paint namePaint = createTextPaint(8, COLOR_TEXT_PRIMARY, true);
        String name = student.getName();
        if (namePaint.measureText(name) > colWidths[1] - 12) {
            while (namePaint.measureText(name + "…") > colWidths[1] - 12 && name.length() > 0) {
                name = name.substring(0, name.length() - 1);
            }
            name += "…";
        }
        canvas.drawText(name, colX[1] + 6, textY, namePaint);

        // Roll No
        Paint rollPaint = createTextPaint(8, COLOR_TEXT_SECONDARY, false);
        canvas.drawText(student.getRollNumber(), colX[2] + 6, textY, rollPaint);

        if (marks != null) {
            // Subject marks (centered)
            Paint markPaint = createTextPaint(8, COLOR_TEXT_PRIMARY, false);
            markPaint.setTextAlign(Paint.Align.CENTER);

            int[] subjectMarks = {
                    marks.getSubject1(), marks.getSubject2(), marks.getSubject3(),
                    marks.getSubject4(), marks.getSubject5()
            };

            for (int i = 0; i < 5; i++) {
                int colIdx = 3 + i;
                int mark = subjectMarks[i];
                markPaint.setColor(getMarkColor(mark));
                canvas.drawText(String.valueOf(mark), colX[colIdx] + colWidths[colIdx] / 2, textY, markPaint);
            }

            // Total (centered)
            Paint totalPaint = createTextPaint(8, COLOR_PRIMARY, true);
            totalPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(String.valueOf(marks.getTotal()), colX[8] + colWidths[8] / 2, textY, totalPaint);

            // Grade
            Paint gradePaint = createTextPaint(9, getGradeColor(marks.getGrade()), true);
            canvas.drawText(marks.getGrade(), colX[9] + 10, textY, gradePaint);

            // Attendance (centered)
            int attendance = marks.getAttendance();
            Paint attendPaint = createTextPaint(8, attendance < 75 ? COLOR_ERROR : COLOR_TEXT_PRIMARY, true);
            attendPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(attendance + "%", colX[10] + colWidths[10] / 2, textY, attendPaint);

            // Status column
            if (isDetained) {
                // DETAINED badge
                float badgeX = colX[11] + 4;
                float badgeY = y + 4;
                float badgeW = colWidths[11] - 8;
                float badgeH = rowHeight - 8;

                Paint badgeBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                badgeBg.setColor(Color.parseColor("#33FF5252"));
                RectF badgeRect = new RectF(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH);
                canvas.drawRoundRect(badgeRect, 4, 4, badgeBg);

                Paint badgeText = createTextPaint(7, COLOR_ERROR, true);
                badgeText.setTextAlign(Paint.Align.CENTER);
                badgeText.setLetterSpacing(0.05f);
                canvas.drawText("DETAINED", badgeX + badgeW / 2, textY - 1, badgeText);
            } else {
                String status = "PASS".equals(marks.getResultStatus()) ? "PASS" : "FAIL";
                int statusColor = "PASS".equals(status) ? COLOR_SUCCESS : COLOR_ERROR;
                Paint statusPaint = createTextPaint(7, statusColor, true);
                statusPaint.setLetterSpacing(0.05f);

                float badgeX = colX[11] + 4;
                float badgeY2 = y + 4;
                float badgeW = colWidths[11] - 8;
                float badgeH = rowHeight - 8;

                Paint sBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                sBg.setColor("PASS".equals(status) ? Color.parseColor("#1A00E676") : Color.parseColor("#1AFF5252"));
                RectF sRect = new RectF(badgeX, badgeY2, badgeX + badgeW, badgeY2 + badgeH);
                canvas.drawRoundRect(sRect, 4, 4, sBg);

                statusPaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(status, badgeX + badgeW / 2, textY - 1, statusPaint);
            }
        } else {
            // No marks
            Paint noDataPaint = createTextPaint(8, COLOR_TEXT_TERTIARY, false);
            canvas.drawText("—", colX[3] + 6, textY, noDataPaint);
            canvas.drawText("No marks", colX[11] + 6, textY, noDataPaint);
        }

        // Bottom border
        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#1A2332"));
        linePaint.setStrokeWidth(0.5f);
        canvas.drawLine(L_MARGIN, y + rowHeight, tableRight, y + rowHeight, linePaint);

        return y + rowHeight;
    }

    private static void drawLandscapeFooter(Canvas canvas, int pageNumber, int totalPages) {
        float y = LANDSCAPE_HEIGHT - 20;

        // Gradient bar
        Paint gradientPaint = new Paint();
        gradientPaint.setShader(new LinearGradient(
                0, LANDSCAPE_HEIGHT - 3, LANDSCAPE_WIDTH, LANDSCAPE_HEIGHT - 3,
                COLOR_PRIMARY, COLOR_SECONDARY,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, LANDSCAPE_HEIGHT - 3, LANDSCAPE_WIDTH, LANDSCAPE_HEIGHT, gradientPaint);

        Paint footerPaint = createTextPaint(7, COLOR_TEXT_TERTIARY, false);
        footerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Generated by EduTrack  •  Confidential Grade Report  •  Students with attendance below 75% are marked DETAINED",
                LANDSCAPE_WIDTH / 2f, y, footerPaint);

        Paint pagePaint = createTextPaint(7, COLOR_TEXT_TERTIARY, false);
        pagePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Page " + pageNumber + " of " + totalPages,
                LANDSCAPE_WIDTH - L_MARGIN, y, pagePaint);
    }

    /**
     * Opens the PDF file using a FileProvider URI for sharing/viewing.
     */
    public static void openPdf(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            Intent chooser = Intent.createChooser(intent, "Open PDF Report");
            if (chooser.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(chooser);
            } else {
                // Fallback: share instead
                sharePdf(context, file);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Unable to open PDF", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Shares the PDF file via an implicit share intent.
     */
    public static void sharePdf(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Student Grade Report");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(shareIntent, "Share Grade Report"));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Unable to share PDF", Toast.LENGTH_SHORT).show();
        }
    }

    // ────────────────────────────────────────
    //  Drawing Helpers
    // ────────────────────────────────────────

    private static float drawHeader(Canvas canvas, float startY) {
        // Gradient bar at top
        Paint gradientPaint = new Paint();
        gradientPaint.setShader(new LinearGradient(
                0, 0, PAGE_WIDTH, 0,
                COLOR_PRIMARY, COLOR_SECONDARY,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, PAGE_WIDTH, 6, gradientPaint);

        float y = startY + 40;

        // App logo / title
        Paint titlePaint = createTextPaint(22, COLOR_TEXT_PRIMARY, true);
        canvas.drawText("EduTrack", MARGIN_LEFT, y, titlePaint);

        Paint subtitlePaint = createTextPaint(10, COLOR_TEXT_TERTIARY, false);
        canvas.drawText("STUDENT GRADE REPORT", MARGIN_LEFT, y + 16, subtitlePaint);

        // Date on the right
        String dateStr = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        Paint datePaint = createTextPaint(10, COLOR_TEXT_TERTIARY, false);
        datePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Generated: " + dateStr, PAGE_WIDTH - MARGIN_RIGHT, y, datePaint);

        // Divider line
        y += 30;
        Paint divPaint = new Paint();
        divPaint.setColor(COLOR_DIVIDER);
        divPaint.setStrokeWidth(1);
        canvas.drawLine(MARGIN_LEFT, y, PAGE_WIDTH - MARGIN_RIGHT, y, divPaint);

        return y + 10;
    }

    private static float drawProfileCard(Canvas canvas, Student student, Marks marks, float startY) {
        float y = startY + 10;
        float cardTop = y;
        float cardHeight = 130;

        // Card background with gradient
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setShader(new LinearGradient(
                MARGIN_LEFT, cardTop, PAGE_WIDTH - MARGIN_RIGHT, cardTop + cardHeight,
                COLOR_PRIMARY, Color.parseColor("#3D37A5"),
                Shader.TileMode.CLAMP));
        RectF cardRect = new RectF(MARGIN_LEFT, cardTop, PAGE_WIDTH - MARGIN_RIGHT, cardTop + cardHeight);
        canvas.drawRoundRect(cardRect, 12, 12, cardPaint);

        // Avatar circle
        float avatarX = MARGIN_LEFT + 35;
        float avatarY = cardTop + 45;
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(Color.parseColor("#4A42CC"));
        canvas.drawCircle(avatarX, avatarY, 25, circlePaint);

        // Initial letter
        Paint initialPaint = createTextPaint(20, Color.WHITE, true);
        initialPaint.setTextAlign(Paint.Align.CENTER);
        String initial = student.getName().substring(0, 1).toUpperCase();
        canvas.drawText(initial, avatarX, avatarY + 7, initialPaint);

        // Student name
        float textX = avatarX + 45;
        Paint namePaint = createTextPaint(18, Color.WHITE, true);
        canvas.drawText(student.getName(), textX, cardTop + 38, namePaint);

        // Roll & Class
        Paint infoPaint = createTextPaint(10, Color.parseColor("#B3FFFFFF"), false);
        canvas.drawText("Roll: " + student.getRollNumber() + "  •  Class: " + student.getClassSection(),
                textX, cardTop + 55, infoPaint);

        // Result badge
        if (marks != null) {
            String result = marks.getResultStatus();
            boolean isPass = "PASS".equals(result);
            float badgeX = textX;
            float badgeY = cardTop + 70;

            Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            badgeBgPaint.setColor(isPass ? Color.parseColor("#1A00E676") : Color.parseColor("#1AFF5252"));
            Paint badgeTextPaint = createTextPaint(9, isPass ? COLOR_SUCCESS : COLOR_ERROR, true);
            float badgeTextWidth = badgeTextPaint.measureText(result);
            RectF badgeRect = new RectF(badgeX, badgeY - 10, badgeX + badgeTextWidth + 20, badgeY + 5);
            canvas.drawRoundRect(badgeRect, 8, 8, badgeBgPaint);
            canvas.drawText(result, badgeX + 10, badgeY, badgeTextPaint);
        }

        // Right side: quick stats
        float statsX = PAGE_WIDTH - MARGIN_RIGHT - 150;
        float statsY = cardTop + 30;

        // Divider line
        Paint vDivPaint = new Paint();
        vDivPaint.setColor(Color.parseColor("#33FFFFFF"));
        vDivPaint.setStrokeWidth(1);
        canvas.drawLine(statsX - 15, cardTop + 20, statsX - 15, cardTop + cardHeight - 20, vDivPaint);

        if (marks != null) {
            drawStatItem(canvas, "Grade", marks.getGrade(), statsX, statsY);
            drawStatItem(canvas, "Average", String.format("%.0f%%", marks.getAverage()), statsX + 65, statsY);
            drawStatItem(canvas, "Attend.", marks.getAttendance() + "%", statsX + 130, statsY);
        }

        return cardTop + cardHeight + 15;
    }

    private static void drawStatItem(Canvas canvas, String label, String value, float x, float y) {
        Paint valuePaint = createTextPaint(16, Color.WHITE, true);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(value, x, y + 15, valuePaint);

        Paint labelPaint = createTextPaint(8, Color.parseColor("#B3FFFFFF"), false);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(label, x, y + 30, labelPaint);
    }

    private static float drawPersonalInfoCard(Canvas canvas, Student student, float startY) {
        float y = startY;

        // Section label
        Paint labelPaint = createTextPaint(9, COLOR_TEXT_TERTIARY, true);
        labelPaint.setLetterSpacing(0.1f);
        canvas.drawText("PERSONAL INFORMATION", MARGIN_LEFT, y + 10, labelPaint);
        y += 25;

        // Card background
        float cardTop = y;
        float cardHeight = 90;
        drawCardBackground(canvas, cardTop, cardHeight);

        float innerPadding = 16;
        float rowY = cardTop + innerPadding + 12;
        float labelX = MARGIN_LEFT + innerPadding;
        float valueX = MARGIN_LEFT + CONTENT_WIDTH / 2;

        // Row: Age
        drawInfoRow(canvas, "Age", String.valueOf(student.getAge()), labelX, valueX, rowY);
        rowY += 22;

        // Row: Gender
        drawInfoRow(canvas, "Gender", student.getGender(), labelX, valueX, rowY);
        rowY += 22;

        // Row: Contact
        drawInfoRow(canvas, "Contact", student.getContact(), labelX, valueX, rowY);

        return cardTop + cardHeight + 15;
    }

    private static float drawMarksTable(Canvas canvas, Marks marks, float startY) {
        float y = startY;

        // Section label
        Paint labelPaint = createTextPaint(9, COLOR_TEXT_TERTIARY, true);
        labelPaint.setLetterSpacing(0.1f);
        canvas.drawText("SUBJECT MARKS", MARGIN_LEFT, y + 10, labelPaint);
        y += 25;

        if (marks == null) {
            // No marks card
            float cardTop = y;
            drawCardBackground(canvas, cardTop, 50);
            Paint noDataPaint = createTextPaint(12, COLOR_TEXT_TERTIARY, false);
            noDataPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No marks recorded yet", PAGE_WIDTH / 2f, cardTop + 30, noDataPaint);
            return cardTop + 65;
        }

        // Table card
        float cardTop = y;
        // 5 subjects + divider + total + average + grade + result + attendance + remarks = ~12 rows
        float rowHeight = 24;
        float headerHeight = 36;
        float cardPadding = 16;
        int dataRows = 11; // 5 subjects + divider + total + avg + grade + result + attendance
        float cardHeight = headerHeight + (dataRows * rowHeight) + cardPadding * 2 + 10;

        drawCardBackground(canvas, cardTop, cardHeight);

        // Table header
        float headerY = cardTop + cardPadding;
        Paint headerBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerBgPaint.setColor(Color.parseColor("#161B22"));
        RectF headerRect = new RectF(MARGIN_LEFT + 1, headerY, PAGE_WIDTH - MARGIN_RIGHT - 1, headerY + headerHeight);
        canvas.drawRoundRect(headerRect, 8, 8, headerBgPaint);

        Paint headerTextPaint = createTextPaint(10, COLOR_SECONDARY, true);
        float colSubjectX = MARGIN_LEFT + cardPadding + 8;
        float colMarksX = PAGE_WIDTH - MARGIN_RIGHT - cardPadding - 60;
        float colMaxX = PAGE_WIDTH - MARGIN_RIGHT - cardPadding - 8;

        canvas.drawText("Subject", colSubjectX, headerY + 22, headerTextPaint);
        headerTextPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Marks", colMarksX + 20, headerY + 22, headerTextPaint);
        canvas.drawText("/ Max", colMaxX, headerY + 22, headerTextPaint);
        headerTextPaint.setTextAlign(Paint.Align.LEFT);

        // Subject rows
        float rowY = headerY + headerHeight + 12;
        String[][] subjects = {
                {"Mathematics", String.valueOf(marks.getSubject1())},
                {"Science", String.valueOf(marks.getSubject2())},
                {"English", String.valueOf(marks.getSubject3())},
                {"History", String.valueOf(marks.getSubject4())},
                {"Computer Science", String.valueOf(marks.getSubject5())}
        };

        for (String[] subject : subjects) {
            int mark = Integer.parseInt(subject[1]);
            drawMarksRow(canvas, subject[0], subject[1], "100",
                    colSubjectX, colMarksX, colMaxX, rowY, getMarkColor(mark));
            rowY += rowHeight;
        }

        // Divider
        Paint divPaint = new Paint();
        divPaint.setColor(COLOR_DIVIDER);
        divPaint.setStrokeWidth(1);
        canvas.drawLine(colSubjectX, rowY - 4, colMaxX, rowY - 4, divPaint);
        rowY += 8;

        // Total row (bold)
        Paint totalLabelPaint = createTextPaint(11, COLOR_TEXT_PRIMARY, true);
        canvas.drawText("Total", colSubjectX, rowY, totalLabelPaint);
        Paint totalValuePaint = createTextPaint(11, COLOR_PRIMARY, true);
        totalValuePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(String.valueOf(marks.getTotal()), colMarksX + 20, rowY, totalValuePaint);
        Paint totalMaxPaint = createTextPaint(11, COLOR_TEXT_TERTIARY, false);
        totalMaxPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("/ 500", colMaxX, rowY, totalMaxPaint);
        rowY += rowHeight;

        // Average
        drawSummaryRow(canvas, "Average", String.format("%.1f%%", marks.getAverage()),
                colSubjectX, colMaxX, rowY, COLOR_SECONDARY);
        rowY += rowHeight;

        // Grade
        drawSummaryRow(canvas, "Grade", marks.getGrade(),
                colSubjectX, colMaxX, rowY, getGradeColor(marks.getGrade()));
        rowY += rowHeight;

        // Result
        boolean isPass = "PASS".equals(marks.getResultStatus());
        drawSummaryRow(canvas, "Result", marks.getResultStatus(),
                colSubjectX, colMaxX, rowY, isPass ? COLOR_SUCCESS : COLOR_ERROR);
        rowY += rowHeight;

        // Attendance
        drawSummaryRow(canvas, "Attendance", marks.getAttendance() + "%",
                colSubjectX, colMaxX, rowY, COLOR_TEXT_SECONDARY);
        rowY += rowHeight;

        // Remarks (if any)
        if (marks.getRemarks() != null && !marks.getRemarks().isEmpty()) {
            drawSummaryRow(canvas, "Remarks", marks.getRemarks(),
                    colSubjectX, colMaxX, rowY, COLOR_TEXT_TERTIARY);
            rowY += rowHeight;
        }

        return cardTop + cardHeight + 15;
    }

    private static void drawMarksRow(Canvas canvas, String subject, String marks, String max,
                                     float colSubjectX, float colMarksX, float colMaxX,
                                     float y, int markColor) {
        Paint subjectPaint = createTextPaint(10, COLOR_TEXT_SECONDARY, false);
        canvas.drawText(subject, colSubjectX, y, subjectPaint);

        Paint markPaint = createTextPaint(11, markColor, true);
        markPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(marks, colMarksX + 20, y, markPaint);

        Paint maxPaint = createTextPaint(10, COLOR_TEXT_TERTIARY, false);
        maxPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("/ " + max, colMaxX, y, maxPaint);
    }

    private static void drawSummaryRow(Canvas canvas, String label, String value,
                                       float labelX, float valueX, float y, int valueColor) {
        Paint labelPaint = createTextPaint(10, COLOR_TEXT_TERTIARY, false);
        canvas.drawText(label, labelX, y, labelPaint);

        Paint valuePaint = createTextPaint(11, valueColor, true);
        valuePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(value, valueX, y, valuePaint);
    }

    private static void drawInfoRow(Canvas canvas, String label, String value,
                                    float labelX, float valueX, float y) {
        Paint labelPaint = createTextPaint(10, COLOR_TEXT_TERTIARY, false);
        canvas.drawText(label, labelX, y, labelPaint);

        Paint valuePaint = createTextPaint(10, COLOR_TEXT_PRIMARY, true);
        canvas.drawText(value != null ? value : "—", valueX, y, valuePaint);
    }

    private static void drawFooter(Canvas canvas) {
        float y = PAGE_HEIGHT - 30;

        // Gradient bar at bottom
        Paint gradientPaint = new Paint();
        gradientPaint.setShader(new LinearGradient(
                0, PAGE_HEIGHT - 4, PAGE_WIDTH, PAGE_HEIGHT - 4,
                COLOR_PRIMARY, COLOR_SECONDARY,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, PAGE_HEIGHT - 4, PAGE_WIDTH, PAGE_HEIGHT, gradientPaint);

        // Footer text
        Paint footerPaint = createTextPaint(8, COLOR_TEXT_TERTIARY, false);
        footerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Generated by EduTrack  •  Confidential Student Report", PAGE_WIDTH / 2f, y, footerPaint);

        // Page number
        Paint pagePaint = createTextPaint(8, COLOR_TEXT_TERTIARY, false);
        pagePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Page 1 of 1", PAGE_WIDTH - MARGIN_RIGHT, y, pagePaint);
    }

    private static void drawCardBackground(Canvas canvas, float top, float height) {
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(COLOR_BG_CARD);
        RectF cardRect = new RectF(MARGIN_LEFT, top, PAGE_WIDTH - MARGIN_RIGHT, top + height);
        canvas.drawRoundRect(cardRect, 10, 10, cardPaint);

        // Subtle border
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(COLOR_DIVIDER);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(0.5f);
        canvas.drawRoundRect(cardRect, 10, 10, borderPaint);
    }

    // ────────────────────────────────────────
    //  Utility
    // ────────────────────────────────────────

    private static Paint createTextPaint(float textSizeSp, int color, boolean bold) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setTextSize(textSizeSp);
        if (bold) {
            paint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        } else {
            paint.setTypeface(Typeface.SANS_SERIF);
        }
        return paint;
    }

    private static int getMarkColor(int mark) {
        if (mark >= 90) return COLOR_SUCCESS;
        if (mark >= 75) return Color.parseColor("#69F0AE");
        if (mark >= 60) return COLOR_SECONDARY;
        if (mark >= 50) return Color.parseColor("#FFAB40");
        return COLOR_ERROR;
    }

    private static int getGradeColor(String grade) {
        if (grade == null) return COLOR_TEXT_PRIMARY;
        switch (grade) {
            case "A+": return COLOR_SUCCESS;
            case "A":  return Color.parseColor("#69F0AE");
            case "B":  return COLOR_SECONDARY;
            case "C":  return Color.parseColor("#FFAB40");
            case "D":  return Color.parseColor("#FF9100");
            case "F":  return COLOR_ERROR;
            default:   return COLOR_TEXT_PRIMARY;
        }
    }
}
