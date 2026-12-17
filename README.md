# Smart Expense Tracker

An Android app for recording daily expenses and keeping track of a monthly budget. Amounts are shown in rupees (Rs.).

## Features

- **Dashboard:** see your total balance, monthly expenses and recent transactions.
- **Add expenses:** enter an amount, category, description and date.
- **Expense history:** browse all recorded transactions and delete the ones you don't need.
- **Monthly budget:** set a budget, see the remaining amount and follow your progress on a progress bar, with space for budget warnings.

## Screens

| Screen | Layout file |
| --- | --- |
| Dashboard | `activity_main.xml` |
| Add Expense | `activity_add_expense.xml` |
| Expense History | `activity_history.xml` |
| Expense list item | `item_expense.xml` |

## Built With

- Android XML layouts
- AndroidX RecyclerView, ConstraintLayout and NestedScrollView
- Android Studio

## Getting Started

### Requirements

- Android Studio
- An Android emulator or a physical Android device

### Installation

1. Clone this repository, replacing the address with your own:
   ```bash
   git clone https://github.com/your-username/your-repository.git
   ```
2. Open the project folder in Android Studio.
3. Wait for Gradle sync to finish.
4. Select a device or emulator and click **Run**.

## How to Use

1. Tap **Set Monthly Budget** to enter your budget.
2. Tap **+ Add New Expense**, fill in the details and tap **Save Expense**.
3. Tap **View Expense History** to review or delete expenses.

## Contributing

Suggestions and pull requests are welcome.
