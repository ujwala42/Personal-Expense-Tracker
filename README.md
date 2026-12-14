# 💰 Personal Expense Tracker

### An Android Application for Smart Personal Finance Management

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Java](https://img.shields.io/badge/Language-Java-orange?logo=java)
![XML](https://img.shields.io/badge/UI-XML-blue)
![Database](https://img.shields.io/badge/Database-SQLite-lightgrey?logo=sqlite)
![IDE](https://img.shields.io/badge/IDE-Android%20Studio-green?logo=androidstudio)

## 📌 Project Overview

**Personal Expense Tracker** is an Android application designed to help users manage their personal finances efficiently. It allows users to record income and expenses, monitor their available balance, manage transaction history, and view monthly financial summaries.

The application provides a simple and user-friendly interface that makes tracking daily financial activities easier and more organized.

## ✨ Features

- **Dashboard:** Displays total balance, income, and expenses.
- **Add Income:** Record income with amount, category, and description.
- **Add Expense:** Track daily expenses with different categories.
- **Transaction History:** View all previously recorded transactions.
- **Edit Transactions:** Update existing transaction details.
- **Delete Transactions:** Remove transactions with confirmation.
- **Transaction Filters:** Filter records by All, Income, and Expense.
- **Monthly Analytics:** Select a month and view monthly income, expenses, and savings.
- **Data Persistence:** Store transaction records using SQLite database.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | User interface design |
| Android Studio | Development environment |
| SQLite | Local database management |
| Android SDK | Android application development |

## 📱 Application Modules

### 1. Dashboard
Displays total balance, total income, total expenses, and quick action buttons.

### 2. Income Management
Allows users to add income details with categories and descriptions.

### 3. Expense Management
Allows users to record daily expenses under different categories.

### 4. Transaction History
Displays transaction records and supports editing, deleting, and filtering.

### 5. Monthly Analytics
Provides a monthly financial summary showing:
- Total monthly income
- Total monthly expenses
- Net monthly savings

## 🗄️ Database Structure

**Database Name:** `ExpenseTracker.db`

**Table Name:** `transactions`

| Column | Data Type | Description |
|---|---|---|
| id | INTEGER | Primary key |
| type | TEXT | Income or Expense |
| amount | REAL | Transaction amount |
| category | TEXT | Transaction category |
| description | TEXT | Transaction description |
| date | TEXT | Transaction timestamp |

SQLite is used to insert, retrieve, update, and delete transaction records.

## 📂 Project Structure

```text
Personal-Expense-Tracker/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/
│   │       │       └── personalexpensetracker/
│   │       │           ├── MainActivity.java
│   │       │           ├── HistoryActivity.java
│   │       │           ├── AnalyticsActivity.java
│   │       │           └── DatabaseHelper.java
│   │       │
│   │       ├── res/
│   │       │   └── layout/
│   │       │       ├── activity_main.xml
│   │       │       ├── activity_history.xml
│   │       │       └── activity_analytics.xml
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle
│
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

## 🚀 Installation and Setup

Follow these steps to run the project:

1. Clone this repository:

```bash
git clone https://github.com/ujwala42/Personal-Expense-Tracker.git
```

2. Open Android Studio.

3. Select **Open** and choose the cloned project folder.

4. Allow Gradle to sync and download the required dependencies.

5. Connect an Android device or start an emulator.

6. Click **Run** to launch the application.

## 📸 Application Screenshots

Add screenshots of your actual application in a folder named `screenshots`.

Suggested screenshots:

- Dashboard
- Add Income
- Add Expense
- Transaction History
- Edit Transaction
- Monthly Analytics

You can display them here:

```markdown
![Dashboard](screenshots/dashboard.png)

![Transaction History](screenshots/history.png)

![Monthly Analytics](screenshots/analytics.png)
```

## 🔮 Future Enhancements

- User authentication and profile management.
- Monthly budget planning.
- Expense category charts and visual reports.
- Spending limit notifications.
- Cloud backup and synchronization.
- PDF and Excel report generation.
- Dark mode support.

## 🎯 Project Outcomes

This project helped demonstrate practical knowledge of:

- Android application development.
- Java programming.
- XML-based user interface design.
- SQLite database integration.
- CRUD operations.
- Activity navigation and data management.

## 👩‍💻 Developer

**UJWALA.A**

Android Application Development Project

GitHub: [@ujwala42](https://github.com/ujwala42)

## 📄 License

This project is developed for educational and learning purposes.

---

⭐ If you find this project useful, consider giving this repository a star!
