Design Documentation


Class Structure:

The Grading System is a Java Swing application that uses a SQLite database, built for
a single professor to manage classes, rosters, assignments, scores, and grades. The
code is split into four parts, which are the screens, the managers, the DAOs (the 
classes that read and write the database), and the model classes. The screens call
the managers, the managers call the DAOs, and only the DAOs contain SQL. The model
classes hold the course data and the grading logic, such as calculating a grade or
turning a percentage into a letter, and have no database code.

Course is the class that connects most of the model, since almost everything else
belongs to a course. A Course holds its Semester, a list of Enrollments, a list of 
AssignmentTypes, a list of Assignments, a GradingScale, and a GradeStrategy. 
Semester is a small class that stores the term and year together, since they are 
always used and shown as a pair. The Professor class stores the professor who 
logged in and holds the list of courses that professor owns.

Each Enrollment connects one Student to one Course and holds that student's notes,
scores, and active status for the course. Notes and scores are stored in the Enrollment
instead of the Student because they are about a student in one specific class, so the
same student can have different notes and scores in different classes. An inactive
enrollment means the student has been removed from the current roster, but their
enrollment and historical grades are preserved.

Assignments are built on the Assignment interface and the abstract AbstractAssignment
class, which stores the name, type, weights, and dropped status that every assignment
has. DiscreteAssignment is a single graded assignment with a maximum number of 
points, and ContinualAssignment is a group of assignments, such as weekly quizzes, 
that holds its own list of assignments. Each assignment belongs to an AssignmentType 
such as Homework or Exam, which stores the type's weight.

GradingScale turns a percentage into a letter grade using a list of GradeBoundary 
cutoffs, and BU's scale is used by default. StudentGrade stores one row of the
gradebook (a student, their points, their percentage, their letter grade, and
whether they are active in the course) and is created again each time the
gradebook is shown. ImportResult stores what happened during a CSV import:
how many rows were saved or skipped, and every error and warning with its line number.
RosterPreview stores the results of comparing an imported roster against the
existing course roster. It separates students into added, retained, reactivated,
and deactivated groups and also stores any validation errors. This allows the
professor to review the roster changes before they are applied.

The managers (CourseManager, AssignmentManager, RosterManager, GradeManager, 
GradebookManager, and LoginManager) check that input is valid before anything is
saved, handle actions that need more than one DAO, and turn database errors into 
messages the screens can show. The most important method is 
CourseManager.openCourse(), which loads a course's students, notes, scores, 
assignment types, assignments, and grading scale from five DAOs and returns one 
complete Course object. Each DAO interface has one class that contains the SQL for 
its table, and Main creates the DAOs and managers and connects them before opening 
the login window


Design Patterns:

Assignments use the Composite pattern. A ContinualAssignment is an Assignment that 
also holds a list of Assignments, so a group can contain single assignments or other 
groups. A DiscreteAssignment works out its score from its points, and a 
ContinualAssignment works out its score as the weighted average of the assignments 
inside it. Because both share the same interface, the grading code, the gradebook 
columns, the score import, and the copy class feature can all treat a group the same 
way as a single assignment, and just go through the assignments inside the group when 
they need to.

Grading uses the Strategy pattern. GradeStrategy is an interface with one method, 
calculate(), and it has two classes that implement it. TypeWeightStrategy averages 
the assignments in each type and then combines the types by their weights (for 
example Homework 30%, Quiz 20%, Exam 50%). AssignmentWeightStrategy combines the top-
level assignments by each one's own weight in the course (for example Final Quiz 30%, 
Midterm 40%). Each Course picks its strategy once, when it is created, based on its 
weighting mode, and Course.calculateGrade() hands the calculation to that strategy.

This follows the same idea as the duck example from class, so a Course has a grading 
strategy the same way a Duck has a FlyBehavior, and it lets that strategy do the work 
instead of deciding how to grade on its own. The rest of the program only calls 
course.calculateGrade() and never needs to know which weighting mode a class uses.


Objects and the GUI:

Each screen works with the model objects instead of reading from the database itself. 
LoginFrame sends the username and password to LoginManager, which returns a Professor 
object. DashboardFrame keeps that Professor, loads its courses with 
courseManager.loadCourses(professor), and fills the class list and the template 
dropdown from professor.getCourses().

When a class is opened, CourseManager.openCourse() builds the full Course object,
including all enrollments, both active and inactive. CourseDetailFrame fills the
Roster tab using only active enrollments, showing each student's information and notes.
The gradebook includes all enrollments so historical grades remain visible.
Inactive students appear grayed out to distinguish them from currently enrolled students.
Each time the gradebook refreshes, GradebookPanel opens the course once, creates a column
for every assignment (including the assignments inside each group), and gives the same
Course to GradebookManager. GradebookManager calls course.calculateGrade() for each
student and returns the StudentGrade rows. The class average, median, and grade distribution
chart are calculated using only active students with grades, so students who have been
removed from the roster do not affect the class statistics.

Importing a roster or scores file goes through RosterManager or GradeManager, which 
check every row and return an ImportResult. The screen displays a summary of saved rows,
skipped rows, errors, and warnings, including line numbers for errors and warnings.
The score import checks each row against the opened Course: it looks up the assignment
by name and verifies that the student has an active enrollment in the course. Rows belonging to
students who are not on the active roster are skipped rather than treated as errors.
This allows valid scores for active students to be imported without being blocked by rows for
inactive or unrecognized students. The import still validates the remaining rows before saving, preventing
a partially imported set of scores when validation errors are found.
Creating a class from a template opens the template as a Course and gives it to 
AssignmentManager.copyAssignmentsFrom(), which copies its assignment types and 
assignments, including groups and the assignments inside them. When a roster is imported,
the system compares it with the existing enrollments. New students are added, existing
active students are retained, previously inactive students are reactivated, and students
missing from the imported roster are deactivated rather than deleted. This preserves their
historical scores while keeping the active roster accurate. New score imports only accept
students with active enrollments.

The objects are copies of what is in the database at the moment they are loaded. A 
change, such as an import, a new assignment, or an edited note, is saved through a 
manager and its DAO, and then the screen opens the course again to show the new data. 
Because the database is the only place data is changed, the screens can never show 
data that is different from what is saved.


Scalability:

There is no set limit on the number of classes, students, assignment types, or 
assignments. Rosters and scores are imported from CSV files of any length.
Rosters and scores can be imported from CSV files of varying lengths.
Each row is validated, and errors and warnings identify the specific lines that
need attention. The score import validates the entire file before saving,
preventing a partially imported set of scores when validation errors are found.
Importing scores again replaces the old scores, so the professor can import a
corrected file at any point in the semester.

A continual group can hold any number of assignments, and because a group is itself 
an Assignment, the model and database also allow groups inside other groups. The 
grading code, the gradebook, and the import all go through every level of groups, so 
more complicated setups need no extra code.

Grades are never saved. They are calculated from the saved scores and weights every 
time the gradebook is shown, so adding a student, adding an assignment, dropping an 
assignment, or fixing a score changes every grade right away. Missing scores count as 
0, dropped assignments are left out, and scores above the maximum are kept as bonus 
points

All data is saved in a SQLite database file that is created automatically the first 
time the program runs, so everything entered is still there after the program is 
closed and reopened. Each course is saved with the id of the professor who created 
it, and courses are loaded for one professor at a time, so the data is already kept 
separate for each professor.


Extendibility:

A new way of grading can be added by writing a new class that implements 
GradeStrategy and picking it in the Course constructor. Nothing else has to change: 
the gradebook gets every grade through course.calculateGrade(), so the table, chart, 
and export all work with the new strategy automatically. A new kind of assignment 
can extend AbstractAssignment and work out its own score, and the grading code 
and screens will handle it through the Assignment interface. Since the model and 
database already allow groups inside groups, the only thing needed to offer that 
in the program is a button to add a group inside a group.

The screens only use the manager interfaces, and the managers only use the DAO 
interfaces. The database could be replaced, for example with a database on a server, 
by writing new DAO classes without changing the model classes, the managers, or the 
screens. In the same way, a different interface such as a website could use the same 
managers.


Benefits:

The classes match how a professor thinks about a class: a professor has courses, a 
course has students, assignments, and a grading scale, and each student's work in a 
course is kept in one Enrollment. This makes the code easy to follow and makes it 
clear where any new feature should go.

Because of the Composite pattern, groups of assignments do not need any special code. 
Because of the Strategy pattern, two very different ways of grading are used through 
the same method call, and a third could be added without changing any screens. The 
same scores file can give a different gradebook depending on which strategy a class 
uses, which is exactly what a professor choosing how to grade needs.

Keeping SQL in the DAOs and the input checks in the managers keeps the model classes 
small and easy to test, since a Course can be created and graded without a database. 
Calculating grades from the saved data instead of saving the grades themselves means 
the gradebook is never out of date, and checking every imported row means the 
professor always knows exactly what was saved and what needs to be fixed.
