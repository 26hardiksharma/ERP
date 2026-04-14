package com.example.sl_erp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.sl_erp.models.Announcement;
import com.example.sl_erp.models.Marks;
import com.example.sl_erp.models.Student;
import com.example.sl_erp.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "edutrack.db";
    private static final int DATABASE_VERSION = 2;

    // ─── Table Names ───
    private static final String TABLE_USERS = "users";
    private static final String TABLE_STUDENTS = "students";
    private static final String TABLE_MARKS = "marks";
    private static final String TABLE_ANNOUNCEMENTS = "announcements";

    // ─── Users Columns ───
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_ROLE = "role";

    // ─── Students Columns ───
    private static final String COL_STUDENT_ID = "student_id";
    private static final String COL_NAME = "name";
    private static final String COL_ROLL_NUMBER = "roll_number";
    private static final String COL_CLASS_SECTION = "class_section";
    private static final String COL_AGE = "age";
    private static final String COL_GENDER = "gender";
    private static final String COL_CONTACT = "contact";

    // ─── Marks Columns ───
    private static final String COL_MARK_ID = "mark_id";
    private static final String COL_MARK_STUDENT_ID = "student_id";
    private static final String COL_SUBJECT1 = "subject1";
    private static final String COL_SUBJECT2 = "subject2";
    private static final String COL_SUBJECT3 = "subject3";
    private static final String COL_SUBJECT4 = "subject4";
    private static final String COL_SUBJECT5 = "subject5";
    private static final String COL_ATTENDANCE = "attendance";
    private static final String COL_TOTAL = "total";
    private static final String COL_AVERAGE = "average";
    private static final String COL_GRADE = "grade";
    private static final String COL_RESULT_STATUS = "result_status";
    private static final String COL_REMARKS = "remarks";

    // ─── Announcements Columns ───
    private static final String COL_ANNOUNCE_ID = "announce_id";
    private static final String COL_ANNOUNCE_CLASS = "class_section";
    private static final String COL_ANNOUNCE_TITLE = "title";
    private static final String COL_ANNOUNCE_MESSAGE = "message";
    private static final String COL_ANNOUNCE_TIMESTAMP = "timestamp";

    // ─── Singleton ───
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_ROLE + " TEXT NOT NULL)";

        String createStudents = "CREATE TABLE " + TABLE_STUDENTS + " ("
                + COL_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_ROLL_NUMBER + " TEXT UNIQUE NOT NULL, "
                + COL_CLASS_SECTION + " TEXT NOT NULL, "
                + COL_AGE + " INTEGER NOT NULL, "
                + COL_GENDER + " TEXT NOT NULL, "
                + COL_CONTACT + " TEXT NOT NULL)";

        String createMarks = "CREATE TABLE " + TABLE_MARKS + " ("
                + COL_MARK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MARK_STUDENT_ID + " INTEGER NOT NULL, "
                + COL_SUBJECT1 + " INTEGER NOT NULL, "
                + COL_SUBJECT2 + " INTEGER NOT NULL, "
                + COL_SUBJECT3 + " INTEGER NOT NULL, "
                + COL_SUBJECT4 + " INTEGER NOT NULL, "
                + COL_SUBJECT5 + " INTEGER NOT NULL, "
                + COL_ATTENDANCE + " INTEGER NOT NULL, "
                + COL_TOTAL + " INTEGER NOT NULL, "
                + COL_AVERAGE + " REAL NOT NULL, "
                + COL_GRADE + " TEXT NOT NULL, "
                + COL_RESULT_STATUS + " TEXT NOT NULL, "
                + COL_REMARKS + " TEXT, "
                + "FOREIGN KEY (" + COL_MARK_STUDENT_ID + ") REFERENCES "
                + TABLE_STUDENTS + "(" + COL_STUDENT_ID + ") ON DELETE CASCADE)";

        String createAnnouncements = "CREATE TABLE " + TABLE_ANNOUNCEMENTS + " ("
                + COL_ANNOUNCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ANNOUNCE_CLASS + " TEXT NOT NULL, "
                + COL_ANNOUNCE_TITLE + " TEXT NOT NULL, "
                + COL_ANNOUNCE_MESSAGE + " TEXT NOT NULL, "
                + COL_ANNOUNCE_TIMESTAMP + " INTEGER NOT NULL)";

        db.execSQL(createUsers);
        db.execSQL(createStudents);
        db.execSQL(createMarks);
        db.execSQL(createAnnouncements);

        // Insert default teacher account
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, "admin");
        cv.put(COL_PASSWORD, "admin123");
        cv.put(COL_ROLE, "teacher");
        db.insert(TABLE_USERS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add announcements table for existing installs
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ANNOUNCEMENTS + " ("
                    + COL_ANNOUNCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_ANNOUNCE_CLASS + " TEXT NOT NULL, "
                    + COL_ANNOUNCE_TITLE + " TEXT NOT NULL, "
                    + COL_ANNOUNCE_MESSAGE + " TEXT NOT NULL, "
                    + COL_ANNOUNCE_TIMESTAMP + " INTEGER NOT NULL)");
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys=ON");
    }

    // ══════════════════════════════════════════════
    //  USER OPERATIONS
    // ══════════════════════════════════════════════

    /**
     * Authenticate teacher by username and password.
     */
    public User authenticateTeacher(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=? AND " + COL_ROLE + "=?",
                new String[]{username, password, "teacher"},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE))
            );
        }
        cursor.close();
        return user;
    }

    /**
     * Authenticate student by roll number and DOB (used as password).
     */
    public Student authenticateStudent(String rollNumber, String dob) {
        SQLiteDatabase db = this.getReadableDatabase();
        // First find the student by roll number
        Cursor cursor = db.query(TABLE_STUDENTS,
                null,
                COL_ROLL_NUMBER + "=?",
                new String[]{rollNumber},
                null, null, null);

        Student student = null;
        if (cursor.moveToFirst()) {
            // Check if a user entry exists with this roll number and dob as password
            Cursor userCursor = db.query(TABLE_USERS,
                    null,
                    COL_USERNAME + "=? AND " + COL_PASSWORD + "=? AND " + COL_ROLE + "=?",
                    new String[]{rollNumber, dob, "student"},
                    null, null, null);

            if (userCursor.moveToFirst()) {
                student = cursorToStudent(cursor);
            }
            userCursor.close();
        }
        cursor.close();
        return student;
    }

    /**
     * Register a student user account.
     */
    public long registerStudentUser(String rollNumber, String dob) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, rollNumber);
        cv.put(COL_PASSWORD, dob);
        cv.put(COL_ROLE, "student");
        return db.insertWithOnConflict(TABLE_USERS, null, cv,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    // ══════════════════════════════════════════════
    //  STUDENT CRUD OPERATIONS
    // ══════════════════════════════════════════════

    /**
     * Add a new student.
     */
    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, student.getName());
        cv.put(COL_ROLL_NUMBER, student.getRollNumber());
        cv.put(COL_CLASS_SECTION, student.getClassSection());
        cv.put(COL_AGE, student.getAge());
        cv.put(COL_GENDER, student.getGender());
        cv.put(COL_CONTACT, student.getContact());
        return db.insert(TABLE_STUDENTS, null, cv);
    }

    /**
     * Get a student by ID.
     */
    public Student getStudentById(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                null,
                COL_STUDENT_ID + "=?",
                new String[]{String.valueOf(studentId)},
                null, null, null);

        Student student = null;
        if (cursor.moveToFirst()) {
            student = cursorToStudent(cursor);
        }
        cursor.close();
        return student;
    }

    /**
     * Get a student by roll number.
     */
    public Student getStudentByRollNumber(String rollNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                null,
                COL_ROLL_NUMBER + "=?",
                new String[]{rollNumber},
                null, null, null);

        Student student = null;
        if (cursor.moveToFirst()) {
            student = cursorToStudent(cursor);
        }
        cursor.close();
        return student;
    }

    /**
     * Get all students.
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                null, null, null, null, null,
                COL_NAME + " ASC");

        while (cursor.moveToNext()) {
            students.add(cursorToStudent(cursor));
        }
        cursor.close();
        return students;
    }

    /**
     * Get students filtered by class/section.
     */
    public List<Student> getStudentsByClass(String classSection) {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                null,
                COL_CLASS_SECTION + "=?",
                new String[]{classSection},
                null, null,
                COL_NAME + " ASC");

        while (cursor.moveToNext()) {
            students.add(cursorToStudent(cursor));
        }
        cursor.close();
        return students;
    }

    /**
     * Search students by name or roll number.
     */
    public List<Student> searchStudents(String query) {
        List<Student> students = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String searchQuery = "%" + query + "%";
        Cursor cursor = db.query(TABLE_STUDENTS,
                null,
                COL_NAME + " LIKE ? OR " + COL_ROLL_NUMBER + " LIKE ?",
                new String[]{searchQuery, searchQuery},
                null, null,
                COL_NAME + " ASC");

        while (cursor.moveToNext()) {
            students.add(cursorToStudent(cursor));
        }
        cursor.close();
        return students;
    }

    /**
     * Update a student.
     */
    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, student.getName());
        cv.put(COL_ROLL_NUMBER, student.getRollNumber());
        cv.put(COL_CLASS_SECTION, student.getClassSection());
        cv.put(COL_AGE, student.getAge());
        cv.put(COL_GENDER, student.getGender());
        cv.put(COL_CONTACT, student.getContact());
        return db.update(TABLE_STUDENTS, cv,
                COL_STUDENT_ID + "=?",
                new String[]{String.valueOf(student.getStudentId())});
    }

    /**
     * Delete a student and their marks (cascade).
     */
    public int deleteStudent(int studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_STUDENTS,
                COL_STUDENT_ID + "=?",
                new String[]{String.valueOf(studentId)});
    }

    /**
     * Check if roll number already exists.
     */
    public boolean isRollNumberExists(String rollNumber) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID},
                COL_ROLL_NUMBER + "=?",
                new String[]{rollNumber},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Check if roll number exists for a different student (for updates).
     */
    public boolean isRollNumberExistsForOther(String rollNumber, int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS,
                new String[]{COL_STUDENT_ID},
                COL_ROLL_NUMBER + "=? AND " + COL_STUDENT_ID + "!=?",
                new String[]{rollNumber, String.valueOf(studentId)},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Get total student count.
     */
    public int getStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Get all distinct class/sections.
     */
    public List<String> getAllClassSections() {
        List<String> classes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT DISTINCT " + COL_CLASS_SECTION + " FROM " + TABLE_STUDENTS
                        + " ORDER BY " + COL_CLASS_SECTION + " ASC", null);
        while (cursor.moveToNext()) {
            classes.add(cursor.getString(0));
        }
        cursor.close();
        return classes;
    }

    // ══════════════════════════════════════════════
    //  MARKS CRUD OPERATIONS
    // ══════════════════════════════════════════════

    /**
     * Add marks for a student.
     */
    public long addMarks(Marks marks) {
        marks.calculateResults();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MARK_STUDENT_ID, marks.getStudentId());
        cv.put(COL_SUBJECT1, marks.getSubject1());
        cv.put(COL_SUBJECT2, marks.getSubject2());
        cv.put(COL_SUBJECT3, marks.getSubject3());
        cv.put(COL_SUBJECT4, marks.getSubject4());
        cv.put(COL_SUBJECT5, marks.getSubject5());
        cv.put(COL_ATTENDANCE, marks.getAttendance());
        cv.put(COL_TOTAL, marks.getTotal());
        cv.put(COL_AVERAGE, marks.getAverage());
        cv.put(COL_GRADE, marks.getGrade());
        cv.put(COL_RESULT_STATUS, marks.getResultStatus());
        cv.put(COL_REMARKS, marks.getRemarks());
        return db.insert(TABLE_MARKS, null, cv);
    }

    /**
     * Get marks for a student.
     */
    public Marks getMarksByStudentId(int studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MARKS,
                null,
                COL_MARK_STUDENT_ID + "=?",
                new String[]{String.valueOf(studentId)},
                null, null,
                COL_MARK_ID + " DESC",
                "1");

        Marks marks = null;
        if (cursor.moveToFirst()) {
            marks = cursorToMarks(cursor);
        }
        cursor.close();
        return marks;
    }

    /**
     * Update marks for a student.
     */
    public int updateMarks(Marks marks) {
        marks.calculateResults();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SUBJECT1, marks.getSubject1());
        cv.put(COL_SUBJECT2, marks.getSubject2());
        cv.put(COL_SUBJECT3, marks.getSubject3());
        cv.put(COL_SUBJECT4, marks.getSubject4());
        cv.put(COL_SUBJECT5, marks.getSubject5());
        cv.put(COL_ATTENDANCE, marks.getAttendance());
        cv.put(COL_TOTAL, marks.getTotal());
        cv.put(COL_AVERAGE, marks.getAverage());
        cv.put(COL_GRADE, marks.getGrade());
        cv.put(COL_RESULT_STATUS, marks.getResultStatus());
        cv.put(COL_REMARKS, marks.getRemarks());
        return db.update(TABLE_MARKS, cv,
                COL_MARK_STUDENT_ID + "=?",
                new String[]{String.valueOf(marks.getStudentId())});
    }

    /**
     * Delete marks for a student.
     */
    public int deleteMarksByStudentId(int studentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_MARKS,
                COL_MARK_STUDENT_ID + "=?",
                new String[]{String.valueOf(studentId)});
    }

    /**
     * Get all marks (for analytics).
     */
    public List<Marks> getAllMarks() {
        List<Marks> marksList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MARKS,
                null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            marksList.add(cursorToMarks(cursor));
        }
        cursor.close();
        return marksList;
    }

    /**
     * Get all averages for analytics.
     */
    public List<Double> getAllAverages() {
        List<Double> averages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_AVERAGE + " FROM " + TABLE_MARKS, null);
        while (cursor.moveToNext()) {
            averages.add(cursor.getDouble(0));
        }
        cursor.close();
        return averages;
    }

    /**
     * Get pass count.
     */
    public int getPassCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MARKS
                        + " WHERE " + COL_RESULT_STATUS + "='PASS'", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    /**
     * Get fail count.
     */
    public int getFailCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MARKS
                        + " WHERE " + COL_RESULT_STATUS + "='FAIL'", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    /**
     * Get class average.
     */
    public double getClassAverage() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT AVG(" + COL_AVERAGE + ") FROM " + TABLE_MARKS, null);
        double avg = 0;
        if (cursor.moveToFirst()) avg = cursor.getDouble(0);
        cursor.close();
        return avg;
    }

    /**
     * Get the top scorer student ID.
     */
    public int getTopScorerStudentId() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_MARK_STUDENT_ID + " FROM " + TABLE_MARKS
                        + " ORDER BY " + COL_AVERAGE + " DESC LIMIT 1", null);
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        return id;
    }

    /**
     * Get count of weak students (average < 50).
     */
    public int getWeakStudentCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MARKS
                        + " WHERE " + COL_AVERAGE + " < 50", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // ══════════════════════════════════════════════
    //  ANNOUNCEMENT OPERATIONS
    // ══════════════════════════════════════════════

    /**
     * Add a new announcement for a specific class/section.
     */
    public long addAnnouncement(Announcement announcement) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ANNOUNCE_CLASS, announcement.getClassSection());
        cv.put(COL_ANNOUNCE_TITLE, announcement.getTitle());
        cv.put(COL_ANNOUNCE_MESSAGE, announcement.getMessage());
        cv.put(COL_ANNOUNCE_TIMESTAMP, announcement.getTimestamp());
        return db.insert(TABLE_ANNOUNCEMENTS, null, cv);
    }

    /**
     * Get announcements for a specific class/section, newest first.
     */
    public List<Announcement> getAnnouncementsByClass(String classSection) {
        List<Announcement> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ANNOUNCEMENTS,
                null,
                COL_ANNOUNCE_CLASS + "=?",
                new String[]{classSection},
                null, null,
                COL_ANNOUNCE_TIMESTAMP + " DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToAnnouncement(cursor));
        }
        cursor.close();
        return list;
    }

    /**
     * Get all announcements (for teacher view), newest first.
     */
    public List<Announcement> getAllAnnouncements() {
        List<Announcement> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ANNOUNCEMENTS,
                null, null, null, null, null,
                COL_ANNOUNCE_TIMESTAMP + " DESC");

        while (cursor.moveToNext()) {
            list.add(cursorToAnnouncement(cursor));
        }
        cursor.close();
        return list;
    }

    /**
     * Delete an announcement by ID.
     */
    public int deleteAnnouncement(int announceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ANNOUNCEMENTS,
                COL_ANNOUNCE_ID + "=?",
                new String[]{String.valueOf(announceId)});
    }

    private Announcement cursorToAnnouncement(Cursor cursor) {
        return new Announcement(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ANNOUNCE_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ANNOUNCE_CLASS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ANNOUNCE_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ANNOUNCE_MESSAGE)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ANNOUNCE_TIMESTAMP))
        );
    }

    // ══════════════════════════════════════════════
    //  HELPER METHODS
    // ══════════════════════════════════════════════

    private Student cursorToStudent(Cursor cursor) {
        return new Student(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_STUDENT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLL_NUMBER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CLASS_SECTION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_AGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_GENDER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT))
        );
    }

    private Marks cursorToMarks(Cursor cursor) {
        Marks marks = new Marks();
        marks.setMarkId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MARK_ID)));
        marks.setStudentId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MARK_STUDENT_ID)));
        marks.setSubject1(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT1)));
        marks.setSubject2(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT2)));
        marks.setSubject3(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT3)));
        marks.setSubject4(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT4)));
        marks.setSubject5(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT5)));
        marks.setAttendance(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATTENDANCE)));
        marks.setTotal(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL)));
        marks.setAverage(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AVERAGE)));
        marks.setGrade(cursor.getString(cursor.getColumnIndexOrThrow(COL_GRADE)));
        marks.setResultStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_STATUS)));
        marks.setRemarks(cursor.getString(cursor.getColumnIndexOrThrow(COL_REMARKS)));
        return marks;
    }
}
