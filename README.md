# Personal Video Game Notebook

**Object-Oriented Programming — Fall 2026 | New York University | Group 21**

The Personal Video Game Notebook is a Java desktop application for organizing a personal game library and tracking gaming progress. Users can record game information, manage custom objectives, track playtime and completion, and save their progress locally between sessions.

---

## Features

- Create, view, edit, and delete game entries.
- Organize games using descriptions and customizable tags.
- Manage objective checklists with descriptions, difficulty levels, and completion status.
- Track playtime with quick-add controls and milestone indicators.
- View game completion percentages and collection statistics.
- Search dynamically by game name or tag, sort entries, and filter by completion status.
- Save and retrieve game entries using local JSON-formatted `.nb` files.

---

## Requirements

- JDK 21 (recommended and tested).
- A desktop environment capable of running Java Swing.
- Eclipse IDE (optional; the project can also be run from the command line).
- `org.json` — included in `JavaProject/lib/json-20250517.jar`; no separate download is required.

---

## Running the Application

### Option 1: Eclipse

1. Download and extract the repository or clone it locally.
2. In Eclipse, select **File > Import > General > Existing Projects into Workspace**.
3. Select the `JavaProject` directory and import `OOP_2026_Final`.
4. Ensure the project uses JDK 21 and the included JSON JAR is on the module path.
5. Open `src/gui_classes/MainGUI.java` and select **Run As > Java Application**.

### Option 2: Command Line

From the repository root, navigate to the Java project and compile the source files.

**macOS / Linux:**

```bash
cd JavaProject
mkdir -p out
javac --module-path lib -d out src/module-info.java src/data_classes/*.java src/gui_classes/*.java
java --module-path "out:lib" -m OOP_2026_Final/gui_classes.MainGUI
```

**Windows (PowerShell):**

```powershell
cd JavaProject
New-Item -ItemType Directory -Force out | Out-Null
$sources = (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
javac --module-path lib -d out $sources
java --module-path "out;lib" -m OOP_2026_Final/gui_classes.MainGUI
```

---

## Project Structure

```text
ErrolHenryJason-OOP-Final/
├── JavaProject/
│   ├── src/
│   │   ├── data_classes/    # Domain models and persistence
│   │   ├── gui_classes/     # Swing interface and interactions
│   │   └── module-info.java
│   ├── lib/                 # JSON dependency
│   └── notebook_data/       # Saved game entries
├── uml_diagrams/
│   ├── use_case/
│   ├── class/
│   └── sequence/
├── project_report/          # Project report and documentation
└── README.md
```

---

## Object-Oriented Design

The application separates its domain models, graphical interface, and persistence responsibilities. `Notebook` manages the collection of `NotebookEntry` objects, each of which contains a checklist of `ChecklistEntry` objects. `NotebookRepository` defines the persistence contract, while `NotebookStorage` implements local file storage. `EntryForm` consolidates shared interface functionality used by the entry windows.

This design incorporates encapsulation, abstraction, composition, inheritance, polymorphism, and SOLID principles, including dependency inversion through the repository interface.

---

## Data Storage

Game entries are saved individually as JSON-formatted `.nb` files in a `notebook_data/` directory relative to the application's working directory. Running from `JavaProject/` keeps saved entries in `JavaProject/notebook_data/`. Use the same working directory each time to access the same collection. No internet connection or external database is required to use the application.

---

## Documentation

- [Project Report](project_report/)
- [Use Case Diagram](uml_diagrams/use_case/)
- [Class Diagram](uml_diagrams/class/)
- [Sequence Diagrams](uml_diagrams/sequence/)

The UML diagrams are provided in `.uxf` (UMLet), `.pdf`, and `.png` formats.

---

## Contributors

| Name | GitHub Username |
| --- | --- |
| Jason Blacher | [purrfexionator](https://github.com/purrfexionator) |
| Henry Amato | [conceptualhenry](https://github.com/conceptualhenry) |
| Errol Chouest | [3rr-0l](https://github.com/3rr-0l) |
