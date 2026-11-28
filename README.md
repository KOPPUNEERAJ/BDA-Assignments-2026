# Big Data Analytics — Apache Spark Assignments

Three separate, runnable Scala applications for the Big Data Analytics (23AID302) assignment brief.

## Repository layout

- `assignment-1-rdds/` — Student academic performance analysis using Spark RDDs.
- `assignment-2-dataframes/` — Retail sales analysis using Spark DataFrames.
- `assignment-3-mllib/` — Diabetes classification using Spark MLlib pipelines.
- `docs/` — RDD/DataFrame comparison, execution notes, and submission checklist.

## Software used

- Scala 2.12.18
- Apache Spark 3.5.6 (Spark Core, SQL, and MLlib)
- sbt 1.10.7
- Java 11 or 17 recommended

The project uses Spark 3.5.x with the Scala 2.12 build. Do not mix this with a Spark installation built for Scala 2.13.

## Run locally

From the repository root:

1. Install a JDK (11 or 17), sbt, and configure JAVA_HOME.
2. Open a terminal in this directory.
3. Run one application at a time:

~~~bash
sbt "runMain assignment1.StudentRDDAnalysis"
sbt "runMain assignment2.SalesDataFrameAnalysis"
sbt "runMain assignment3.DiabetesMLPipeline"
~~~

The applications use local[*] by default so that they can run on a laptop. To submit on a cluster, build the jar with `sbt package` and use `spark-submit` with the cluster's Spark installation.

## Assignment deliverables

### Assignment 1
The program parses the supplied small synthetic CSV into a Scala collection of `Student` objects, converts that collection to an RDD with `sc.parallelize()`, displays records, filters marks above 75, computes department counts, overall and department averages, finds the highest scorer, and demonstrates transformations, actions, lazy evaluation, lineage/DAG inspection, partitions, and cluster execution concepts.

### Assignment 2
The program loads a transaction CSV into a DataFrame, prints its schema, checks invalid values, derives transaction revenue, reports category and location summaries, lists the five best-selling products by units sold, filters transactions above ₹10,000, compares RDD and DataFrame aggregations, and prints the optimized/physical query plans.

### Assignment 3
The program uses the Pima Indians Diabetes dataset (768 records, 8 numeric input features and a binary Outcome target), treats documented zero-as-missing markers in selected clinical measurements as missing, imputes them with medians, assembles and scales features, trains Logistic Regression, Decision Tree, and Random Forest classifiers, compares accuracy/precision/recall/F1, selects the best model by F1, and predicts two example records.

## Verified execution

The GitHub Actions workflow compiles the Scala sources and runs all three applications on Java 17. The latest full run passed all three application steps:
[View latest successful build and execution](https://github.com/KOPPUNEERAJ/BDA-Assignments-2026/actions/runs/46186123366).

Measured Assignment 3 metrics and example predictions are recorded in [assignment-3-mllib/model-results.md](assignment-3-mllib/model-results.md).

## Important notes

- The student and sales CSVs are small **synthetic teaching datasets** created for these tasks; they are not real student or customer records.
- The diabetes file is a public mirror of the Pima Indians Diabetes Database. Dataset source and attribution are documented in the Assignment 3 README. This coursework model is for learning only and is **not a medical diagnostic tool**.
- The dataset files are below the form's 10 MB limit.
- No performance numbers or screenshots are fabricated. The latest submission bundle contains the real application execution logs. Run each application locally if you need screenshots of the live console or Spark UI; use the actual metrics printed by your run in the final report.
- Add your official name and roll number to the submission cover page before submitting.

## Screenshots to capture after running

1. Assignment 1: console output for all RDD operations; lineage output; Spark UI Jobs/Stages/DAG view (usually http://localhost:4040 while the app is running).
2. Assignment 2: schema and analytical result tables; RDD/DataFrame comparison; DataFrame explain plan; Spark UI SQL/DAG view.
3. Assignment 3: input/preprocessing counts; three-model evaluation table; selected model; predictions for new rows.

## License and data

The source code is provided for academic demonstration. Refer to the individual assignment README files for dataset-specific attribution and limitations.
