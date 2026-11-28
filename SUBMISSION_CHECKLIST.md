# Submission checklist

## Before running
- [ ] Install a supported JDK (11 or 17), sbt, and Spark-compatible environment.
- [ ] Run each command from the repository root.
- [ ] Keep the CSV files below 10 MB.
- [ ] Add your official student name and roll number to your own submission cover page; do not guess or hard-code personal details.

## Assignment 1 — RDDs
- [ ] Run `sbt "runMain assignment1.StudentRDDAnalysis"`.
- [ ] Capture all-record and marks-above-75 output.
- [ ] Capture department counts, overall average (80.88 for the supplied data), department averages, and highest-mark student.
- [ ] Verify that the implementation creates a Scala Student collection and uses `sc.parallelize()` to form the RDD.
- [ ] Capture the RDD lineage and Spark UI DAG / Jobs / Stages views.
- [ ] Be ready to explain lazy transformations, actions, partitions, tasks, executors, and shuffle.

## Assignment 2 — DataFrames
- [ ] Run `sbt "runMain assignment2.SalesDataFrameAnalysis"`.
- [ ] Capture schema, invalid rows, transaction revenue, category revenue, top five products, location revenue, and >₹10,000 transactions.
- [ ] Follow `assignment-2-dataframes/EVIDENCE_CAPTURE_GUIDE.md` and include genuine screenshots of all analytical operations.
- [ ] Capture the RDD/DataFrame category-revenue comparison.
- [ ] Capture the extended DataFrame query plan and Spark UI DAG / SQL views.

## Assignment 3 — MLlib
- [ ] Run `sbt "runMain assignment3.DiabetesMLPipeline"`.
- [ ] Capture data-quality checks and training/test counts.
- [ ] Capture the real metrics table for Logistic Regression, Decision Tree, and Random Forest.
- [ ] Capture the best-model selection and new-row predictions.
- [ ] Explain why zero values are treated as missing in selected features and why imputation/scaling are fitted on training data only.
- [ ] State clearly that this historical educational dataset and model are not for medical diagnosis.

## Final Google Form
- [ ] Add the GitHub repository URL.
- [ ] Upload the latest three assignment ZIPs from the newest successful GitHub Actions bundle to Google Drive (replace older ZIPs after code changes).
- [ ] Provide each dataset source URL where requested.
- [ ] Upload each dataset separately to Google Drive with sharing enabled for the evaluator.
- [ ] Verify all six Drive share links in a private/incognito browser before submitting.
- [ ] Keep the public GitHub repository accessible to the evaluator.
