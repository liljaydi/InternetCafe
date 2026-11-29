# Internet Cafe Management System

A desktop app for running an internet cafe: track which computers are in use, bill customers by the second, and keep a history of every finished session.

Built with Java Swing. Data is saved in plain text files, with no database.

## A Quick Tour

![Dashboard](screenshots/dashboard.png)

The app has one window with a sidebar and three pages.

| Page | What you do there |
|---|---|
| **Dashboard** | See every computer as a box: green is available, red is in use with a live timer. Click one to start a session, end it, and confirm payment. |
| **Computer Manager** | Add, edit and delete computers. Set the hourly rate for each category. |
| **Sessions History** | A read-only table of every finished (ended and paid) session, newest first. |

### How a session works
1. **Start Session**: the box turns red and the timer starts.
2. **End Session**: the box turns green again. The form shows the end time, duration and total cost, and waits for payment.
3. **Confirm Payment**: the form clears and the session moves to the history.

## Features
- [x] Dashboard with live elapsed time and running cost
- [x] Per-second billing
- [x] Add, edit and delete computers (Standard, Gaming, Premium)
- [x] Editable hourly rates (defaults: Standard 30, Gaming 45, Premium 60)
- [x] Sessions history table
- [x] Everything saved to files and restored on startup, including sessions still running

## Rules Worth Knowing
- A computer with an open session (running, or ended but unpaid) can't be edited or deleted.
- Changing a rate only affects sessions started afterwards. Each session saves its rate when it starts, so a bill never changes halfway through.
- History rows keep the computer's name, even if the computer is renamed or deleted later.
- Computer names must be unique (not case-sensitive) and can't contain `|`.

## How the Code Is Organized

The UI never touches data directly. Every request goes down through the layers:

```
ui  →  service  →  repository  →  data/*.txt
```

| Package | Responsibility |
|---|---|
| `ui` | Swing panels. They display things, react to clicks and show error messages. No business rules. |
| `service` | The rules: validation, billing, "can this computer be deleted?". Throws readable exceptions. |
| `repository` | Stores and loads data. The only package that reads or writes files. |
| `model` | The data classes: `Computer` (and subclasses), `Session`. |

### Object-oriented design
- **Abstraction and inheritance:** `Computer` is abstract, with `StandardComputer`, `GamingComputer` and `PremiumComputer` extending it.
- **Polymorphism:** each subclass overrides `getHourlyRate()`, so the session service just calls `computer.getHourlyRate()` without checking the category.
- **Encapsulation and immutability:** `Computer` and `Session` can't be changed after creation. An "edit" builds a new object that replaces the old one.
- **Factory:** `ComputerFactory` creates the right subclass from a category name. It is used when adding computers and when loading them from the file.

## Project Structure

```
src/
├── Main.java
├── model/
│   ├── Computer.java            (abstract)
│   ├── StandardComputer.java
│   ├── GamingComputer.java
│   ├── PremiumComputer.java
│   ├── ComputerFactory.java
│   └── Session.java
├── repository/
│   ├── ComputerRepository.java
│   ├── SessionRepository.java
│   ├── RateRepository.java
│   ├── FileStorage.java         (the only class that touches the disk)
│   └── StorageException.java
├── service/
│   ├── ComputerService.java
│   ├── SessionService.java
│   └── RateService.java
└── ui/
    ├── MainFrame.java
    ├── SidebarPanel.java
    ├── DashboardPanel.java
    ├── ComputerCardRenderer.java
    ├── ComputerManagerPanel.java
    ├── RatePanel.java
    ├── SessionHistoryPanel.java
    ├── TableButtons.java
    └── Formats.java
```

## Saved Data

Three text files are created in a `data/` folder next to where you run the app:

| File | Line format |
|---|---|
| `computers.txt` | `id\|name\|category` |
| `sessions.txt` | `id\|computerId\|computerName\|customer\|start\|rate\|end\|paid` |
| `rates.txt` | `category\|rate` |

They are loaded before the window opens and rewritten after every change. If a file is damaged, the app shows an error naming the file and line, and closes without overwriting anything. Delete the `data/` folder to start fresh.

## Running It

**Requirements:** JDK 11 or newer.

**From an IDE:** open the project and run `Main`. Run it from the project root so `data/` is created there.

**From the command line** (in the project root):
```
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

## Tech Stack
- Java (Swing for the UI)
- Plain text files for storage (`java.nio.file`)

## Limitations
- Elapsed time uses the computer's system clock.
- Hourly rates are stored as static values in the computer subclasses, so they are shared by the whole app.
- Money is stored as `double`, which is not used for real accounting.

## About
A learning project for practicing Java OOP (inheritance, polymorphism, encapsulation) and a layered structure with a Swing UI.

---
GitHub: [liljaydi](https://github.com/liljaydi)