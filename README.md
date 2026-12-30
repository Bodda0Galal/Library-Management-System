# 📚 Library Management System

A desktop **Library Management System** built with **Java (Swing)** that demonstrates core **Object-Oriented Programming (OOP)** principles, featuring a modern translucent GUI, live dashboard statistics, search & filtering, and file persistence.

Created by **Abdelrahman Ramadan Galal** — Faculty of Computers & Information, Assiut University.

---

## ✨ Features

* **Modern Graphical User Interface (GUI):** Built with Java Swing using a custom background image, translucent panels, Nimbus Look & Feel, and color-coded status badges (`AVAILABLE` / `BORROWED`).
* **Live Dashboard Statistics:** Real-time counters displaying **Total Items**, **Available**, and **Borrowed** items.
* **Item Management (CRUD):** Add new **Books** or **Magazines** with validation (preventing duplicate IDs and invalid inputs) and delete available items with confirmation.
* **Borrow & Return System:** Check out items with the borrower's name and return them with automatic late fee calculation.
* **Late Fee Estimator:** Simulate and calculate late fees for any selected item without returning it.
* **Real-Time Search & Filtering:** Instantly search by details and filter by `All Items`, `Available Only`, `Borrowed Only`, `Books Only`, or `Magazines Only`.
* **Persistent Storage:** Automatically saves and loads all library records to/from a local file (`library_data.txt`).

---

## 🧠 OOP Principles Applied

This project is structured around the four pillars of Object-Oriented Programming:

1. **Encapsulation:**
   * All fields in `LibraryItem`, `Book`, and `Magazine` are declared `private`.
   * Access and modification are controlled through getters and setters with strict validation rules (e.g., preventing empty IDs/titles/authors and ensuring positive issue numbers).
2. **Abstraction:**
   * `LibraryItem` is an `abstract` base class that defines the shared structure and abstract methods (`getDetails()` and `calculateLateFee(int daysLate)`) without exposing implementation details.
3. **Inheritance:**
   * Both `Book` and `Magazine` extend `LibraryItem`, inheriting shared attributes (`id`, `title`, `borrowed`, `borrowerName`) and common behaviors (`borrow()`, `giveBack()`, `getStatusText()`).
4. **Polymorphism:**
   * The GUI stores and processes all items uniformly inside polymorphic collections (`List<LibraryItem>`).
   * `Book` and `Magazine` override `getDetails()` and `calculateLateFee()` differently:
     * **Book:** `$2.00` per day late.
     * **Magazine:** `$1.00` per day late.

---

## 📁 Project Structure

* `LibraryItem.java` — Abstract superclass defining common properties and abstract methods.
* `Book.java` — Subclass representing books (adds `author` and `$2.00/day` late fee).
* `Magazine.java` — Subclass representing magazines (adds `issueNumber` and `$1.00/day` late fee).
* `LibraryGUI.java` — Main Java Swing application, UI rendering, event handling, and file I/O logic.
* `library_data.txt` — Pipe-delimited flat file used for saving and loading library inventory.
* `wallpaperflare.com_wallpaper(2).jpg` — Background image used in the custom `BackgroundPanel`.

---

## 🚀 How to Run

1. Make sure you have **Java (JDK 17 or higher)** installed.
2. Ensure all `.java` files, `library_data.txt`, and `wallpaperflare.com_wallpaper(2).jpg` are in the same directory.
3. Open your terminal in the project folder and run:
   ```bash
   javac *.java
   java LibraryGUI
