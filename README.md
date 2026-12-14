# CS611 - Final Project
## Grading System

Mark Noonan
Tyler Smith
Eshaann Sharma

## Files:
Main.java: Creates the DAOs and managers, connects them, and opens the login window

### model
Professor.java: Stores the logged-in professor and the list of courses they own
Course.java: Stores a class and everything in it: its semester, enrollments, assignment types, assignments, grading scale, and grading strategy. Calculates a student's grade by passing it to its strategy
Semester.java: Stores the term and year a course runs in
Enrollment.java: Connects one student to one course and holds that student's notes and scores for the course
Student.java: Stores a student's ID, name, and email
GradingScale.java: Turns a percentage into a letter grade using a list of cutoffs (BU's scale by default)
GradeBoundary.java: Stores one letter grade and the minimum percentage needed for it
StudentGrade.java: Stores one row of the gradebook: a student, their points, their percentage, and their letter grade

### model/CompositeAssignment
Assignment.java: Interface shared by every assignment, single or grouped
AbstractAssignment.java: Stores the name, type, weights, and dropped status shared by every assignment
DiscreteAssignment.java: A single graded assignment with a maximum number of points (the leaf)
ContinualAssignment.java: A group of assignments, such as weekly quizzes, graded as the weighted average of its children (the composite)
AssignmentType.java: Stores a category of assignment, such as Homework or Exam, and its weight

### model/GradeStrategy
GradeStrategy.java: Interface for a way of calculating a grade from a course's assignments and a student's scores
TypeWeightStrategy.java: Averages each assignment type, then combines the types using their weights
AssignmentWeightStrategy.java: Combines the top-level assignments using each one's own course weight

### services
CourseManager.java / CourseManagerImpl.java: Creates and deletes courses, loads a professor's courses, and opens a course into a full Course object
AssignmentManager.java / AssignmentManagerImpl.java: Creates, edits, drops, and deletes assignments and types, checks them against the course's weighting mode, and copies a template course's setup into a new course
RosterManager.java / RosterManagerImpl.java: Imports a roster CSV and saves professor notes
GradeManager.java / GradeManagerImpl.java: Imports a scores CSV and checks every row against the opened course
GradebookManager.java / GradebookManagerImpl.java: Builds the gradebook rows for an opened course
LoginManager.java / LoginManagerImpl.java: Checks a username and password and returns the Professor
ImportResult.java: Stores the number of rows saved and the errors and warnings from an import
RosterPreview.java: Stores the results of validating and comparing an imported roster CSV against the course's existing roster

### database
DatabaseConnection.java: Opens the shared SQLite connection and creates the data folder if needed
SchemaInitializer.java: Creates the tables on first run and adds the demo professor
CourseDAO.java, AssignmentDAO.java, StudentDAO.java, ScoreDAO.java, GradingScaleDAO.java, ProfessorDAO.java: Interfaces for reading and writing each table
database/impl/*DAOImpl.java: The SQL for each DAO interface

### csv
CSVReader.java: Reads a CSV file into rows
CSVValidator.java: Finds header columns, reads values by column name, and skips blank rows
CSVWriter.java: Writes the gradebook to a CSV file

### ui
LoginFrame.java: The login window
DashboardFrame.java: The list of the professor's classes, with buttons to open, add (from scratch or from a template), and delete a class
CourseDetailFrame.java: One class's page, with the Roster and Gradebook tabs and the import buttons
AssignmentSetupFrame.java: Adds and edits assignment types, assignments, continual groups, and their child assignments
GradebookPanel.java: Shows every student's scores, total, and letter grade, plus the class average, median, and grade distribution chart, and exports the gradebook to CSV

### src/data (demo files)
roster.csv: 15 students
scores.csv: Homework 1-3 and a Midterm for each student
scores_with_final_quiz.csv: Homework 1-3, Quiz 1-3, a Final Quiz, and a Midterm for each student

### src/data/roster_score_import_test (demo files for reconciliation)

## Notes
1. The system is built for a single professor. The database starts with one demo account
   (username: username, password: password)
2. All data is saved in a SQLite database at data/grading.db, which is created on the first run.
   Classes, rosters, notes, assignments, and scores are still there after the app is closed and reopened.
   Deleting data/grading.db resets the app to the demo account with no classes
3. The code is split into layers: the UI calls the managers, the managers call the DAOs, and only the
   DAOs contain SQL. The model classes have no database code
4. Opening a class builds a full Course object (its enrollments, types, assignments, and grading scale).
   The roster, gradebook, score import, and copy class all read from that object
5. Assignments use the Composite pattern. A ContinualAssignment is an Assignment that holds other
   Assignments, so a group of weekly quizzes is graded, displayed, imported, and copied the same way
   as a single assignment
6. Grading uses the Strategy pattern. Each Course holds a GradeStrategy chosen by its weighting mode, and
   Course.calculateGrade() passes the work to it:
   - By assignment type: each type has a weight (Homework 30%), and assignments split their type's weight
   - By assignment: each top-level assignment has its own course weight (Midterm 40%)
7. Weights inside a type or group are relative: three homeworks at 100 each split their type's weight evenly
8. Grades are not stored. They are calculated from the saved scores each time the gradebook is shown,
   so they always match the current scores and weights
9. A missing score counts as 0. Dropped assignments are left out of the grade. A score above the
   maximum is kept as bonus and reported as a warning
10. Scores CSV assignment names must match the assignments in Assignment setup (case does not matter).
    If the file has an assignment_type column, it must match the assignment's type
11. Every row of an import is checked, and the result shows how many rows were saved along with each error
    and warning and its line number. Importing scores again overwrites the old scores
12. A new class can copy its assignment types and assignments from an existing class. The new class uses
    the same weighting mode as the class it copies from
13. Professor notes belong to a student's enrollment, so the same student can have different notes in
    different classes

## CSV formats
Roster: student_id is required, student_name and email are optional
    student_name,student_id,email
    John Smith,10001,john.smith@example.com

Scores: student_id, assignment_name, and score are required, student_name and assignment_type are optional
    student_id,student_name,assignment_name,assignment_type,score
    10001,John Smith,Homework 1,Homework,96

## How to compile and run
1. Navigate to the project directory that contains the src and lib folders
2. Run the following command:
   javac -d out $(find src -name "*.java")
   java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" Main
3. Log in with username: username and password: password
4. To try the demo data: Add class, set up the assignments in Assignment setup, then use
   Import roster CSV with src/data/roster.csv and Import scores CSV with src/data/scores_with_final_quiz.csv