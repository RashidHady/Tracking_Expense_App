# Build ExpenseApp Yourself: A Beginner-Friendly Java and Android Guide

This guide teaches you how this exact Expense Tracker application is structured and how to rebuild it yourself. The goal is not to memorize or copy the current files. The goal is to understand why every part exists so that you can create the same app again from an empty Android Studio project.

The app is written in Java, uses XML for its screens, SQLite for local data, `SharedPreferences` for the current login session and cached tips, Firebase Authentication when configured, and Android platform APIs for location and networking.

## How to use this guide

Read Parts I and II once, then build the milestones in Part III in order. Type the examples yourself instead of copying them. At every checkpoint, run the app and do not continue until you can explain what your code does.

Use these major sections to navigate:

- **Part I:** Java syntax and object-oriented programming
- **Part II:** Activities, XML, resources, lifecycle, and navigation
- **Part III:** Building the complete app one milestone at a time
- **Part IV:** Location, networking, caching, and Firebase
- **Part V:** Complete end-to-end data flows
- **Part VI:** How the existing project files connect
- **Part VII:** Testing and debugging
- **Part VIII:** Security and production improvements
- **Part IX:** A learning method and four-week study plan
- **Part X:** Final rebuild checklist

---

## 1. What you will be able to do

After working through this guide carefully, you should be able to:

- Read and write basic Java confidently.
- Explain classes, objects, constructors, methods, fields, interfaces, inheritance, encapsulation, abstraction, and polymorphism.
- Understand how an Android project is organized.
- Build screens with XML and control them from Java.
- Move between screens with `Intent`.
- Validate user input.
- Create SQLite tables and implement CRUD operations.
- Keep a user signed in with `SharedPreferences`.
- Request Android permissions and read a location.
- Call a web API without blocking the screen.
- Use Firebase email/password authentication.
- Understand the Android Activity lifecycle.
- Debug and test an Android app.
- Rebuild this entire Expense Tracker in a sensible order.

Do not try to learn everything in one sitting. Build one milestone, test it, explain it aloud, and only then continue.

---

## 2. First understand what the app does

The user journey is:

1. The app opens a splash screen.
2. The app checks whether a user session already exists.
3. A new user signs up, or an existing user logs in.
4. The home screen displays income, expenses, and the remaining balance.
5. The user adds income or an expense.
6. The transaction is saved in a local SQLite database.
7. The history screen displays, searches, filters, edits, and deletes transactions.
8. The tips screen shows a local financial tip and loads a motivational quote from a web API.
9. The user can log out, which clears the saved session.

The most important formula is:

```text
balance = total income - total expenses
```

The most important data relationship is:

```text
one User  ---- has many ---->  Transactions
```

Every transaction contains a `userId`. That prevents one user from seeing another user's transactions.

---

## 3. The project structure

These are the folders and files you need to recognize:

```text
ExpenseApp/
├── build.gradle.kts                 Project-level build configuration
├── settings.gradle.kts              Declares the project and modules
├── gradle/
│   └── libs.versions.toml            Dependency versions
└── app/
    ├── build.gradle.kts              Android app configuration/dependencies
    ├── google-services.json          Your Firebase project configuration
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml   Screens, permissions, app entry point
        │   ├── java/com/example/expenseapp/
        │   │   ├── *Activity.java    Screen controllers
        │   │   ├── User.java         User model
        │   │   ├── Transaction.java  Transaction model
        │   │   ├── *Contract.java    Database names/constants
        │   │   ├── DatabaseHelper.java
        │   │   ├── SessionManager.java
        │   │   ├── FirebaseAuthGateway.java
        │   │   ├── LocationCaptureHelper.java
        │   │   └── TipsRepository.java
        │   └── res/
        │       ├── layout/            Screen and list-item XML
        │       ├── drawable/          Icons and shape backgrounds
        │       ├── menu/              Navigation menu XML
        │       └── values/            Strings, colors, and themes
        ├── test/                      Local JVM tests
        └── androidTest/               Tests that run on Android
```

### The main rule

In a traditional Java/XML Android app:

- XML describes what a screen looks like.
- An Activity controls what the screen does.
- Model classes represent the data.
- Helper/repository classes perform specialized work.
- The manifest tells Android which screens and permissions exist.
- Gradle downloads libraries and builds the app.

---

## 4. The architecture of this app

This project uses a simple layered structure rather than a strict architecture framework.

```text
User touches XML View
        |
        v
Activity handles the event
        |
        +------> Model object
        |
        +------> DatabaseHelper ------> SQLite
        |
        +------> SessionManager ------> SharedPreferences
        |
        +------> FirebaseAuthGateway -> Firebase Auth
        |
        +------> TipsRepository ------> Web API + cache
        |
        +------> LocationCaptureHelper -> Android location service
```

The app's classes have these responsibilities:

| Part | Responsibility | Real examples |
|---|---|---|
| View | Display information and receive input | `activity_main.xml`, `item_history.xml` |
| Controller | Connect Views to application actions | `MainActivity`, `HistoryActivity` |
| Model | Represent one data item | `User`, `Transaction` |
| Data access | Create/query/update/delete stored data | `DatabaseHelper` |
| Constants | Provide one safe source for database names | `UserContract`, `TransactionContract` |
| Session service | Remember the signed-in user | `SessionManager` |
| External-service adapter | Hide Firebase details | `FirebaseAuthGateway` |
| Repository | Fetch and cache tip data | `TipsRepository` |
| Utility/helper | Perform a focused reusable operation | `LocationCaptureHelper` |

This separation is an example of the **single responsibility principle**: one class should have one main reason to change.

---

# Part I: Java You Need for This App

## 5. Variables and data types

A variable is a named place that stores a value.

```java
String title = "Salary";
double amount = 250000.0;
long userId = 1L;
boolean loggedIn = true;
int day = 25;
```

Common types used by this app:

| Type | Example | Use |
|---|---|---|
| `int` | `25` | Small whole numbers, indexes, request codes |
| `long` | `1L` | Database IDs and timestamps |
| `double` | `1500.50` | Transaction amounts |
| `boolean` | `true` | Yes/no state |
| `String` | `"Food"` | Text |
| `Calendar` | `Calendar.getInstance()` | A selected date |
| `List<Transaction>` | many transactions | A collection of objects |

Java is statically typed. This means you must say what kind of value a variable holds.

```java
double amount = 5000.0;  // valid
// amount = "Five thousand";  // invalid: String is not a double
```

### `final`

`final` means that a variable cannot be assigned a different value after it is initialized.

```java
private final String title;
```

The `Transaction` model uses `final` for properties that should not change after construction. Its database `id` is not final because SQLite assigns it later.

---

## 6. Conditions and loops

### Conditions

Conditions allow the program to make decisions:

```java
if (amount <= 0) {
    amountEditText.setError("Amount must be greater than zero");
    return;
}
```

`return` stops the current method. This pattern is called a **guard clause**. It keeps invalid data from reaching the database.

Several related decisions can use `if`, `else if`, and `else`:

```java
if (type.equals("income")) {
    // show income
} else if (type.equals("expense")) {
    // show expense
} else {
    // unknown type
}
```

Compare Java strings with `.equals()`, not `==`.

```java
"income".equals(type);  // safe and correct
```

`==` checks whether two object references point to the same object. `.equals()` checks whether their content is equal.

### Loops

The history screen repeats one operation for every transaction:

```java
for (Transaction transaction : transactions) {
    // create and display one transaction row
}
```

The database reads every result row with:

```java
while (cursor.moveToNext()) {
    // turn the current database row into an object
}
```

---

## 7. Methods

A method is a named block of behavior.

```java
private String formatMoney(double amount) {
    return "TZS " + amount;
}
```

Read it from left to right:

- `private`: only this class can call it;
- `String`: it returns text;
- `formatMoney`: its name;
- `double amount`: it receives one number;
- `return`: sends the result to the caller.

A method returning nothing uses `void`:

```java
private void loadSummary() {
    // update the screen
}
```

Good methods do one understandable job. Compare:

```java
private void login()
private void loadSummary()
private void showDatePicker()
private void saveExpense()
private void confirmDelete(Transaction transaction)
```

The names explain the intent without needing to inspect every line.

---

## 8. Classes and objects

A **class** is a blueprint. An **object** is one real instance created from that blueprint.

```java
public class User {
    private String name;
}
```

`User` is a class.

```java
User user = new User("Asha", "asha@example.com", "secret");
```

`user` is an object.

You can create many objects from one class:

```java
User firstUser = new User("Asha", "asha@example.com", "secret");
User secondUser = new User("Juma", "juma@example.com", "secret");
```

Each object has its own values.

---

## 9. Fields, constructors, getters, and setters

Fields hold an object's state:

```java
private long id;
private final String name;
private final String email;
```

A constructor creates a valid new object:

```java
public User(String name, String email, String password) {
    this.name = name;
    this.email = email;
    this.password = password;
}
```

`this.name` means “the field belonging to this object.” The plain `name` is the constructor parameter.

Private fields are accessed through methods:

```java
public String getName() {
    return name;
}

public void setId(long id) {
    this.id = id;
}
```

This is **encapsulation**. The internal state is protected, and the class decides how other code may access it.

### Practice

Without looking at `Transaction.java`, write a class with:

- `id`
- `userId`
- `type`
- `title`
- `amount`
- `date`
- `location`
- `notes`
- one constructor
- getters for all fields
- a setter only for `id`

Then compare your result with the real file.

---

## 10. Access modifiers

| Modifier | Meaning |
|---|---|
| `public` | Accessible from any class |
| `private` | Accessible only inside the same class |
| `protected` | Accessible in the class and its subclasses |
| no modifier | Accessible inside the same package |

Use the smallest visibility that works. Fields should normally be `private`.

---

## 11. `static`, constants, and utility classes

A normal field belongs to an object. A `static` field belongs to the class itself.

```java
public static final String TYPE_INCOME = "income";
```

This is a constant:

- `public`: other classes may use it;
- `static`: no object is needed;
- `final`: the value cannot change.

Use it like this:

```java
TransactionContract.TransactionEntry.TYPE_INCOME
```

The contract and helper classes have private constructors:

```java
private TransactionContract() {
}
```

This prevents code from creating meaningless objects such as:

```java
// new TransactionContract(); // deliberately not allowed
```

---

## 12. The four main OOP ideas in this app

### 12.1 Encapsulation

Encapsulation keeps data and the operations on it together while hiding internal details.

Examples:

- `Transaction` keeps its fields private.
- `SessionManager` hides `SharedPreferences` keys.
- `DatabaseHelper` hides SQL and cursor handling from Activities.

An Activity calls:

```java
dbHelper.insertTransaction(transaction);
```

It does not need to know the exact SQL statement used.

### 12.2 Abstraction

Abstraction gives the caller a simple operation and hides complexity.

```java
LocationCaptureHelper.capture(this, locationEditText);
```

That one line hides permission checks, provider selection, timeout handling, last-known locations, and formatting coordinates.

### 12.3 Inheritance

Inheritance lets one class receive behavior from a parent class.

```java
public class MainActivity extends AppCompatActivity
```

`MainActivity` inherits Android Activity behavior from `AppCompatActivity`, including lifecycle handling, `setContentView`, `findViewById`, `startActivity`, and more.

Do not use inheritance merely to remove duplicate code. Use it when the child really **is a kind of** the parent.

### 12.4 Polymorphism

Polymorphism allows a parent or interface type to represent different implementations.

The Activity lifecycle is polymorphic:

```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
}
```

Android can treat every screen as an Activity and still call the version of `onCreate` written for that particular Activity.

The Firebase callback is another example:

```java
public interface Callback {
    void onSuccess();
    void onFailure(String message);
}
```

Each caller provides its own behavior for success and failure.

---

## 13. Interfaces and callbacks

An interface describes what must be done but not exactly how:

```java
public interface Callback {
    void onSuccess();
    void onFailure(String message);
}
```

The login screen supplies an implementation:

```java
new FirebaseAuthGateway.Callback() {
    @Override
    public void onSuccess() {
        // continue into the app
    }

    @Override
    public void onFailure(String message) {
        // show the error
    }
}
```

This is important because Firebase and network requests finish later. The method starts the work now, then calls the callback when the result is ready.

---

## 14. Lambdas and event listeners

This:

```java
saveButton.setOnClickListener(v -> saveExpense());
```

is a short lambda form of:

```java
saveButton.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        saveExpense();
    }
});
```

Both mean: “when the button is clicked, call `saveExpense()`.”

Use the longer form at first if it makes the interface and callback easier to understand. Then learn the shorter lambda form.

---

## 15. Exceptions

An exception represents a problem that happens while code is running.

Text cannot always be converted to a number:

```java
double amount;
try {
    amount = Double.parseDouble(amountText);
} catch (NumberFormatException exception) {
    amountEditText.setError("Enter a valid amount");
    return;
}
```

The `try` block contains code that may fail. The `catch` block handles that failure without crashing the app.

Do not use `catch (Exception ignored)` everywhere. Catch the most specific exception you can, and decide what the user should experience when it occurs.

---

## 16. Collections and generics

The history is represented as:

```java
List<Transaction> transactions = new ArrayList<>();
```

`List<Transaction>` means a list that may contain only `Transaction` objects. The angle brackets are Java generics. They give type safety:

```java
transactions.add(transaction); // valid
// transactions.add(user);     // invalid
```

---

# Part II: Android Fundamentals

## 17. What an Activity is

An Activity is a controller for one app screen. This app has:

| Activity | Screen |
|---|---|
| `SplashActivity` | Opening splash |
| `LoginActivity` | Login |
| `SignUpActivity` | Create account |
| `MainActivity` | Dashboard |
| `AddExpenseActivity` | Add/edit expense |
| `AddIncomeActivity` | Add/edit income |
| `HistoryActivity` | View/search/filter/edit/delete |
| `TipsActivity` | Financial tips and online quote |

Every Activity must normally:

1. extend `AppCompatActivity`;
2. be listed in `AndroidManifest.xml`;
3. choose a layout in `onCreate`; and
4. connect to views with `findViewById`.

Example:

```java
public class ExampleActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_example);

        Button button = findViewById(R.id.exampleButton);
        button.setOnClickListener(v -> doSomething());
    }
}
```

---

## 18. The Activity lifecycle

Important lifecycle methods are:

```text
onCreate -> onStart -> onResume
                         |
                      screen active
                         |
                      onPause -> onStop -> onDestroy
```

### `onCreate`

Use it to:

- set the layout;
- initialize helpers;
- find Views;
- attach event listeners; and
- restore initial state.

### `onResume`

Use it for data that may have changed while another screen was open.

The dashboard calls `loadSummary()` in `onResume`. Therefore, after adding a transaction and returning, the totals refresh automatically.

The history screen also reloads transactions in `onResume`. Therefore, after editing a transaction and returning, the list refreshes.

### `onDestroy`

Use it to release resources owned by the Activity:

```java
@Override
protected void onDestroy() {
    if (dbHelper != null) {
        dbHelper.close();
    }
    super.onDestroy();
}
```

The tips screen shuts down its background executor here.

---

## 19. XML layouts and Java controllers

An XML View might be:

```xml
<Button
    android:id="@+id/saveButton"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/save_expense" />
```

The Java Activity obtains that View:

```java
Button saveButton = findViewById(R.id.saveButton);
```

The IDs must match exactly.

### Important XML values

| Value | Meaning |
|---|---|
| `match_parent` | Fill the available parent size |
| `wrap_content` | Use only the size needed |
| `0dp` in `ConstraintLayout` | Match the constraints |
| `dp` | Density-independent size for layout |
| `sp` | Scaled size for text |
| `@string/name` | Value from `strings.xml` |
| `@color/name` | Value from `colors.xml` |
| `@drawable/name` | Image or drawable resource |
| `@+id/name` | Create a new View ID |
| `@id/name` | Refer to an existing View ID |

Keep user-visible text in `strings.xml`. This avoids duplicated text and makes translation possible.

---

## 20. ConstraintLayout

`ConstraintLayout` positions each View relative to its parent or other Views.

```xml
app:layout_constraintStart_toStartOf="parent"
app:layout_constraintEnd_toEndOf="parent"
app:layout_constraintTop_toBottomOf="@id/title"
```

This means:

- align the View's left/start edge with the parent;
- align its right/end edge with the parent; and
- place its top below the `title` View.

A View should have enough horizontal and vertical constraints to determine its position.

---

## 21. Resources

Android generates an `R` class from everything in `res/`.

```java
R.layout.activity_main
R.id.totalBalanceValue
R.string.total_balance
R.color.primary_green
R.drawable.ic_salary
R.menu.bottom_nav_menu
```

You do not write the `R` class. Android Studio generates it. If `R` becomes red, first look for an error in an XML resource file.

---

## 22. The AndroidManifest

The manifest declares app-level facts.

Permissions used here:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

Activities used here:

```xml
<activity android:name=".MainActivity" />
```

The launcher Activity has:

```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```

That tells Android which screen opens when the user taps the app icon.

---

## 23. Context

`Context` gives code access to Android services and resources.

Activities are Contexts, so inside an Activity you can use:

```java
new DatabaseHelper(this);
Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
getString(R.string.app_name);
startActivity(intent);
```

A repository that should not keep an Activity alive uses the application context:

```java
this.context = context.getApplicationContext();
```

This helps avoid memory leaks.

---

## 24. Intents and navigation

An explicit Intent opens a known Activity:

```java
Intent intent = new Intent(this, HistoryActivity.class);
startActivity(intent);
```

An Intent may carry small values:

```java
intent.putExtra("transaction_id", transaction.getId());
```

The destination reads it:

```java
long id = getIntent().getLongExtra("transaction_id", -1);
```

`-1` means that no valid transaction ID was supplied.

### Clearing the back stack

After login:

```java
intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);
```

This prevents the Back button from returning to the login screen.

### `finish()`

`finish()` closes the current Activity. The splash screen calls it so Back does not reopen the splash.

---

## 25. Toasts, errors, and dialogs

Use a field error when the user can correct a specific input:

```java
emailEditText.setError("Enter a valid email address");
emailEditText.requestFocus();
```

Use a Toast for brief feedback:

```java
Toast.makeText(this, "Expense saved successfully", Toast.LENGTH_SHORT).show();
```

Use a dialog before destructive or important actions:

```java
new AlertDialog.Builder(this)
        .setTitle("Delete transaction")
        .setMessage("Are you sure?")
        .setNegativeButton("Cancel", null)
        .setPositiveButton("Delete", (dialog, which) -> delete())
        .show();
```

---

# Part III: Build the App From an Empty Project

## 26. Milestone 0 — Prepare your environment

Install:

- Android Studio;
- an Android SDK;
- an emulator, or enable USB debugging on a real Android phone; and
- Git, so you can save working milestones.

Create a project:

1. Open Android Studio.
2. Select **New Project**.
3. Choose an empty Views-based Activity.
4. Set the name to `ExpenseApp`.
5. Set the package to `com.example.expenseapp`.
6. Choose **Java**.
7. Use minimum SDK 24 to match this project.
8. Wait for Gradle sync to complete.
9. Run the untouched app before changing anything.

Why run immediately? It proves that the SDK, emulator, and Gradle are working before your code adds new possible errors.

---

## 27. Milestone 1 — Configure the build

The app module controls Android-specific build settings:

```kotlin
android {
    namespace = "com.example.expenseapp"

    defaultConfig {
        applicationId = "com.example.expenseapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
```

Dependencies give the app code written by libraries:

```kotlin
dependencies {
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(platform("com.google.firebase:firebase-bom:34.16.0"))
    implementation("com.google.firebase:firebase-auth")
}
```

Understand the three SDK values:

- `minSdk`: oldest Android version allowed to install the app;
- `targetSdk`: Android behavior level the app is designed for;
- `compileSdk`: Android API used while compiling.

After changing Gradle, click **Sync Project with Gradle Files**.

### Your checkpoint

The empty project still builds and launches.

---

## 28. Milestone 2 — Create colors, strings, and themes

Start with reusable values:

```xml
<resources>
    <color name="primary_green">#2E7D32</color>
    <color name="income_green">#168A42</color>
    <color name="expense_red">#D32F2F</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
</resources>
```

Then define strings:

```xml
<resources>
    <string name="app_name">ExpenseApp</string>
    <string name="total_income">Total Income</string>
    <string name="total_expenses">Total Expenses</string>
    <string name="save_expense">SAVE EXPENSE</string>
</resources>
```

Refer to them from XML:

```xml
android:text="@string/total_income"
android:textColor="@color/income_green"
```

Do this early so your layouts do not become full of repeated hard-coded values.

---

## 29. Milestone 3 — Build the splash screen

Create `activity_splash.xml` with a root layout and two `TextView`s.

Create `SplashActivity`:

```java
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 3000);
    }
}
```

Register it as the launcher Activity in the manifest.

At first, always open `LoginActivity`. Add the session decision after `SessionManager` exists.

### What this teaches

- Activity creation;
- XML-to-Java connection;
- delayed callbacks;
- navigation with an Intent; and
- closing an Activity.

### Your checkpoint

The app shows the splash for three seconds, opens login, and Back does not return to the splash.

---

## 30. Milestone 4 — Create model classes

Write `User.java` first:

```java
public class User {
    private long id;
    private final String name;
    private final String email;
    private final String password;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    // Add the remaining getters yourself.
}
```

Then write `Transaction.java` yourself using the fields listed earlier.

### Why models exist

Without models, methods would need many unrelated parameters:

```java
insertTransaction(userId, type, title, amount, date, location, notes);
```

With a model:

```java
insertTransaction(transaction);
```

The related data travels as one meaningful object.

### Your checkpoint

You can explain the difference between:

- the `Transaction` class;
- a `Transaction` object;
- a constructor;
- a field;
- a parameter; and
- a getter.

---

## 31. Milestone 5 — Design the database before coding it

Draw the tables first.

### Users table

| Column | Type | Rules |
|---|---|---|
| `_id` | INTEGER | Primary key, automatically increases |
| `name` | TEXT | Required |
| `email` | TEXT | Required and unique |
| `password` | TEXT | Required in the current learning implementation |

### Transactions table

| Column | Type | Rules |
|---|---|---|
| `_id` | INTEGER | Primary key |
| `user_id` | INTEGER | Required, points to a user |
| `type` | TEXT | `income` or `expense` |
| `title` | TEXT | Required |
| `amount` | REAL | Must be greater than zero |
| `transaction_date` | TEXT | Stored as `yyyy-MM-dd` |
| `location` | TEXT | Optional |
| `notes` | TEXT | Optional |
| `created_at` | INTEGER | Timestamp |

Why store dates as `yyyy-MM-dd`?

Because alphabetical ordering then matches chronological ordering:

```text
2026-07-25
2026-08-01
2027-01-10
```

### Relationship

`transactions.user_id` is a foreign key pointing to `users._id`.

```text
users._id = 7
       |
       +--> transactions.user_id = 7
       +--> transactions.user_id = 7
       +--> transactions.user_id = 7
```

---

## 32. Milestone 6 — Create database contracts

Contracts prevent spelling mistakes in table and column names:

```java
public final class TransactionContract {
    private TransactionContract() {
    }

    public static final class TransactionEntry implements BaseColumns {
        public static final String TABLE_NAME = "transactions";
        public static final String COLUMN_USER_ID = "user_id";
        public static final String COLUMN_TYPE = "type";
        public static final String COLUMN_AMOUNT = "amount";

        public static final String TYPE_INCOME = "income";
        public static final String TYPE_EXPENSE = "expense";

        private TransactionEntry() {
        }
    }
}
```

Instead of repeating:

```java
"transaction_date"
```

everywhere, use:

```java
TransactionEntry.COLUMN_DATE
```

If the name changes, you update one constant.

### What this teaches

- constants;
- `static`;
- nested classes;
- utility-class private constructors; and
- the DRY principle: do not repeat yourself.

---

## 33. Milestone 7 — Create `DatabaseHelper`

Extend Android's SQLite helper:

```java
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "ExpenseApp.db";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
}
```

Implement the lifecycle:

```java
@Override
public void onCreate(SQLiteDatabase db) {
    db.execSQL(SQL_CREATE_USERS);
    db.execSQL(SQL_CREATE_TRANSACTIONS);
}

@Override
public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    // For a learning version, recreate the schema.
    // A production app should migrate existing data safely.
}
```

Enable foreign keys:

```java
@Override
public void onConfigure(SQLiteDatabase db) {
    super.onConfigure(db);
    db.setForeignKeyConstraintsEnabled(true);
}
```

### Database CRUD

CRUD means:

- **Create**: insert a row;
- **Read**: query rows;
- **Update**: change a row; and
- **Delete**: remove a row.

---

## 34. Inserting data

SQLite uses `ContentValues` as a column-to-value map:

```java
public long insertTransaction(Transaction transaction) {
    ContentValues values = new ContentValues();
    values.put(TransactionEntry.COLUMN_USER_ID, transaction.getUserId());
    values.put(TransactionEntry.COLUMN_TYPE, transaction.getType());
    values.put(TransactionEntry.COLUMN_TITLE, transaction.getTitle());
    values.put(TransactionEntry.COLUMN_AMOUNT, transaction.getAmount());
    values.put(TransactionEntry.COLUMN_DATE, transaction.getDate());

    return getWritableDatabase().insert(
            TransactionEntry.TABLE_NAME,
            null,
            values
    );
}
```

The return value is:

- the new row ID when insertion succeeds; or
- `-1` when insertion fails.

Never construct SQL by joining raw user input into a string.

---

## 35. Reading data with a Cursor

A `Cursor` points at the results of a database query.

```java
try (Cursor cursor = getReadableDatabase().query(
        TransactionEntry.TABLE_NAME,
        null,
        TransactionEntry.COLUMN_USER_ID + " = ?",
        new String[]{String.valueOf(userId)},
        null,
        null,
        TransactionEntry.COLUMN_DATE + " DESC")) {

    while (cursor.moveToNext()) {
        String title = cursor.getString(
                cursor.getColumnIndexOrThrow(TransactionEntry.COLUMN_TITLE)
        );
    }
}
```

The `?` is a placeholder. The value is supplied separately in `selectionArgs`. This is safer and handles escaping correctly.

The try-with-resources syntax closes the Cursor automatically.

### Turn a row into an object

Create a dedicated method:

```java
private Transaction readTransaction(Cursor cursor) {
    return new Transaction(
            cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
            cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES))
    );
}
```

This mapping is the bridge between relational database rows and Java objects.

---

## 36. Updating and deleting safely

Update only a transaction belonging to the current user:

```java
int updated = db.update(
        TABLE_NAME,
        values,
        "_id = ? AND user_id = ?",
        new String[]{String.valueOf(transactionId), String.valueOf(userId)}
);
```

Delete with the same ownership check:

```java
int deleted = db.delete(
        TABLE_NAME,
        "_id = ? AND user_id = ?",
        new String[]{String.valueOf(transactionId), String.valueOf(userId)}
);
```

Why check both IDs? Knowing a transaction ID should not be enough to edit or delete another user's transaction.

---

## 37. Calculating the dashboard summary

The database groups rows by type and sums their amounts:

```sql
SELECT type, SUM(amount) AS total
FROM transactions
WHERE user_id = ?
GROUP BY type
```

Java reads the two possible groups:

```java
double income = 0;
double expense = 0;

if (TYPE_INCOME.equals(type)) {
    income = total;
} else if (TYPE_EXPENSE.equals(type)) {
    expense = total;
}

double balance = income - expense;
```

This is better than loading every transaction and summing in Java. Databases are designed to aggregate data efficiently.

### Your checkpoint

Using only `DatabaseHelper` from a temporary test Activity, you can:

1. insert a user;
2. insert two transactions;
3. read them;
4. update one;
5. delete one; and
6. calculate the summary.

Do not build the polished screens until this works.

---

## 38. Milestone 8 — Build local sign-up

Create `activity_sign_up.xml` containing:

- name input;
- email input;
- password input;
- confirm-password input;
- sign-up button; and
- a link back to login.

Connect the inputs in `onCreate`:

```java
nameEditText = findViewById(R.id.nameEditText);
emailEditText = findViewById(R.id.emailEditText);
passwordEditText = findViewById(R.id.passwordEditText);
confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
```

Validate from simplest to most specific:

```java
String name = nameEditText.getText().toString().trim();
String email = emailEditText.getText().toString().trim();
String password = passwordEditText.getText().toString();

if (name.isEmpty()) {
    nameEditText.setError("Enter your full name");
    return;
}

if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
    emailEditText.setError("Enter a valid email address");
    return;
}

if (password.length() < 6) {
    passwordEditText.setError("Use at least 6 characters");
    return;
}
```

Then:

1. check `dbHelper.emailExists(email)`;
2. create a `User` object;
3. insert it;
4. check whether the returned ID is `-1`; and
5. return to login with the email in an Intent extra.

### Data flow

```text
EditTexts
   |
   v
validate strings
   |
   v
new User(...)
   |
   v
DatabaseHelper.insertUser(...)
   |
   v
SQLite users table
```

---

## 39. Milestone 9 — Build local login and the session

Login validates email/password and asks the database for a matching user:

```java
User user = dbHelper.authenticateUser(email, password);
if (user == null) {
    // incorrect details
} else {
    // login succeeded
}
```

### Create `SessionManager`

`SharedPreferences` stores small key/value data:

```java
public class SessionManager {
    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                "expense_app_session",
                Context.MODE_PRIVATE
        );
    }

    public void saveUser(User user) {
        preferences.edit()
                .putLong("user_id", user.getId())
                .putString("user_name", user.getName())
                .apply();
    }

    public boolean isLoggedIn() {
        return preferences.getLong("user_id", -1) != -1;
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
```

SQLite stores structured app records. `SharedPreferences` stores a few small preferences or state values. Do not use `SharedPreferences` as a replacement for a transaction database.

### Complete login

```java
new SessionManager(this).saveUser(user);

Intent intent = new Intent(this, MainActivity.class);
intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);
startActivity(intent);
```

Now update the splash screen:

```java
Class<?> destination = new SessionManager(this).isLoggedIn()
        ? MainActivity.class
        : LoginActivity.class;
```

This use of `Class<?>` means the variable can hold a Java class object without knowing its exact generic type.

### Protect private screens

At the start of each signed-in-only Activity:

```java
sessionManager = new SessionManager(this);
if (!sessionManager.isLoggedIn()) {
    startActivity(new Intent(this, LoginActivity.class));
    finish();
    return;
}
```

Do not rely only on hiding navigation buttons. Every protected screen should check the session itself.

---

## 40. Milestone 10 — Build the dashboard

Create `activity_main.xml` with:

- greeting;
- total balance;
- total income;
- total expenses;
- menu button; and
- bottom navigation.

In `MainActivity.onCreate`:

1. verify the session;
2. create `DatabaseHelper`;
3. bind TextViews;
4. show the saved user's name;
5. attach menu navigation; and
6. attach bottom navigation.

Load data in `onResume`:

```java
@Override
protected void onResume() {
    super.onResume();
    if (dbHelper != null && sessionManager.isLoggedIn()) {
        loadSummary();
    }
}
```

Format money for display:

```java
private String formatMoney(double amount) {
    NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
    format.setMaximumFractionDigits(2);
    return "TZS " + format.format(amount);
}
```

Keep the stored value numeric. Only add `"TZS "` while displaying it.

---

## 41. Milestone 11 — Add bottom navigation

Define menu items in `res/menu/bottom_nav_menu.xml`:

```xml
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/nav_home"
        android:icon="@drawable/ic_home"
        android:title="@string/nav_home" />

    <item
        android:id="@+id/nav_history"
        android:icon="@drawable/ic_history"
        android:title="@string/nav_history" />
</menu>
```

Use it in a layout:

```xml
<com.google.android.material.bottomnavigation.BottomNavigationView
    android:id="@+id/bottomNav"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:menu="@menu/bottom_nav_menu" />
```

Handle selection:

```java
bottomNav.setOnItemSelectedListener(item -> {
    int itemId = item.getItemId();

    if (itemId == R.id.nav_history) {
        startActivity(new Intent(this, HistoryActivity.class));
        return true;
    }

    return itemId == R.id.nav_home;
});
```

Returning `true` means the event was handled.

---

## 42. Milestone 12 — Build “Add Expense”

Create inputs for:

- category;
- amount;
- date;
- location;
- notes; and
- save.

### Validate input

```java
String category = categoryEditText.getText().toString().trim();
String amountText = amountEditText.getText().toString().trim();

if (category.isEmpty()) {
    categoryEditText.setError("Enter an expense category");
    return;
}

double amount;
try {
    amount = Double.parseDouble(amountText);
} catch (NumberFormatException exception) {
    amountEditText.setError("Enter a valid amount");
    return;
}

if (amount <= 0) {
    amountEditText.setError("Amount must be greater than zero");
    return;
}
```

### Create and save the model

```java
Transaction transaction = new Transaction(
        sessionManager.getUserId(),
        TransactionEntry.TYPE_EXPENSE,
        category,
        amount,
        databaseDate,
        location,
        notes
);

long rowId = dbHelper.insertTransaction(transaction);
if (rowId == -1) {
    // show failure
} else {
    // show success and finish
}
```

Notice the chain:

```text
View text -> Java values -> Transaction object -> DatabaseHelper -> SQLite
```

---

## 43. Milestone 13 — Add a date picker

Hold the selected date:

```java
private final Calendar selectedDate = Calendar.getInstance();
```

Open a picker:

```java
private void showDatePicker() {
    new DatePickerDialog(
            this,
            (view, year, month, day) -> {
                selectedDate.set(year, month, day);
                updateDateText();
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
    ).show();
}
```

Use two formats:

- display: `dd MMM yyyy`, such as `25 Jul 2026`;
- database: `yyyy-MM-dd`, such as `2026-07-25`.

The display format is for humans. The database format is for consistent storage and sorting.

---

## 44. Milestone 14 — Reuse the pattern for “Add Income”

Build `AddIncomeActivity` with the same structure, changing:

- category to income source;
- type from `TYPE_EXPENSE` to `TYPE_INCOME`;
- labels and success messages.

Do this manually once to understand the pattern.

Then notice the duplication between `AddExpenseActivity` and `AddIncomeActivity`. A future refactor could use:

- one `AddTransactionActivity` with a type Intent extra;
- a shared base Activity; or
- reusable helper methods.

For a beginner, two explicit screens are easier to follow. Refactor only after both work and you can explain their differences.

---

## 45. Milestone 15 — Build history

The current project inflates one `item_history.xml` per transaction and places each row in a `LinearLayout`.

Basic algorithm:

```java
List<Transaction> transactions = dbHelper.getTransactions(userId, search, type);
historyContainer.removeAllViews();

for (Transaction transaction : transactions) {
    View item = inflater.inflate(
            R.layout.item_history,
            historyContainer,
            false
    );

    bindTransaction(item, transaction);
    historyContainer.addView(item);
}
```

### Binding

Binding means putting one object's values into one row's Views:

```java
private void bindTransaction(View item, Transaction transaction) {
    TextView name = item.findViewById(R.id.itemName);
    TextView amount = item.findViewById(R.id.itemAmount);

    name.setText(transaction.getTitle());
    amount.setText(formatNumber(transaction.getAmount()));
}
```

### Empty state

If the list is empty, show “No transactions found.” A blank screen does not explain whether the app is loading, broken, or has no data.

### Production improvement

For a small class project, a `LinearLayout` is understandable. For many rows, use `RecyclerView` with an Adapter and ViewHolder because it reuses row Views efficiently.

---

## 46. Milestone 16 — Add search and filtering

Listen while text changes:

```java
searchBar.addTextChangedListener(new TextWatcher() {
    @Override
    public void onTextChanged(
            CharSequence text,
            int start,
            int before,
            int count
    ) {
        loadTransactions();
    }

    @Override
    public void beforeTextChanged(
            CharSequence s, int start, int count, int after
    ) {
    }

    @Override
    public void afterTextChanged(Editable s) {
    }
});
```

Build the query conditions only when needed:

```text
user_id = ?
AND type = ?                         if a filter is selected
AND (title LIKE ?
     OR location LIKE ?
     OR notes LIKE ?)                if search is not empty
```

For a search term `food`, pass `%food%`. `%` means any characters may appear before or after the term.

### Optional improvement

For a large database, wait briefly after typing stops before querying. This technique is called debouncing.

---

## 47. Milestone 17 — Add editing

Use one Activity for both create and edit.

From history:

```java
Intent intent = new Intent(this, AddExpenseActivity.class);
intent.putExtra(EXTRA_TRANSACTION_ID, transaction.getId());
startActivity(intent);
```

In the form:

```java
transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);

if (transactionId != -1) {
    loadTransaction();
}
```

When editing:

1. read the existing transaction;
2. verify it belongs to the current user;
3. verify it has the expected type;
4. fill the form;
5. change the screen title and button label; and
6. call update instead of insert when saving.

This is a useful state decision:

```text
transactionId == -1  -> create mode
transactionId != -1  -> edit mode
```

---

## 48. Milestone 18 — Add deletion

The current interaction is:

- tap a row to edit;
- press and hold a row to delete.

Attach a long-click listener:

```java
item.setOnLongClickListener(v -> {
    confirmDelete(transaction);
    return true;
});
```

Always ask for confirmation before permanent deletion. After successful deletion, reload the list.

---

## 49. Milestone 19 — Add logout

Logout has two separate responsibilities:

```java
FirebaseAuthGateway.signOut(this);
sessionManager.clear();
```

Then open login with the task-clearing flags. Confirm with a dialog first so an accidental touch does not end the session.

---

# Part IV: Device and Internet Features

## 50. Milestone 20 — Runtime location permission

Declaring location permissions in the manifest is not enough. Modern Android also asks the user at runtime.

Check permission:

```java
if (ContextCompat.checkSelfPermission(
        activity,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) != PackageManager.PERMISSION_GRANTED) {

    ActivityCompat.requestPermissions(
            activity,
            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
            PERMISSION_REQUEST
    );
    return;
}
```

Receive the result in the Activity:

```java
@Override
public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
) {
    super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
    );

    if (requestCode == PERMISSION_REQUEST
            && grantResults.length > 0
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        // try location again
    }
}
```

### The location helper's algorithm

```text
Does the app have permission?
    no  -> request it and stop
    yes
     |
Is a recent last-known location available?
    yes -> use it
    no
     |
Choose the best enabled provider
     |
Request one location update
     |
If it takes longer than 12 seconds:
    use an older location or show an error
```

Permissions are asynchronous. The request method returns immediately. The result arrives later in a callback.

### Privacy principle

Request a sensitive permission only when the user performs the related action and explain why it is needed. The location field also remains manually editable, which gives the user a fallback.

---

## 51. Milestone 21 — Create the financial tips screen

Keep simple financial tips in `strings.xml`:

```xml
<string-array name="financial_tips">
    <item>Record every expense, even the small ones.</item>
    <item>Save first, then spend what is left.</item>
</string-array>
```

Choose a stable tip for the day:

```java
String[] tips = getResources().getStringArray(R.array.financial_tips);
int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
todayTipContent.setText(tips[day % tips.length]);
```

The remainder operator `%` keeps the index inside the array.

---

## 52. Milestone 22 — Call a web API in the background

Android must not perform networking on the main UI thread. If it did, the screen would freeze.

The repository owns a background executor:

```java
private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

private final Handler mainHandler =
        new Handler(Looper.getMainLooper());
```

The flow is:

```text
Activity calls repository
        |
        v
Executor performs HTTP on background thread
        |
        v
Parse JSON
        |
        v
Handler posts result to main thread
        |
        v
Activity updates TextView
```

Important rule:

```text
Network and slow work -> background thread
View updates           -> main thread
```

### HTTP steps

1. Create a URL.
2. Open `HttpURLConnection`.
3. use method `GET`;
4. set connect/read timeouts;
5. check for HTTP 200;
6. read the response;
7. parse JSON;
8. disconnect in `finally`; and
9. report success or error through a callback.

Simplified JSON:

```json
{
  "quote": "A useful sentence",
  "author": "Someone"
}
```

Parsing:

```java
JSONObject json = new JSONObject(body);
String quote = json.getString("quote");
String author = json.optString("author", "");
```

`getString` requires the field. `optString` safely gives a default when the field is missing.

---

## 53. Cache data for offline use

The repository saves:

- date;
- quote; and
- author.

If today's cached quote exists, return it without making another request. If the network fails, return the older cached quote. Only show an error/fallback message when neither network nor cache can provide data.

This pattern is:

```text
fresh cache -> network -> stale cache -> built-in fallback
```

It produces a much better user experience than assuming the internet always works.

---

## 54. Milestone 23 — Add Firebase Authentication

Firebase handles the actual email/password identity when configured. The local SQLite user row still supplies the local numeric `userId` used by transactions.

Setup:

1. Create a Firebase project.
2. Register Android package `com.example.expenseapp`.
3. Download `google-services.json`.
4. place it inside `app/`;
5. enable Email/Password in Firebase Authentication;
6. add the Google Services plugin and Firebase Auth dependency; and
7. sync Gradle.

The gateway is an abstraction around Firebase:

```java
FirebaseAuthGateway.signIn(
        this,
        email,
        password,
        new FirebaseAuthGateway.Callback() {
            @Override
            public void onSuccess() {
                // save session and open home
            }

            @Override
            public void onFailure(String message) {
                // show error
            }
        }
);
```

### Why a gateway class is helpful

Activities do not need to know all Firebase API details. If authentication changes later, most changes remain inside one class.

### Local and Firebase modes

The current project deliberately checks whether Firebase is configured:

```text
Firebase configured -> authenticate with Firebase
Firebase absent     -> authenticate against local SQLite
```

This keeps the class project runnable offline.

---

# Part V: Trace the Complete App

## 55. Sign-up flow

```text
User enters name/email/password
        |
        v
SignUpActivity validates input
        |
        +-- Firebase configured? -- yes --> Firebase creates identity
        |                                  |
        +-------------- no ----------------+
                                           v
                               DatabaseHelper inserts local User
                                           |
                                           v
                           LoginActivity opens with email filled in
```

Questions you should be able to answer:

- Why validate before calling Firebase?
- Why check for a duplicate local email?
- Why does SQLite return a row ID?
- Why does the Activity pass the email back through an Intent?

---

## 56. Login flow

```text
User enters email/password
        |
        v
LoginActivity validates non-empty input
        |
        +-- Firebase mode --> Firebase sign-in
        |                        |
        |                        v
        |                 find/create local User
        |
        +-- Local mode ----> query local User
                                 |
                                 v
                       SessionManager saves id/name
                                 |
                                 v
                MainActivity opens and login leaves back stack
```

---

## 57. Add-transaction flow

```text
User fills form
      |
      v
Activity validates
      |
      v
Activity converts displayed date to database date
      |
      v
Activity creates Transaction object
      |
      +-- new ID? --> insertTransaction
      |
      +-- existing ID? --> updateTransaction
      |
      v
Activity closes
      |
      v
Previous Activity.onResume reloads its data
```

---

## 58. History flow

```text
HistoryActivity.onResume
        |
        v
Read search text + selected type
        |
        v
DatabaseHelper builds parameterized query
        |
        v
Cursor rows become Transaction objects
        |
        v
One item_history.xml is inflated per object
        |
        v
bindTransaction fills each row
```

---

## 59. Dashboard flow

```text
MainActivity.onResume
        |
        v
getSummary(currentUserId)
        |
        v
SQLite groups and sums by transaction type
        |
        v
[income, expense, income - expense]
        |
        v
Format as TZS and update TextViews
```

---

# Part VI: How the Current Files Fit Together

## 60. Suggested reading order

Do not read the project alphabetically. Read it in this order:

1. `User.java`
2. `Transaction.java`
3. `UserContract.java`
4. `TransactionContract.java`
5. `DatabaseHelper.java`
6. `SessionManager.java`
7. `activity_sign_up.xml` and `SignUpActivity.java`
8. `activity_login.xml` and `LoginActivity.java`
9. `activity_splash.xml` and `SplashActivity.java`
10. `activity_main.xml` and `MainActivity.java`
11. `activity_add_expense.xml` and `AddExpenseActivity.java`
12. `activity_add_income.xml` and `AddIncomeActivity.java`
13. `item_history.xml`, `activity_history.xml`, and `HistoryActivity.java`
14. `LocationCaptureHelper.java`
15. `TipsRepository.java`
16. `activity_tips.xml` and `TipsActivity.java`
17. `FirebaseAuthGateway.java`
18. `AndroidManifest.xml`
19. `app/build.gradle.kts`

This order moves from plain Java to Android-specific code, then to databases, screens, device APIs, networking, and external services.

---

## 61. Class dependency map

| Class | Depends on | Used by |
|---|---|---|
| `User` | Plain Java only | Auth Activities, database, session |
| `Transaction` | Plain Java only | Forms, history, database |
| `UserContract` | Android `BaseColumns` | `DatabaseHelper` |
| `TransactionContract` | Android `BaseColumns` | Database and Activities |
| `DatabaseHelper` | Models and contracts | Auth, dashboard, forms, history |
| `SessionManager` | `SharedPreferences`, `User` | All protected screens |
| `FirebaseAuthGateway` | Firebase Auth | Login, sign-up, logout |
| `LocationCaptureHelper` | Android location APIs | Income/expense forms |
| `TipsRepository` | HTTP, JSON, cache, threads | `TipsActivity` |

An Activity is where these parts are composed:

```java
sessionManager = new SessionManager(this);
dbHelper = new DatabaseHelper(this);
```

Composition means an object is built using other objects. In this app, composition is usually more important than creating deep inheritance trees.

---

# Part VII: Testing and Debugging

## 62. Build from the terminal

From the project root in PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

If Gradle fails, read the first meaningful error, not only the final “BUILD FAILED” line.

---

## 63. Use Logcat

Write temporary diagnostic logs:

```java
Log.d("ExpenseApp", "Saving transaction: " + transaction.getTitle());
Log.e("ExpenseApp", "Could not load quote", exception);
```

Useful levels:

- `Log.d`: debugging information;
- `Log.i`: important normal events;
- `Log.w`: suspicious but recoverable events;
- `Log.e`: failures.

Never log passwords, authentication tokens, or other secrets.

---

## 64. Test one feature at a time

### Account tests

- Empty name is rejected.
- Invalid email is rejected.
- Short password is rejected.
- Mismatched passwords are rejected.
- Duplicate email is rejected.
- Correct login succeeds.
- Wrong password fails.
- Logout returns to login.
- Back cannot reopen the dashboard after logout.

### Transaction tests

- Empty category/source is rejected.
- Non-numeric amount is rejected.
- Zero and negative amounts are rejected.
- Valid expense saves.
- Valid income saves.
- Totals refresh on return.
- Edit keeps the same transaction ID.
- Delete removes only the selected transaction.

### History tests

- All transactions appear.
- Newest date appears first.
- Search matches title.
- Search matches notes or location.
- Filter cycles through expense, income, and all.
- Empty results show a message.

### Device/network tests

- Denying location permission does not crash the app.
- Disabled location produces useful feedback.
- Location success writes coordinates.
- No internet does not freeze or crash the tips screen.
- A cached quote appears offline.
- Repeated rotation/navigation does not update a destroyed Activity.

---

## 65. Unit tests worth writing

UI-heavy Activity code is harder to unit test. Start with plain logic:

```java
@Test
public void balance_isIncomeMinusExpense() {
    double income = 10000;
    double expense = 3500;

    double balance = income - expense;

    assertEquals(6500, balance, 0.001);
}
```

Then extract testable methods such as:

- amount validation;
- date conversion;
- money formatting;
- filter-state transitions; and
- transaction summary calculation.

Instrumented tests can verify:

- clicking a button opens another Activity;
- invalid input shows an error;
- a saved transaction appears in history; and
- logout protects private screens.

---

## 66. Common errors and how to reason about them

### “Cannot resolve symbol R”

Likely an XML error. Inspect resource files for:

- a missing closing tag;
- a misspelled resource;
- invalid characters; or
- duplicate IDs.

Then rebuild the project.

### `NullPointerException`

Ask:

1. Which variable is null?
2. Where should it have been initialized?
3. Did `findViewById` use an ID present in the selected layout?
4. Did a database query return `null`?

### App opens the wrong Activity

Check:

- manifest launcher entry;
- the Intent destination;
- session state; and
- Intent flags.

### Data saves but does not display

Check:

- current `userId`;
- query filters;
- `onResume` refresh;
- date format;
- whether the insert returned `-1`; and
- whether you bound the correct TextViews.

### “Database column does not exist”

Changing a contract constant does not update an already-created database. Increase `DATABASE_VERSION` and write a migration, or uninstall the development app to recreate the database when losing test data is acceptable.

### Network works on a browser but not the app

Check:

- `INTERNET` permission;
- HTTPS URL;
- emulator/device connection;
- response code;
- timeout handling; and
- whether the request runs off the main thread.

### Firebase login fails

Check:

- package name matches Firebase;
- `google-services.json` is in `app/`;
- Email/Password is enabled;
- the Google Services plugin is applied;
- the dependency is present; and
- Gradle was synced.

---

# Part VIII: Important Improvements Before Production

## 67. Password security

The current local learning mode stores passwords as plain text in SQLite. This is easy to understand but must not be used in a real production app.

For a real app:

- prefer a trusted authentication system such as Firebase Auth;
- never store the user's raw password locally;
- never log passwords;
- do not put passwords in Intent extras;
- store only the minimum session information needed; and
- protect sensitive local data with appropriate Android security APIs.

The current Firebase flow also creates a local `User` using the supplied password. A production refactor should remove the password column entirely when Firebase is the source of identity.

---

## 68. Database migration

The current `onUpgrade` drops tables. That deletes all user data.

A production migration should preserve data:

```java
if (oldVersion < 2) {
    db.execSQL("ALTER TABLE transactions ADD COLUMN category_id INTEGER");
}
```

Increase the database version whenever the schema changes.

---

## 69. Better money storage

`double` can produce floating-point rounding errors. For money, a stronger design stores the smallest unit as a whole number:

```text
TZS 12,500 -> store 12500 as long
```

For currencies with fractional units:

```text
USD 12.34 -> store 1234 cents as long
```

Or use `BigDecimal` carefully.

---

## 70. Better architecture for a larger app

The current Activities contain both UI logic and coordination logic. As the app grows, consider:

- Repository interfaces for data;
- ViewModel for screen state;
- Room instead of direct SQLite;
- LiveData or StateFlow for reactive updates;
- RecyclerView for transaction lists;
- WorkManager for reliable background work;
- dependency injection; and
- one source of truth for navigation.

Learn the present version first. Architecture tools make more sense after you personally experience the problems they solve.

---

## 71. Avoid duplicated navigation and form code

Bottom navigation is repeated in several Activities. Income and expense forms are also very similar.

Possible later refactors:

- shared navigation helper;
- a single-Activity app with Fragments;
- Navigation Component;
- shared form controller; or
- one transaction form configured by type.

Refactoring means improving internal structure without changing user-visible behavior. Always test before and after.

---

## 72. Accessibility and user experience

Before release:

- add content descriptions to meaningful images;
- ensure text contrast is sufficient;
- allow font scaling;
- use touch targets of at least about 48dp;
- do not communicate income/expense using color alone;
- preserve form data during rotation;
- show progress during long operations;
- explain permission needs; and
- ensure every action works with screen readers.

---

# Part IX: Your Learning Method

## 73. The no-copy-paste rule

For each milestone:

1. Read the explanation.
2. Close this guide.
3. Write the class or method from memory.
4. Run the app.
5. Read the error carefully.
6. Fix it yourself.
7. Compare with the current project only after trying.
8. Delete and rewrite the method once more.
9. Explain every line aloud.

If you cannot explain a line, temporarily remove it and observe what changes. That turns mysterious code into cause and effect.

---

## 74. Use the “input, process, output” method

For every method, write:

```text
Input:
Process:
Output:
Possible failure:
```

Example for `saveExpense()`:

```text
Input: text from category, amount, date, location, and notes Views
Process: validate, parse amount, format date, create Transaction, insert/update
Output: database row and success feedback
Possible failure: empty category, invalid amount, failed database write
```

This makes a long method understandable before you read individual syntax.

---

## 75. Questions to ask while reading any class

1. What is this class's one main job?
2. What objects does it depend on?
3. What creates this class?
4. What fields store its state?
5. Which methods are public, and why?
6. What data enters it?
7. What data or side effects leave it?
8. Which operations may fail?
9. Which operations finish asynchronously?
10. Which Android lifecycle method controls it?
11. Could this class be tested without a screen?
12. Does it contain a security or privacy concern?

---

## 76. Suggested four-week study plan

### Week 1 — Java and simple Android screens

Day 1:

- variables, types, operators, conditions;
- write five small console exercises.

Day 2:

- loops, arrays, `List`, methods;
- calculate income and expenses from a list.

Day 3:

- classes, objects, constructors, fields;
- write `User` and `Transaction`.

Day 4:

- encapsulation, inheritance, interfaces, callbacks;
- identify each in the real app.

Day 5:

- Activity, XML, resources, `findViewById`;
- build splash and login layouts.

Day 6:

- listeners, validation, Toasts, Intents;
- navigate between login and sign-up.

Day 7:

- rebuild the week without looking at your first attempt.

### Week 2 — Data

Day 8:

- relational tables, primary keys, foreign keys.

Day 9:

- contracts and SQL create-table statements.

Day 10:

- insert and query users.

Day 11:

- insert and query transactions.

Day 12:

- update and delete transactions.

Day 13:

- aggregate totals with SQL.

Day 14:

- build local sign-up/login end to end.

### Week 3 — Complete core app

Day 15:

- `SessionManager` and splash decision.

Day 16:

- dashboard and `onResume`.

Day 17:

- add-expense form.

Day 18:

- add-income form.

Day 19:

- date picker and money formatting.

Day 20:

- history list and binding.

Day 21:

- search, filtering, editing, deletion.

### Week 4 — Android services and quality

Day 22:

- manifest and runtime permissions.

Day 23:

- location capture.

Day 24:

- threads, handlers, and callbacks.

Day 25:

- HTTP, JSON, and caching.

Day 26:

- Firebase Authentication.

Day 27:

- unit tests, UI tests, Logcat.

Day 28:

- start a completely empty project and rebuild the app without copying.

---

## 77. Exercises that prove you understand

Complete these without changing the original project first. Use a separate branch or copy.

### Beginner

1. Add a “payment method” field to `Transaction`.
2. Display it in history.
3. Change the currency label through one string resource.
4. Add another financial tip.
5. Add an “Other” expense icon.

### Intermediate

1. Add a date-range filter.
2. Add totals to the history screen.
3. Add a monthly budget.
4. Warn when expenses exceed the budget.
5. Add sorting by amount.
6. Replace the history `LinearLayout` with `RecyclerView`.

### Advanced

1. Replace raw SQLite with Room.
2. Remove all local password storage.
3. Add Firebase/remote transaction synchronization.
4. Support offline-first sync.
5. Add charts by category and month.
6. Introduce ViewModel and repository interfaces.
7. Write migrations that preserve all data.

For each exercise, first write:

```text
Data changes:
Database changes:
Model changes:
Screen changes:
Activity changes:
Tests:
```

That is how developers turn a feature idea into an implementation plan.

---

# Part X: Final Rebuild Checklist

## 78. Can you write the full app yourself?

Do not look at the existing implementation. Start an empty project and confirm each item:

### Foundation

- [ ] Project builds on an emulator or device.
- [ ] Package and SDK versions are correct.
- [ ] Colors, strings, themes, icons, and menus are resources.
- [ ] All Activities are declared in the manifest.

### Java/OOP

- [ ] `User` model has private fields, constructor, and accessors.
- [ ] `Transaction` model represents one complete transaction.
- [ ] Contract classes contain database constants.
- [ ] Responsibilities are separated into focused classes.
- [ ] You can identify encapsulation, abstraction, inheritance, and polymorphism.

### Accounts and session

- [ ] Sign-up validates all fields.
- [ ] Duplicate email is rejected.
- [ ] Login handles correct and incorrect details.
- [ ] Session stores only the current user's needed identity.
- [ ] Splash chooses login or home.
- [ ] Protected screens reject missing sessions.
- [ ] Logout clears both local and Firebase sessions.

### Database

- [ ] User and transaction tables are created.
- [ ] Foreign keys are enabled.
- [ ] Insert, read, update, and delete work.
- [ ] Every transaction query filters by `userId`.
- [ ] Search uses placeholders, not joined raw input.
- [ ] Summary uses database aggregation.

### Screens

- [ ] Dashboard displays correct totals.
- [ ] Income and expense forms validate input.
- [ ] Date picker stores a sortable date.
- [ ] History displays an empty state and data rows.
- [ ] Search and filter work.
- [ ] Tap edits and long-press deletes.
- [ ] Bottom navigation opens every screen.

### Device and online features

- [ ] Location permissions are declared and requested at runtime.
- [ ] Permission denial does not crash the app.
- [ ] Networking runs on a background thread.
- [ ] UI updates run on the main thread.
- [ ] Quote data is cached.
- [ ] Offline fallback works.
- [ ] Firebase configuration is understood.

### Quality

- [ ] Database and executor resources are closed.
- [ ] Important errors give useful feedback.
- [ ] No raw passwords or secrets are logged.
- [ ] Core calculations have tests.
- [ ] Main user journeys have been manually tested.
- [ ] You can explain every class without reading it.

---

## 79. Final mental model

When the user taps **Save Expense**, do not see it as magic. See the complete chain:

```text
Android dispatches a click
        |
        v
OnClickListener calls saveExpense()
        |
        v
EditText values become Java Strings
        |
        v
validation protects the program
        |
        v
String amount becomes double
        |
        v
constructor creates a Transaction object
        |
        v
DatabaseHelper converts the object to ContentValues
        |
        v
SQLite inserts a row
        |
        v
Activity closes
        |
        v
MainActivity.onResume runs
        |
        v
SQLite sums income and expenses
        |
        v
TextViews display the new totals
```

That chain contains most of app development:

- a user interface event;
- Java control flow;
- object-oriented modeling;
- validation;
- data conversion;
- persistence;
- lifecycle;
- query logic; and
- UI rendering.

Once you understand that chain, you are no longer only copying an Expense Tracker. You understand a reusable pattern for building many data-entry applications: inventory apps, habit trackers, school-record systems, booking apps, note apps, and small business tools.

Build slowly, test constantly, and make yourself explain why each line exists. That is how you reach the point where you can write the whole program yourself.
