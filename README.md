# Quiz Management System (Core Java + Swing + MySQL)

## Setup
1. Install JDK 11+ and MySQL 8.
2. Run `sql/schema.sql` in MySQL (creates DB `quizdb`, tables, sample questions).
3. Download `mysql-connector-j-8.x.jar` and put it in `lib/`.
4. Edit `USER` / `PASS` in `src/Dao.java`.
5. Compile and run (Windows use `;` instead of `:`):
```
mkdir out
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" Main
```
Login: admin / admin123. Students self-register on the login screen.
Import sample questions via Admin > Questions > Import (questions_sample.txt).

## Topic map
| Topic | Where |
|---|---|
| Exception handling | `QuizException`, try/catch/finally, try-with-resources in `Dao`, `FileService` |
| OOP | `Models.java`: abstraction, inheritance (User > Admin/Student), polymorphism, interface `Gradable`, encapsulation |
| Swing | `LoginFrame`, `AdminFrame`, `QuizFrame`, `Theme` (CardLayout, JTabbedPane, JTable, dialogs) |
| Control statements | switch grading in `QuizFrame.submit()`, loops/if everywhere |
| Arrays | `String[] options` in `Question`, `JRadioButton[]`, `JTextField[]` |
| Access modifiers | private fields + public getters, protected constructor in `User`, package-private classes |
| String | `StringBuilder`, `String.format`, `split`, `trim`, `repeat` |
| Collections | `List`, `Map` (answers), `Collections.shuffle`, `Arrays.asList` |
| Java I/O | `FileService`: CSV export, TXT import, `quiz.log` |
| Multithreading | countdown timer `Thread`, `SwingWorker` for DB calls, `synchronized` logging, `volatile` flag |
