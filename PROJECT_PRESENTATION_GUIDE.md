# ExpenseApp Presentation Guide

This document explains the project in a simple way so you can present it and also understand how to write a similar Android app from layout creation, styling, navigation with intents, and logical flow.

## 1. What This Project Is

ExpenseApp is a simple Android expense tracker app written in Java.

The app has these screens:

- Splash screen
- Login screen
- Sign up screen
- Home/dashboard screen
- Add expense screen
- Add income screen
- History screen
- Financial tips screen

Important note: this project is currently a UI/demo app. It does not save data into a database yet. The history records and balance values are written directly in the XML or Java code. The save buttons only show a Toast message and return to the previous screen.

## 2. Main Project Structure

The important folders are:

```text
app/src/main/java/com/example/expenseapp
```

This folder contains the Java activity files. Java files control screen behavior, button clicks, and navigation.

```text
app/src/main/res/layout
```

This folder contains the XML layout files. XML files design how each screen looks.

```text
app/src/main/res/values
```

This folder contains shared values like app colors, text strings, and themes.

```text
app/src/main/res/drawable
```

This folder contains icons and background shapes used by the layouts.

```text
app/src/main/res/menu
```

This folder contains menu XML files, especially the bottom navigation menu.

```text
app/src/main/AndroidManifest.xml
```

This file registers all app screens and tells Android which screen starts first.

## 3. Basic Android Logic Used In This App

Every screen has two main parts:

1. An XML layout file
2. A Java activity file

Example:

```text
activity_login.xml       -> designs the login screen
LoginActivity.java       -> controls the login screen behavior
```

The connection happens inside `onCreate()`:

```java
setContentView(R.layout.activity_login);
```

This line means: "Use `activity_login.xml` as the design for this Java activity."

After that, Java can access XML views using IDs:

```java
Button loginButton = findViewById(R.id.loginButton);
```

This means: "Find the Button in XML whose ID is `loginButton`, then control it in Java."

## 4. App Starting Point

The app starts from `SplashActivity`.

This is controlled in `AndroidManifest.xml`:

```xml
<activity
    android:name=".SplashActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

Meaning:

- `MAIN` means this is the main entry point.
- `LAUNCHER` means this screen opens when the user taps the app icon.

All other activities are also registered in the manifest:

```xml
<activity android:name=".LoginActivity" />
<activity android:name=".SignUpActivity" />
<activity android:name=".MainActivity" />
<activity android:name=".HistoryActivity" />
<activity android:name=".TipsActivity" />
<activity android:name=".AddExpenseActivity" />
<activity android:name=".AddIncomeActivity" />
```

If an activity is not registered here, Android cannot open it using an Intent.

## 5. Full App Flow

The app flow is:

```text
SplashActivity
    -> waits 3 seconds
    -> opens LoginActivity

LoginActivity
    -> LOGIN button opens MainActivity
    -> Sign up text opens SignUpActivity

SignUpActivity
    -> SIGN UP button returns to LoginActivity
    -> Login text goes back to LoginActivity

MainActivity
    -> bottom navigation opens HistoryActivity
    -> bottom navigation opens TipsActivity
    -> bottom navigation opens AddExpenseActivity
    -> bottom navigation opens AddIncomeActivity

AddExpenseActivity
    -> back button closes screen
    -> save button shows Toast and closes screen
    -> bottom navigation opens other screens

AddIncomeActivity
    -> back button closes screen
    -> save button shows Toast and closes screen
    -> bottom navigation opens other screens

HistoryActivity
    -> shows two hard-coded transaction items
    -> bottom navigation opens other screens

TipsActivity
    -> shows financial tips
    -> bottom navigation opens other screens
```

## 6. Splash Screen Implementation

Files:

```text
activity_splash.xml
SplashActivity.java
```

The XML creates a green screen with the app title and subtitle.

Important XML ideas:

- `ConstraintLayout` is the root layout.
- Background color is set with `android:background="@color/primary_green"`.
- Text is displayed using `TextView`.
- Text values come from `strings.xml`.

The Java file waits for 3 seconds, then opens the login screen:

```java
new Handler().postDelayed(() -> {
    Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
    startActivity(intent);
    finish();
}, 3000);
```

Simple explanation:

- `Handler().postDelayed()` runs code after a delay.
- `3000` means 3000 milliseconds, which is 3 seconds.
- `Intent` is used to move from one activity to another.
- `startActivity(intent)` opens the next screen.
- `finish()` removes the splash screen so the user cannot go back to it.

## 7. Login Screen Implementation

Files:

```text
activity_login.xml
LoginActivity.java
```

The XML creates:

- Welcome text
- Email input
- Password input
- Forgot password text
- Login button
- Sign up clickable text

The input fields use Material Components:

```xml
<com.google.android.material.textfield.TextInputLayout>
    <com.google.android.material.textfield.TextInputEditText />
</com.google.android.material.textfield.TextInputLayout>
```

Simple explanation:

- `TextInputLayout` gives the input box Material styling.
- `TextInputEditText` is the actual editable text field.
- `startIconDrawable` adds icons inside the input.
- `endIconMode="password_toggle"` adds the eye icon for password visibility.

The login button is connected in Java:

```java
Button loginButton = findViewById(R.id.loginButton);

loginButton.setOnClickListener(v -> {
    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
    startActivity(intent);
    finish();
});
```

Simple explanation:

- `findViewById()` finds the button from XML.
- `setOnClickListener()` runs code when the button is clicked.
- The Intent opens `MainActivity`.
- `finish()` closes the login screen after login.

The sign up text uses `SpannableString` and `ClickableSpan`:

```java
setupSignUpText(signUpText);
```

This makes only the "Sign up" part clickable instead of the whole TextView.

## 8. Sign Up Screen Implementation

Files:

```text
activity_sign_up.xml
SignUpActivity.java
```

The XML creates:

- Full name input
- Email input
- Password input
- Confirm password input
- Sign up button
- Login clickable text

The sign up button currently opens the login screen:

```java
signUpButton.setOnClickListener(v -> {
    Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
    startActivity(intent);
    finish();
});
```

Simple explanation:

- In a real app, this is where you would validate user input and create an account.
- In this demo, clicking sign up simply returns to login.

The login text uses `ClickableSpan`, and when clicked it calls:

```java
onBackPressed();
```

This takes the user back to the previous screen.

## 9. Home Screen Implementation

Files:

```text
activity_main.xml
MainActivity.java
```

The home screen shows:

- Green header
- Greeting text
- Balance card
- Total income
- Total expenses
- Bottom navigation

Important XML components:

- `View` is used as a colored header background.
- `MaterialCardView` is used for the balance card.
- `TextView` is used for labels and values.
- `BottomNavigationView` is used for the bottom menu.

Example:

```xml
<com.google.android.material.bottomnavigation.BottomNavigationView
    android:id="@+id/bottomNav"
    app:menu="@menu/bottom_nav_menu" />
```

This connects the bottom navigation to:

```text
res/menu/bottom_nav_menu.xml
```

The Java file sets Home as the selected item:

```java
bottomNav.setSelectedItemId(R.id.nav_home);
```

Then it listens for menu clicks:

```java
bottomNav.setOnItemSelectedListener(item -> {
    int itemId = item.getItemId();
    if (itemId == R.id.nav_history) {
        startActivity(new Intent(MainActivity.this, HistoryActivity.class));
        return true;
    }
    return itemId == R.id.nav_home;
});
```

Simple explanation:

- When a bottom menu item is clicked, Java checks its ID.
- If the user taps History, the app opens `HistoryActivity`.
- If the user taps Tips, it opens `TipsActivity`.
- If the user taps Add Expense, it opens `AddExpenseActivity`.
- If the user taps Add Income, it opens `AddIncomeActivity`.

## 10. Bottom Navigation Menu

File:

```text
res/menu/bottom_nav_menu.xml
```

This file defines the bottom navigation items:

```xml
<item
    android:id="@+id/nav_home"
    android:icon="@drawable/ic_home"
    android:title="@string/nav_home" />
```

Each menu item has:

- An ID, used in Java
- An icon, shown in the bottom navigation
- A title, shown below the icon

The same bottom navigation menu is reused in:

- Home
- Add Expense
- Add Income
- History
- Tips

That is why all these screens have `BottomNavigationView` in their XML files.

## 11. Add Expense Screen Implementation

Files:

```text
activity_add_expense.xml
AddExpenseActivity.java
```

The XML creates:

- Header with back button, title, and save icon
- Expense category input
- Amount input
- Date input
- Location input
- Notes input
- Save expense button
- Bottom navigation

The screen uses a `ScrollView` so the form can scroll if the phone screen is small.

Important form pattern:

```xml
<TextView
    android:text="@string/expense_category" />

<com.google.android.material.textfield.TextInputLayout>
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/categoryEt"
        android:hint="@string/enter_expense_category" />
</com.google.android.material.textfield.TextInputLayout>
```

Simple explanation:

- First, a label tells the user what to enter.
- Then a text input lets the user type the value.
- The ID allows Java to read or control that input if needed.

The Java connects the back button:

```java
backBtn.setOnClickListener(v -> finish());
```

Simple explanation:

- `finish()` closes the current activity and returns to the previous screen.

The save button currently does this:

```java
saveButton.setOnClickListener(v -> {
    Toast.makeText(this, "Expense Saved Successfully", Toast.LENGTH_SHORT).show();
    finish();
});
```

Simple explanation:

- `Toast.makeText()` shows a short popup message.
- The current version does not save the data permanently.
- `finish()` closes the screen after showing the message.

## 12. Add Income Screen Implementation

Files:

```text
activity_add_income.xml
AddIncomeActivity.java
```

This screen is almost the same as Add Expense.

The difference is:

- It uses "Income Source" instead of "Expense Category".
- The title is "Add Income".
- The save button says "SAVE INCOME".
- The Toast says "Income Saved Successfully".

The Java logic is the same:

- Back button closes the screen.
- Save button shows a Toast.
- Bottom navigation opens the other screens.

## 13. History Screen Implementation

Files:

```text
activity_history.xml
item_history.xml
HistoryActivity.java
```

The history screen shows:

- Header
- Back button
- Filter icon
- Search bar
- A list of transaction items
- Bottom navigation

The important idea here is layout reuse.

Instead of writing the same transaction card many times, the project creates one reusable layout:

```text
item_history.xml
```

Then `activity_history.xml` includes it twice:

```xml
<include
    android:id="@+id/item1"
    layout="@layout/item_history" />

<include
    android:id="@+id/item2"
    layout="@layout/item_history" />
```

Simple explanation:

- `item_history.xml` is a template for one history item.
- `<include>` places that template inside the History screen.
- Each included item gets its own ID, such as `item1` and `item2`.

In Java, `setupHistoryItems()` changes the text, icon, and color for each item:

```java
View item1 = findViewById(R.id.item1);
((TextView) item1.findViewById(R.id.itemName)).setText("Salary");
((TextView) item1.findViewById(R.id.itemAmount)).setText("+ TZS 200,000");
```

Simple explanation:

- First find the included item.
- Then find child views inside that item.
- Then set the item name, date, amount, icon, and color.

The first item is an income:

```text
Salary
+ TZS 200,000
green color
```

The second item is an expense:

```text
Food
- TZS 15,000
red color
```

## 14. Tips Screen Implementation

Files:

```text
activity_tips.xml
TipsActivity.java
```

The tips screen shows:

- Header
- Back button
- Refresh icon
- Today's tip card
- Motivation card
- Bottom navigation

The tips are static text from `strings.xml`:

```xml
<string name="tip_content">Save first, then spend what is left.</string>
<string name="motivation_content">The goal is not to be rich, the goal is to be financially free.</string>
```

The Java file mainly handles:

- Back button click
- Bottom navigation click

There is no code yet for the refresh button.

## 15. Styling System

The app styling is mainly controlled by these files:

```text
res/values/colors.xml
res/values/strings.xml
res/values/themes.xml
res/drawable/*.xml
```

### colors.xml

This file stores app colors:

```xml
<color name="primary_green">#2E7D32</color>
<color name="expense_red">#D32F2F</color>
<color name="income_green">#388E3C</color>
```

Instead of writing colors directly everywhere, layouts use:

```xml
android:textColor="@color/primary_green"
```

This is better because if you change the color in one place, the whole app updates.

### strings.xml

This file stores text:

```xml
<string name="login_btn">LOGIN</string>
```

Layouts use:

```xml
android:text="@string/login_btn"
```

This is better because:

- Text is organized in one place.
- It is easier to translate the app later.
- XML files become cleaner.

### themes.xml

The project uses a Material Components theme:

```xml
<style name="Theme.ExpenseApp" parent="Theme.MaterialComponents.DayNight.NoActionBar">
```

Simple explanation:

- `MaterialComponents` allows Material UI widgets like `MaterialCardView`, `TextInputLayout`, and `BottomNavigationView`.
- `NoActionBar` removes the default Android top bar because the app designs its own headers.

### drawable XML files

Drawable XML files create icons and background shapes.

Examples:

- `bg_search.xml` styles the search bar background.
- `bg_icon_salary.xml` styles the icon background for Salary.
- `bg_circle_green.xml` creates a circular green shape.
- `ic_home.xml`, `ic_history.xml`, and other files provide icons.

## 16. Intents And Navigation

An Intent is used to open another activity.

Basic pattern:

```java
Intent intent = new Intent(CurrentActivity.this, NextActivity.class);
startActivity(intent);
```

Example from Login:

```java
Intent intent = new Intent(LoginActivity.this, MainActivity.class);
startActivity(intent);
finish();
```

Simple explanation:

- `LoginActivity.this` is the current screen.
- `MainActivity.class` is the screen we want to open.
- `startActivity(intent)` opens the screen.
- `finish()` closes the current screen.

Some screens use:

```java
intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
```

Simple explanation:

- This helps return to an existing Home screen instead of stacking many Home screens on top of each other.
- It keeps navigation cleaner.

## 17. How To Build A New Screen In This Project

To add a new screen, follow this flow:

1. Create a layout XML file in `res/layout`.

Example:

```text
activity_example.xml
```

2. Create a Java activity file.

Example:

```text
ExampleActivity.java
```

3. Connect the Java file to the XML layout:

```java
setContentView(R.layout.activity_example);
```

4. Give important XML views IDs:

```xml
android:id="@+id/exampleButton"
```

5. Find those views in Java:

```java
Button exampleButton = findViewById(R.id.exampleButton);
```

6. Add click behavior:

```java
exampleButton.setOnClickListener(v -> {
    startActivity(new Intent(ExampleActivity.this, MainActivity.class));
});
```

7. Register the activity in `AndroidManifest.xml`:

```xml
<activity android:name=".ExampleActivity" />
```

If you forget step 7, the screen may crash when Android tries to open it.

## 18. How XML And Java Work Together

Think of it like this:

```text
XML = what the screen looks like
Java = what the screen does
```

Example:

XML:

```xml
<Button
    android:id="@+id/saveButton"
    android:text="@string/save_expense" />
```

Java:

```java
Button saveButton = findViewById(R.id.saveButton);
saveButton.setOnClickListener(v -> {
    Toast.makeText(this, "Expense Saved Successfully", Toast.LENGTH_SHORT).show();
});
```

Logical flow:

```text
User sees button from XML
User taps button
Java listener runs
Toast message appears
Activity closes or opens another screen
```

## 19. Important Android Components Used

### Activity

An Activity is one screen of the app.

Examples:

- `LoginActivity`
- `MainActivity`
- `HistoryActivity`

### ConstraintLayout

Used to position views by connecting them to the parent or to other views.

Example:

```xml
app:layout_constraintTop_toTopOf="parent"
app:layout_constraintStart_toStartOf="parent"
```

Simple explanation:

- This pins a view to the top and start of the screen.

### LinearLayout

Used to arrange views in one direction.

Example:

```xml
android:orientation="vertical"
```

Simple explanation:

- Child views appear from top to bottom.

### ScrollView

Used when content may be taller than the screen.

### MaterialCardView

Used to create card-like UI with rounded corners and elevation.

### BottomNavigationView

Used to switch between main app screens from the bottom menu.

### Toast

Used to show a short message.

Example:

```java
Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
```

## 20. Current Limitations

For presentation, be clear about what the app currently does and does not do.

Currently implemented:

- UI screens are created.
- Navigation between screens works.
- Login and sign up screens are connected.
- Add income and add expense screens show forms.
- Save buttons show success messages.
- History screen displays sample records.
- Bottom navigation opens main screens.

Not yet implemented:

- Real login authentication
- Real account registration
- Saving income or expenses
- Database storage
- Search filtering
- Date picker
- Location picker
- Refreshing tips
- Calculating balance dynamically

## 21. How To Explain The Project In A Presentation

You can explain it like this:

ExpenseApp is an Android application built using Java and XML. XML files are used to design each screen, while Java activity files control the behavior of each screen. The app starts from the splash screen, waits for three seconds, then opens the login screen. From login, the user can go to the main dashboard or open the sign up screen.

The dashboard shows a summary of total balance, income, and expenses. The bottom navigation menu is reused across the main screens so the user can move to Add Expense, Add Income, History, and Tips. Each bottom navigation item has an ID in `bottom_nav_menu.xml`, and Java checks that ID to decide which activity to open using an Intent.

The Add Expense and Add Income screens use Material input fields to collect details such as category or source, amount, date, location, and notes. In the current version, pressing Save displays a success Toast and closes the screen. The app does not yet store the entered data permanently.

The History screen demonstrates reusable layout design. One transaction layout is created in `item_history.xml`, then included twice in the history screen. Java changes the text, icon, amount, and color of each included item.

The app styling is controlled through shared resource files. Colors are kept in `colors.xml`, text labels are kept in `strings.xml`, and the theme is defined in `themes.xml`. This keeps the project organized and makes it easier to update the design.

## 22. Simple Code Writing Order

If you were writing this project from scratch, a good order would be:

1. Create the Android project.
2. Add colors in `colors.xml`.
3. Add text labels in `strings.xml`.
4. Set the Material theme in `themes.xml`.
5. Create the splash layout and `SplashActivity`.
6. Register `SplashActivity` as launcher in `AndroidManifest.xml`.
7. Create login layout and `LoginActivity`.
8. Create sign up layout and `SignUpActivity`.
9. Create the home layout and `MainActivity`.
10. Create `bottom_nav_menu.xml`.
11. Add `BottomNavigationView` to the main screens.
12. Create Add Expense and Add Income layouts and activities.
13. Create the reusable `item_history.xml`.
14. Create History layout and `HistoryActivity`.
15. Create Tips layout and `TipsActivity`.
16. Register every activity in the manifest.
17. Connect buttons using `findViewById()`.
18. Connect navigation using `Intent`.
19. Run the app and test every screen.

## 23. Final Logical Summary

The whole project follows this pattern:

```text
Create XML layout
    -> give important views IDs
    -> create Java Activity
    -> call setContentView()
    -> find views with findViewById()
    -> add button click listeners
    -> use Intent to move screens
    -> register Activity in Manifest
```

That is the main logic you need to understand to write and connect this app.
