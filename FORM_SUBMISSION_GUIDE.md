# Google Form Submission Guide — BDA (23AID302)

This guide follows the exact fields visible on pages 2–4 of the Google Form. The source ZIPs and datasets are produced by the repository's GitHub Actions workflow.

Repository:
https://github.com/KOPPUNEERAJ/BDA-Assignments-2026

## Page 2 of 4 — Assignment 1: Scala Programming and Distributed Data Processing Using RDDs

| Google Form field | What to enter |
|---|---|
| Source Code Link (GitHub Preferred) | https://github.com/KOPPUNEERAJ/BDA-Assignments-2026/tree/main/assignment-1-rdds |
| Source Code ZIP File (Google Drive Link) | Upload `Assignment-1-RDDs-Source.zip` to Google Drive and paste its shareable link. |
| Assignment 1 - Dataset Link | Custom synthetic student dataset created for this assignment; no external original download URL. |
| Dataset Upload (Below 10 MB) | Upload `students.csv` from `assignment-1-rdds/data/` and paste its Google Drive shareable link. |

## Page 3 of 4 — Assignment 2: DataFrame Operations and Spark Architecture

| Google Form field | What to enter |
|---|---|
| Source Code ZIP File (Google Drive Link) | Upload `Assignment-2-DataFrames-Source.zip` to Google Drive and paste its shareable link. |
| Dataset Link | Custom synthetic sales dataset created for this assignment; no external original download URL. |
| Dataset Upload (Below 10 MB) | Upload `sales_transactions.csv` from `assignment-2-dataframes/data/` and paste its Google Drive shareable link. |

The screenshot for this page does not show a GitHub Source Code Link field, so none is listed here.

## Page 4 of 4 — Assignment 3: Machine Learning Pipeline Using Spark MLlib

| Google Form field | What to enter |
|---|---|
| Source Code Link (GitHub Preferred) | https://github.com/KOPPUNEERAJ/BDA-Assignments-2026/tree/main/assignment-3-mllib |
| Source Code ZIP File (Google Drive Link) | Upload `Assignment-3-MLlib-Source.zip` to Google Drive and paste its shareable link. |
| Dataset Link | https://raw.githubusercontent.com/plotly/datasets/master/diabetes.csv |
| Dataset Upload (Below 10 MB) | Upload `diabetes.csv` from `assignment-3-mllib/data/` and paste its Google Drive shareable link. |

## ZIP and dataset files

The Actions artifact named `BDA-Assignments-2026-Form-Submission-Bundle` contains:

- `Assignment-1-RDDs-Source.zip`
- `Assignment-2-DataFrames-Source.zip`
- `Assignment-3-MLlib-Source.zip`
- `BDA-Assignments-2026-Complete-Source.zip`
- `students.csv`
- `sales_transactions.csv`
- `diabetes.csv`

The ZIPs include the root sbt build configuration and their corresponding assignment folder(s), source code, README, and dataset.

## Before submitting

1. Upload the three assignment ZIPs and three CSVs to Google Drive.
2. For each uploaded file, set General access to **Anyone with the link — Viewer** if your institution permits this, or share with the faculty evaluator's account.
3. Open each link in a private/incognito browser to verify that the evaluator can access it.
4. The GitHub repository is currently private. Either change its visibility to Public or grant the evaluator access before submitting GitHub URLs.
5. The synthetic student and sales CSVs were generated for this coursework. Do not present them as externally published original datasets.
6. Add any name/roll-number details requested elsewhere in the form yourself.

## Execution verification

The applications were compiled and run successfully by GitHub Actions on Java 17. The recorded CI run is:
https://github.com/KOPPUNEERAJ/BDA-Assignments-2026/actions/runs/46178799398

Measured MLlib metrics are recorded in `assignment-3-mllib/model-results.md`.
