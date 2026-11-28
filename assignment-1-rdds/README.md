# Assignment 1 — Scala Programming and Distributed Data Processing Using RDDs

**Title:** Student Academic Performance Analysis Using Apache Spark RDDs

## Scenario and implementation

A university has student records distributed across departments. This application demonstrates how to represent each record with a Scala `Student` case class and process the records as an Apache Spark RDD.

### Dataset

`data/students.csv` is a small synthetic teaching dataset with 24 records and the required fields:

| Field | Meaning |
|---|---|
| StudentID | Unique student identifier |
| Name | Student name |
| Department | Academic department |
| Semester | Current semester |
| Marks | Marks obtained |

The records are fictional and are included only to make the analysis reproducible. No actual student information is used.

## Run

From the repository root:

~~~bash
sbt "runMain assignment1.StudentRDDAnalysis"
~~~

Optional input path:

~~~bash
sbt "runMain assignment1.StudentRDDAnalysis assignment-1-rdds/data/students.csv"
~~~

## Requirements mapped to code

1. **Entity class:** `Student` contains Student ID, name, department, semester, and marks.
2. **RDD creation:** The small coursework CSV is parsed into a Scala `Seq[Student]`, then converted into an RDD with `sc.parallelize(studentCollection, partitionCount)`. The README explains that large production files should use `sc.textFile` directly to avoid loading all records onto the driver.
3. **RDD operations:** `collect` displays records; `filter` selects marks above 75; `map + reduceByKey` counts department membership; `reduce` calculates the overall class average; `reduceByKey` calculates department averages; `reduce` finds the top student.
4. **Transformations vs actions:** examples and explanation printed by the application.
5. **Lazy evaluation:** RDD transformations are declared before the action `collect()` or `count()` triggers execution.
6. **DAG:** `toDebugString` prints lineage. The Spark UI DAG Visualization displays the executed job/stage graph.
7. **Cluster distribution:** output and README explain partitions, tasks, executors, and shuffle boundaries.

## DAG / Spark UI evidence

The Spark UI exists while the application is running. Open `http://localhost:4040` and capture:

- Jobs tab: job created by an action.
- Stages tab: stage and task breakdown.
- DAG Visualization: dependency graph and shuffle boundary.

`toDebugString` is RDD lineage text; it is not itself a screenshot of the Spark UI DAG.

## Expected behavior

The program prints all 24 synthetic records, students with marks strictly greater than 75, department counts and averages, the highest-scoring student, partition count, lineage, and a concise explanation of transformations/actions. Exact outputs can be reproduced by running the program.
