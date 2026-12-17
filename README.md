# 💰 Personal Expense Tracker

### An Android Application for Smart Personal Finance Management

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Java](https://img.shields.io/badge/Language-Java-orange?logo=java)
![XML](https://img.shields.io/badge/UI-XML-blue)
![SQLite](https://img.shields.io/badge/Database-SQLite-lightgrey?logo=sqlite)
![Android Studio](https://img.shields.io/badge/IDE-Android%20Studio-green?logo=androidstudio)

## 📌 Project Overview

**Personal Expense Tracker** is an Android application developed to help users manage their personal finances efficiently.

The application allows users to record income and expenses, monitor their available balance, manage transaction history, set monthly spending budgets, and analyze their financial activities through interactive charts.

It also provides additional features such as Dark Mode and PIN-based App Lock to improve usability and privacy.

The application uses Java for application logic, XML for user interface design, and SQLite for local database management.

## ✨ Features

### 1. Dashboard
- Displays total balance, income, and expenses.
- Provides quick access to application modules.
- Supports setting an opening balance.
- Automatically updates financial summaries.

### 2. Income Management
- Add income transactions.
- Enter amount, category, and description.
- Supports categories such as Salary, Business, Allowance, and Other.

### 3. Expense Management
- Record daily expenses.
- Select expense categories.
- Enter amount and description.
- Automatically updates the dashboard and budget.

### 4. Transaction History
- View all recorded transactions.
- Edit existing transactions.
- Delete transactions with confirmation.
- Filter transactions by All, Income, and Expense.
- Display transaction dates and amounts.

### 5. Monthly Budget Management
- Set a monthly spending limit.
- Track total expenses for the current month.
- View remaining budget.
- Display budget usage through a progress bar.
- Show warnings when spending approaches or exceeds the budget.

### 6. Monthly Analytics
- Select a month to view financial summaries.
- Display monthly income.
- Display monthly expenses.
- Calculate monthly savings.
- Visualize expenses by category using a Pie Chart.
- Compare income and expenses using a Bar Chart.

### 7. Dark Mode
- Switch between Light Mode and Dark Mode.
- Save the selected theme preference.

### 8. PIN-Based App Lock
- Create a four-digit PIN.
- Verify the PIN to access the application.
- Store PIN settings locally using SharedPreferences.

### 9. Data Persistence
- Store transaction records using SQLite.
- Maintain financial records locally.
- Support inserting, retrieving, updating, and deleting transactions.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | User interface design |
| Android Studio | Development environment |
| SQLite | Local database management |
| SharedPreferences | Store app preferences, budget, and PIN settings |
| MPAndroidChart | Pie Chart and Bar Chart visualization |
| Android SDK | Android application development |

## 📱 Application Modules

| Module | Description |
|---|---|
| Dashboard | Displays balance, income, and expenses |
| Income Management | Records income transactions |
| Expense Management | Records daily expenses |
| Transaction History | Displays, edits, deletes, and filters transactions |
| Budget Management | Tracks monthly spending limits |
| Monthly Analytics | Displays financial summaries and charts |
| Theme Settings | Supports Light Mode and Dark Mode |
| App Lock | Provides PIN-based access control |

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

SQLite is used to perform CRUD operations:

- Create transaction records.
- Read transaction records.
- Update transaction details.
- Delete transaction records.

Additional application preferences, including theme settings, budget information, and PIN settings, are stored using SharedPreferences.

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
│   │       │           ├── LockActivity.java
│   │       │           └── DatabaseHelper.java
│   │       │
│   │       ├── res/
│   │       │   └── layout/
│   │       │       ├── activity_main.xml
│   │       │       ├── activity_history.xml
│   │       │       ├── activity_analytics.xml
│   │       │       └── activity_lock.xml
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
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

Create a folder named `screenshots` in the project directory and add screenshots of your actual application.

Suggested screenshots:

- Dashboard
- Add Income
- Add Expense
- Transaction History
- Monthly Budget
- Monthly Analytics
- Expense Pie Chart
- Income vs Expenses Bar Chart
- Dark Mode
- PIN Lock Screen

Example Markdown:

```markdown
![Dashboard](screenshots/dashboard.png)

![Transaction History](screenshots/history.png)

![Monthly Budget](screenshots/budget.png)

![Monthly Analytics](screenshots/analytics.png)
```

## 🔮 Future Enhancements

- Recurring income and expense transactions.
- Savings goals and progress tracking.
- Cloud backup and data synchronization.
- PDF and Excel financial reports.
- Advanced financial insights and spending recommendations.
- Improved account security and recovery options.

## 🎯 Project Outcomes

This project demonstrates practical knowledge of:

- Android application development.
- Java programming.
- XML-based user interface design.
- SQLite database integration.
- CRUD operations.
- Activity navigation.
- Data persistence using SharedPreferences.
- Financial data visualization.
- Monthly budget tracking.
- Basic application access control.

## 👩‍💻 Developer

**UJWALA.A**

Android Application Development Project

GitHub: [@ujwala42](https://github.com/ujwala42)

## 📄 License

This project is developed for educational and learning purposes.

---

⭐ If you find this project useful, consider giving this repository a star!
