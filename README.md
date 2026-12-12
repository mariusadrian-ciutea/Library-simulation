<div align="center">

# 📚 Library Simulation

**A console-based library management system written in pure Java.**<br>
Two user roles · file-based persistence · defensive data loading · statistical reports

<br>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![OOP](https://img.shields.io/badge/Paradigm-OOP-6f42c1?style=for-the-badge)
![Console](https://img.shields.io/badge/Interface-Console-24292e?style=for-the-badge&logo=gnometerminal&logoColor=white)
![Dependencies](https://img.shields.io/badge/Dependencies-none-2ea44f?style=for-the-badge)
![JavaDoc](https://img.shields.io/badge/Docs-JavaDoc-0366d6?style=for-the-badge)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=for-the-badge&logo=intellijidea&logoColor=white)

<br>

<img src="assets/terminal-demo.svg" alt="Librarian session: login, main menu, reports submenu and an author report" width="780">

<sub>A real librarian session: log in, open the reports submenu, generate a report for an author. The interface is in Romanian.</sub>

</div>

<br>

## 📌 At a glance

<div align="center">

| 🧱 Classes | 📦 Packages | 📝 Lines of code | ⚠️ Custom exceptions | 📊 Report types | 📖 Sample data |
|:---:|:---:|:---:|:---:|:---:|:---:|
| **18** | **5** | **2,100+** | **4** | **4** | **72 books · 14 categories** |

</div>

<br>

## ✨ Features

The app starts with a login screen and adapts the menu to the role you pick.

| 📖 Everyone | 🙋 Reader | 🗂️ Librarian |
|---|---|---|
| Browse the whole catalogue, grouped by category | Borrow a book (asks for author and year if two titles match) | See every loan made on a given date |
| Filter by **author** or **category** | View your own borrowed books | Generate **4 types of reports** saved to disk |
| Split the catalogue into **available** and **borrowed** | Return a book | Add new books to the catalogue |
| Search by **title** (case-insensitive) or **publication year** | | |

Every session ends with an automatic save: users, books and loans are written back to text files, so nothing is lost between runs.

<br>

## 🏗️ How it works

```mermaid
flowchart LR
    A[(Carti.txt<br>Utilizatori.txt<br>Împrumuturi.txt)] -->|load at start| B[ManagerMemorie<br><i>in-memory store</i>]
    B --> C[Meniu]
    C --> D{Logare}
    D -->|1 · reader| E[ActiuniNormal]
    D -->|2 · librarian| F[ActiuniBibliotecar]
    C --> G[ActiuniComune]
    F -->|reports| H[(rapoarte/*.txt)]
    C -->|exit| I[SalveazaInFisiere]
    I -->|save all| A
```

1. **Load:** `ManagerMemorie` reads the three text files into collections in memory.
2. **Log in:** `Logare` asks for a role and, for readers, a username.
3. **Act:** `Meniu` routes each numbered choice to the right action class.
4. **Save:** on exit, `SalveazaInFisiere` writes every collection back to disk.

<br>

## 🧩 Class design

```mermaid
classDiagram
    direction LR
    class Carte {
        -String titlu
        -String autor
        -int an_publicare
        -boolean esteDisponibila
        -String categorie
        +toString()
        +toStringLite()
    }
    class Imprumut {
        -String idCarte
        -LocalDateTime data
        -boolean esteActiv
        -LocalDateTime dataRestituire
    }
    class Utilizator {
        -boolean esteBibliotecar
        -String username
        -List~Carte~ cartiImprumutate
    }
    class ManagerMemorie {
        -Map biblioteca
        -Map imprumuturi
        -Set categorii
        -Set utilizatori
        +citesteTXT()
        +readBorrowed()
        +readUsers()
    }
    class SalveazaInFisiere {
        +salveazaTOT()
        +saveRaport()
    }
    ManagerMemorie "1" o-- "*" Carte
    ManagerMemorie "1" o-- "*" Imprumut
    Utilizator --> Carte : borrows
    SalveazaInFisiere --> ManagerMemorie : persists
```

| Package | Responsibility |
|---|---|
| `obiectereale` | Domain model: `Carte`, `Imprumut`, `Utilizator` |
| `actiuni` | Business logic per role, plus the in-memory store and persistence |
| `interfata` | Console menus and login flow |
| `exceptii` | Custom checked and unchecked exceptions |
| *(default)* | `Main`, the entry point |

<br>

## 💾 Data & persistence

The data lives in collections chosen for fast lookups:

| Collection | Type | Why |
|---|---|---|
| `biblioteca` | `Map<String, List<Carte>>` | Books grouped by category, so filtering by category is a single lookup |
| `imprumuturi` | `Map<String, List<Imprumut>>` | Each user's loan history, kept under their username |
| `categorii` | `Set<String>` | Unique category names |
| `utilizatori` | `Set<String>` | Unique usernames |

On disk, each record is one line with fields separated by `##`:

```text
# Carti.txt         title ## author ## year ## available ## category
Dune##Frank Herbert##1965##true##SF

# Împrumuturi.txt   user ## book id ## borrowed at ## active ## returned at
Bibi##Idiotul!#!Feodor Dostoievski!#!1869##2026-11-04T20:53:45##false##2026-11-05T21:11:56
```

**Defensive loading:** a corrupt line (wrong field count, missing text, an invalid year or date) is reported and skipped. The rest of the file still loads:

```java
try {
    String[] bucati = linie.split("##");
    if (bucati.length != 5) {
        throw new DateInvalide("Linie incompletă sau coruptă.");
    }
    int an = Integer.parseInt(bucati[2]);
    if (an < 0 || an > LocalDate.now().getYear()) {
        throw new AnInvalid("An publicare invalid: " + an);
    }
    // ... build the book and add it to its category
} catch (DateInvalide | AnInvalid | NumberFormatException e) {
    System.out.println("Eroare la încărcarea unei cărți din fișier: " + e.getMessage() + ". Linia a fost ignorată.");
}
```

<br>

## ⚠️ Custom exceptions

| Exception | Kind | Thrown when |
|---|---|---|
| `OptiuneInvalida` | ✅ checked | A menu choice is outside the valid options |
| `CatInexistenta` | ✅ checked | The requested category does not exist |
| `DateInvalide` | ⚡ unchecked | A required field is empty, a date is not `YYYY-MM-DD`, or a file line is corrupt |
| `AnInvalid` | ⚡ unchecked | A publication year is negative or in the future |

Invalid input never crashes the app: each error prints a clear message and the question is asked again.

<br>

## 📊 Reports

The librarian can generate four reports. Each one is **appended with a timestamp** to its own file in `src/rapoarte/`, so earlier reports are kept.

| # | Report | Output file |
|:---:|---|---|
| 1 | All books by an author, plus the category they wrote most in | `Raport autor.txt` |
| 2 | All books in a category | `Raport categorie.txt` |
| 3 | Loans on a specific date, with the return rate per user | `Data specifica.txt` |
| 4 | Loans over a date range | `Raport Imprumuturi pe Interval.txt` |

<details>
<summary><b>📄 Sample output: author report</b></summary>

```text
Generat la: 2026-12-12T18:03:45
RAPORT CU TOATE CĂRȚILE SCRISE DE FRANK HERBERT
În baza de date a bibliotecii avem un total de 4 cărți scrise de autorul Frank Herbert.
Acestea sunt:
     Dune publicată în anul 1965
     Mântuitorul Dunei publicată în anul 1969
     Copiii Dunei publicată în anul 1976
     Împăratul-Zeu al Dunei publicată în anul 1981
În baza noastră de date, acest autor a scris cel mai mult în categoria [SF].
Am găsit 3 lucrări scrise de Frank Herbert din această categorie.
```

</details>

<details>
<summary><b>📄 Sample output: loans on a date</b></summary>

```text
ÎMPRUMUTURILE EFECTUATE LA DATA: 2026-11-04
În această dată, utilizatorii au împrumutat cărți după cum urmează:
Bibi a  împrumutat 2 cărți:
        [Ferma animalelor] - Încă nu a fost înapoiată
        [Idiotul] - Încă nu a fost înapoiată
Bibi a restituit 0 din totalul de cărți împrumutate.
Cu alte cuvinte, a restituit 0.0% din totalul de cărți împrumutate.
```

</details>

<br>

## 🚀 Getting started

**Requirements:** JDK 21 (the project's language level). There are no external libraries.

> [!IMPORTANT]
> Run the app from the **project root**. The data files are read from relative paths such as `src/Carti.txt`.

### Option 1: IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Open `src/Main.java` and click **Run**.

### Option 2: command line

```bash
# macOS / Linux
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -cp out Main
```

```powershell
# Windows (PowerShell)
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java "-Dfile.encoding=UTF-8" -cp out Main
```

Then choose **1** to log in as a reader or **2** to log in as a librarian.

<br>

## 📁 Project structure

```text
Biblioteca_ciutea/
├── src/
│   ├── Main.java                  # entry point
│   ├── obiectereale/              # domain model
│   │   ├── Carte.java
│   │   ├── Imprumut.java
│   │   └── Utilizator.java
│   ├── actiuni/                   # business logic and persistence
│   │   ├── ActiuniComune.java
│   │   ├── ActiuniNormal.java
│   │   ├── ActiuniBibliotecar.java
│   │   ├── ManagerMemorie.java
│   │   └── SalveazaInFisiere.java
│   ├── interfata/                 # console menus and login
│   │   ├── Meniu.java
│   │   ├── Logare.java
│   │   ├── OptiuniComune.java
│   │   ├── OptiuniNormal.java
│   │   └── OptiuniBibliotecar.java
│   ├── exceptii/                  # custom exceptions
│   ├── rapoarte/                  # generated reports
│   ├── Carti.txt                  # book catalogue
│   ├── Utilizatori.txt            # usernames
│   └── Împrumuturi.txt            # loan history
├── JavaDoc/                       # generated API documentation
└── assets/                        # images for this README
```

<br>

## 📖 Documentation

- **API docs:** every class and public method is documented with JavaDoc. Open [`JavaDoc/index.html`](JavaDoc/index.html) in a browser.
- **Project documentation (Romanian):** [`src/Documentație - aplicație pentru gestiunea unei biblioteci.docx`](src/)

<br>

## 🎓 Context

Built as a project for the object-oriented programming course in the **Master's in E-Business** at the Bucharest University of Economic Studies (ASE).

<br>

<div align="center">

### 👤 Author

**Marius Adrian Ciutea**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-marius--adrian--ciutea-0A66C2?style=flat-square&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/marius-adrian-ciutea)
[![GitHub](https://img.shields.io/badge/GitHub-mariusadrian--ciutea-181717?style=flat-square&logo=github&logoColor=white)](https://github.com/mariusadrian-ciutea)

</div>
