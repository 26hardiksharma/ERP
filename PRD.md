# 📄 PRODUCT REQUIREMENTS DOCUMENT (PRD)

## 🏷️ Product Name
**EduTrack – Student Management & Analytics App**

---

## 1. 🎯 Objective

To build a **native Android (Java-based)** application that enables:

- Teachers to manage student data, marks, and performance  
- Students to view their academic performance  
- Generate **analytics and visual insights** at class level  
- Store and manage data locally using SQLite  

---

## 2. 👥 Target Users

### 👨‍🏫 Teacher (Primary User)
- Add/edit/delete students  
- Enter marks and attendance  
- View class analytics and reports  
- Export/share student performance  

### 🎓 Student (Secondary User)
- View personal academic records  
- View grades and analytics  
- Receive notifications  

---

## 3. 📱 Platform & Tech Stack

| Component | Technology |
|----------|------------|
| Platform | Android |
| Language | **Java (strictly, no Kotlin)** |
| Database | SQLite |
| UI | XML layouts |
| Storage | SharedPreferences + Internal Storage |
| Notifications | NotificationManager + PendingIntent |
| Charts | MPAndroidChart |

---

## 4. 🔐 Authentication System

### Teacher Login
- Username + Password  
- Stored in SQLite or SharedPreferences  

### Student Login
- Roll Number + Password / DOB  
- Authenticated via SQLite  

### Features
- Role-based navigation  
- Session persistence using SharedPreferences  
- Logout functionality  

---

## 5. 🧩 Core Features

### Teacher Module

#### Dashboard
- Add Student  
- View Students  
- Reports & Analytics  
- Settings  

#### Student Management (Multi-Step Form)

**Step 1: Personal Info**
- Name  
- Roll No (unique)  
- Class/Section  
- Age  
- Gender  
- Contact  

**Step 2: Academic Info**
- Subject marks (5 subjects)  
- Attendance  
- Remarks  

#### Validation Rules
- All fields required  
- Marks: 0–100  
- Attendance: 0–100  
- Unique roll number  
- Button enabled only when valid  

#### CRUD Operations

| Operation | Description |
|----------|------------|
| Create | Add student |
| Read | View list/details |
| Update | Edit records |
| Delete | Remove student |

#### Student List Screen
- ListView / RecyclerView  
- Search by name/roll  
- Filter by class  
- Click → Detail view  

#### Student Detail Screen
Displays:
- Personal info  
- Subject marks  
- Total, average  
- Grade  
- Pass/Fail  
- Attendance  

Buttons:
- Edit  
- Delete  
- Share  

---

### Student Module

#### Dashboard
- View Profile  
- View Results  
- View Analytics  

#### Features
- View marks and grades  
- See performance trends  
- Notification alerts  

---

## 6. 📊 Analytics Module

### Metrics
- Mean  
- Median  
- Mode  
- Min / Max  
- Standard Deviation  
- Pass/Fail ratio  

### Charts
- Bar Chart → Student vs Marks  
- Pie Chart → Pass/Fail  
- Line Chart → Trends  
- Histogram → Distribution  
- Bell Curve (Grouped ranges)  

### Bell Curve Ranges
- 0–20  
- 21–40  
- 41–60  
- 61–80  
- 81–100  

### Insights
- Class average  
- Top score  
- Weak students  
- Performance clustering  

---

## 7. 🧠 Business Logic

### Grade System

| Marks | Grade |
|------|------|
| 90+ | A+ |
| 80–89 | A |
| 70–79 | B |
| 60–69 | C |
| 50–59 | D |
| <50 | F |

### Pass Criteria
- All subjects ≥ passing marks  
- Attendance ≥ threshold  

---

## 8. 🗃️ Database Design

### Users
- user_id  
- username  
- password  
- role  

### Students
- student_id  
- name  
- roll_number  
- class_section  
- age  
- gender  
- contact  

### Marks
- mark_id  
- student_id  
- subject1–5  
- attendance  
- total  
- average  
- grade  
- result_status  
- remarks  

---

## 9. 🔔 Notifications
- Student added  
- Low performance alert  
- Attendance warning  
- Daily reminders  

---

## 10. 💾 Data Persistence

### SharedPreferences
- login session  
- role  
- settings  

### Internal Storage
- export reports  

---

## 11. 📁 File Handling

### Export
- Save `.txt` file  
- Contains student data  

### Read
- Load saved reports  

---

## 12. 🔄 Intents

### Explicit
- Activity navigation  

### Implicit
- Share report  
- Send email  
- Open dialer  

---

## 13. ⚠️ Error Handling
- Toasts for input errors  
- AlertDialogs for critical issues  
- Validation checks  

---

## 14. 🎨 UI/UX Guidelines

### Layouts
- ConstraintLayout (main screens)  
- LinearLayout (forms)  
- ScrollView (long forms)  

### Design
- Clean UI  
- Consistent colors  
- Proper spacing  

---

## 15. 🔄 Activity Lifecycle

| Method | Usage |
|------|------|
| onCreate | Initialize |
| onStart | Refresh data |
| onResume | Reload updates |
| onPause | Save state |
| onDestroy | Cleanup |

---

## 16. 📈 Performance Requirements
- Fast DB operations  
- Smooth UI  
- Efficient charts  

---

## 17. 🔒 Security
- Basic authentication  
- Input validation  

---

## 18. 📦 MVP Scope
- Teacher login  
- Add/view/edit/delete students  
- SQLite storage  
- Basic analytics  
- Student login  
- Charts  

---

## 19. 🚀 Future Enhancements
- Firebase sync  
- PDF export  
- Attendance tracking  
- Dark mode  
- Multi-class support  

---

## 20. 🧱 Architecture

```
Activities/
  - LoginActivity
  - MainActivity
  - AddStudentActivity
  - MarksActivity
  - StudentListActivity
  - StudentDetailActivity
  - AnalyticsActivity

Database/
  - DatabaseHelper

Models/
  - Student
  - Marks
  - User

Utils/
  - ValidationUtils
  - FileHelper
  - PreferenceManager
```

---

## 21. 🧪 Testing
- Input validation  
- CRUD operations  
- Login flow  
- Analytics accuracy  
- Navigation  

---

## 22. 🧭 User Flow

### Teacher
Login → Dashboard → Add Student → Enter Marks → Save → View List → Analytics  

### Student
Login → View Profile → View Results → Analytics  

---

## ✅ Summary

This project demonstrates:
- Full Android (Java) development  
- Database + CRUD  
- UI/UX design  
- Analytics & visualization  
- Business logic implementation  
