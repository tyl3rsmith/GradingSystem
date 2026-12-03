# Grading System: Requirements, Timeline, and Class Structure

## 1. Project Overview

The system is designed for a single professor who needs to manage classes, assignments, student rosters, and grades.

The primary goal is to support the complete grading workflow:

**Log in → Create Class → Define Assignments, Weights, and Grading Rubric → Add Students → Upload Scores → Validate & Reconcile → Calculate Grades**

The professor is the only user. Students do not have access to the system or their grades.

---

## 2. Requirements

### 2.1 High Priority: Core Workflow

#### Class Setup

- Professor logs into the system.
- Create a class with:
    - Class name
    - Semester
    - Year
    - Assignment Count
- A semester can contain multiple classes.
- Each class owns its roster, assignments, and grading scale.

*note class data can be reimported as a template in other semesters*

#### Roster Import

- Import students using a CSV file.
- Each student will have:
    - Name
    - Student ID (required)
    - Email

#### Assignments, Types, and Weights

- Create assignments, associate them with weights, define their max score.
- Alternatively, categorize assignments by assignment type and assign weights to each type.
- Assignment types must have their weights defined when they are first created.
- Provide default grading criteria that the professor can customize.
- Support different assignment types, such as:
    - Homework
    - Exams
    - Projects

#### Score Upload

Upload student scores using CSV files.

Potential format:

| Assignment Name | Assignment Type | Grade | Student ID | Student Name |
| --- | --- | --- | --- | --- |
| Homework 1 | Homework | 95 | U12345678 | Tyler Smith |
| Midterm | Exam | 88 | U12345678 | Tyler Smith |
- Student ID ****will be cross verified to make sure the student exists in the class first. If they don’t exist add them to the class.
- Support uploading scores individually or in batches.
- Validate uploaded scores before accepting them, any invalid ones will be flagged and prompted to fix immediately.
- Allow the professor to trigger grade calculation with a button.

#### Grade Calculation Rules

- Student percentages can exceed 100% when bonus points are added.
- Dropped assignments have their weight set to 0.
- Dropped assignments are excluded from grade calculations.
- Grade calculations must account for assignment weights.

#### Validation

Validation must protect the integrity of grade calculations.

- Assignment type weights must add up to 1 (100%).
- Flag an error when weights do not add up to 1.
- Gather maximum points for every assignment.
- Allow the professor to modify maximum points.
- Prevent score changes that would invalidate the calculation.
- Validate scores across assignments and students.
- Validate that uploaded student IDs belong to the class roster.
- Validate all relevant data before calculating grades.

#### Access and Permissions

- Only the professor can access the system.
- Students cannot access grades.
- No concurrent access is required.
- Only one professor uses the system.

#### End-of-Semester Reconciliation

- Import an updated student roster.
- Reconcile the updated roster against the existing class roster.
- Add new students from the updated roster.
- Ignore scores belonging to students who are no longer on the updated roster.
- Calculate final grades only for students on the updated roster.

---

### 2.2 Medium Priority: Reuse and Convenience

#### Reuse Across Semesters

- Access previous classes' assignment types and rubric weights.
- Reuse previous semester configurations.
- Allow the professor to edit reused weights.
- Provide a section to import previous assignment data.
- Support reusable class templates.

#### Bonus Points and Notes

- Allow the professor to add notes to student records.
- Notes can explain bonuses or special grading circumstances.
- Display notes alongside the corresponding student record.

#### Assignment Modes

- Support continual assignments.
- Support discrete assignments.
- Continual assignments may contain multiple smaller assignments weighed differently.

#### Views

- Browse classes.
- Browse students and their notes.
- Browse grades.
- Browse semesters.

---

### 2.3 Low Priority: Nice to Have

- Sort students by grade.
- Display grade distributions.
- Any other additional grade statistics like mean, median, max, min, etc.

---

## 3. Design Decisions

### 3.1 Score Upload:

Agree on a csv file format for uploading student scores

### 3.2 Dropped Assignments and Weight Validation

Determine how the weight-sum-to-1 rule should work when assignments are dropped.

Two possible approaches:

**Option A: Renormalize Remaining Weights**

- Set the dropped assignment's weight to 0.
- Redistribute or normalize the remaining weights.
- Ensure the remaining weights sum to 1.

**Option B: Preserve Original Weights**

- Set the dropped assignment's weight to 0.
- Keep all other weights unchanged.
- Validate the original grading configuration separately.
- Exclude the dropped assignment from the calculation.

### 3.3 Roster Reconciliation

The reconciliation process should follow these rules:

1. Import the updated roster.
2. Compare it against the existing roster.
3. Add new students.
4. Ignore scores associated with students no longer on the roster.
5. Calculate grades only for students on the updated roster.

---

## 4. Project Timeline

| Date | Phase | Deliverable |
| --- | --- | --- |
| Dec 4 – Dec 10 | Key coding dates | Core implementation |
| Dec 11 – Dec 13 | Testing, debugging, and polish | Tested and polished system |
| **Dec 12** | **Hard deadline** | **Testing and debugging completed** |
| **Dec 15, 3–5 PM** | **Presentation** | **Live demonstration and Q&A** |

### Presentation Format

**Total time: 20 minutes**

- 15 minutes: Live demonstration
- 5 minutes: Questions and answers

#### Presentation Requirements

- Prepare all necessary files.
- Demonstrate the system live.
- The professor walks through the scenarios she wants to run (A, B, C, and D).
- The design document is an important component of the design score.

---

## 5. Potential Class Structure

### 5.1 Core Classes

| Class | Responsibilities | Possible Attributes |
| --- | --- | --- |
| `Student` | Represents a student enrolled in a class. | Name, student ID, email, notes |
| `Class` | Represents an individual course offering. Owns its roster, assignments, and grading scale. | Name, semester, year, roster |
| `Roster` | Manages students enrolled in a class and supports roster reconciliation. | Collection of students |
| `Assignment` | Represents an assignment and its grading information. | Name, type, weight, max points, dropped flag |
| `Professor` | Represents the single system user and manages semesters. | Login information, semesters |
| `Template` | Stores reusable class configurations. | Assignment types, weights, grading criteria |
| `GradingScale` | Defines the grading thresholds and default grading criteria. | Grade boundaries |
| `Semester` | Contains classes and provides access to previous class configurations. | Semester name, year, classes |
| `AssignmentType` | Defines the supported assignment categories. | Homework, Exam, Project, etc. |

### 5.2 Supporting Classes

| Class | Responsibilities |
| --- | --- |
| `CSVImporter` | Parses uploaded CSV files and passes records to validation. |
| `Validator` | Validates weights, scores, maximum points, and roster membership. |
| `GradeCalculator` | Calculates student grades using the configured grading rules. |

### 5.3 Assignment Structure

The `Assignment` class may use the **Composite Design Pattern**.

- A discrete assignment represents a single assignment.
- A continual assignment can contain multiple smaller assignments.
- Both can be treated uniformly through a shared assignment interface.

Example:

```
Assignment
├── Homework 1
├── Homework 2
└── Homework 3

Continual Assignment
├── Weekly Assignment 1
├── Weekly Assignment 2
└── Weekly Assignment 3
```

---

## 6. Design Patterns

| Design Pattern | Potential Application | Purpose |
| --- | --- | --- |
| **Composite** | Assignments | Allows continual assignments to contain smaller assignments while treating both uniformly. |
| **Factory** | Class creation | Creates classes using templates, including default assignment types and weights. |
| **Strategy** | Grade calculation | Allows different grading strategies, such as assignment-based weighting, type-based weighting, and drop rules. |

---

## 7. Summary of System Workflow

### Phase 1: Class, Assignment, and Roster Init

1. Professor logs in.
2. Creates a class or uses a template class
3. Defines the semester and year.
4. Sets the assignment count if known or inferred from template class
5. Configures assignment types and weights.
6. Configures the grading scale.
7. Imports the student roster.

### Phase 2: Assignment + Grade Upload

1. Professor creates assignments.
2. Associates assignments with assignment types.
3. Defines maximum points.
4. Uploads student scores.
5. System validates uploaded data.
6. Professor resolves validation errors.

### Phase 3: End-of-Semester Reconciliation and Final Grades

1. Professor imports the updated roster.
2. System reconciles the new roster with the existing roster.
3. New students are added.
4. Students no longer on the roster are excluded.
5. Final scores are imported.
6. System validates the final data.
7. Professor triggers final grade calculation.

---

## 8. Implementation Priorities

### First: Core Functionality

1. Professor login
2. Class creation
3. Semester management
4. Student roster import
5. Assignment creation
6. Assignment type and weight configuration
7. CSV score upload
8. Input validation
9. Grade calculation
10. Dropped assignment handling

### Second: Reusability and Convenience

1. Class templates
2. Previous semester configuration reuse
3. Student notes
4. Continual and discrete assignment support
5. Roster reconciliation

### Third: Additional Nice to Haves

1. Grade sorting
2. Grade distribution
3. Additional statistics
