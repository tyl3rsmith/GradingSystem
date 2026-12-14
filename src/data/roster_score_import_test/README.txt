Roster columns:
student_name,student_id,email

Score columns:
student_id,student_name,assignment_name,assignment_type,score

Test Sequence:
1. Import 01_roster_full.csv. Expected: all 15 students active (added/reactivated as appropriate).
2. Import 02_scores_full.csv. Expected: scores for all active students; Homework 2 score 103 is a bonus warning. The blank Homework 3 score for student 10002 tests blank-score handling.
3. Import 03_roster_remove_10009.csv. Expected: Matthew Thomas (10009) is deactivated; the other 14 remain active.
4. Check the gradebook. Expected: 10009 and historical scores remain visible, with the inactive row gray.
5. Import 04_score_for_removed_10009.csv. Expected: rejected because 10009 is inactive.
6. Import 05_roster_reactivate_10009.csv. Expected: 10009 is reactivated.
7. Import 06_score_after_reactivation.csv. Expected: score saves successfully.

IMPORTANT: Roster reconciliation treats each roster CSV as the complete roster snapshot. Use a test course/database. The score CSVs assume the course has assignments named Homework 1, Homework 2, Homework 3, and Midterm, with assignment types Homework and Exam.
