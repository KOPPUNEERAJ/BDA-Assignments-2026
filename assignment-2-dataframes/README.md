# Assignment 2 — DataFrame Operations and Spark Architecture

**Title:** Sales Data Processing and Business Intelligence Using Spark DataFrames

## Dataset

`data/sales_transactions.csv` contains 39 small, synthetic transaction rows and the required seven fields: transaction ID, product name, category, store location, quantity sold, unit price, and transaction date.

Three intentionally malformed examples are included to demonstrate data quality validation: a zero quantity, a negative unit price, and an invalid date. They are reported and excluded before revenue calculations. The dataset is fictional and contains no real customer or business information.

## Run

From the repository root:

~~~bash
sbt "runMain assignment2.SalesDataFrameAnalysis"
~~~

Optional input path:

~~~bash
sbt "runMain assignment2.SalesDataFrameAnalysis assignment-2-dataframes/data/sales_transactions.csv"
~~~

## Operations mapped to the assignment

- Load the CSV into a Spark DataFrame and print its schema, structure, and row count.
- Cast numeric/date columns and detect missing, malformed, zero-quantity, and non-positive-price records.
- Calculate transaction revenue as `QuantitySold * UnitPrice`.
- Aggregate category revenue and location revenue.
- Rank the five best-selling products by total units sold (revenue is also shown).
- Filter transactions with revenue greater than ₹10,000.
- Demonstrate groupBy, aggregation, orderBy, and filter.
- Compare category revenue from an RDD reduceByKey implementation and a DataFrame groupBy implementation.
- Print extended query plans using `explain("extended")`.
- Explain lazy evaluation in the console output.

## RDD and DataFrame comparison

| RDD | DataFrame |
|---|---|
| Distributed collection of JVM objects/rows | Distributed data organized into named columns with schema |
| Transformations such as map/filter/reduceByKey | Declarative operations such as select/filter/groupBy/agg |
| Programmer specifies low-level transformations | Catalyst can optimize the logical plan |
| Less schema-aware; more manual parsing and typing | Schema and SQL expressions make analytics concise |
| Useful for low-level transformations | Usually preferred for structured data analytics |

## Spark architecture and DAG evidence

While the application runs, open `http://localhost:4040`:

- SQL tab: inspect the query execution plan.
- Jobs and Stages: see jobs triggered by actions.
- DAG Visualization: inspect stage dependencies and shuffle operations.

Capture your own screenshots during execution; screenshots are intentionally not fabricated or committed as if the program had already run.

## Required screenshot evidence

See [EVIDENCE_CAPTURE_GUIDE.md](EVIDENCE_CAPTURE_GUIDE.md) for a screenshot checklist. Capture genuine output from the running application, including the schema, data cleaning, revenue tables, top products, high-value transactions, RDD/DataFrame comparison, and extended query plan. The workflow also preserves the application's actual console output as an execution log, but the log does not replace screenshots requested by the instructor.

## Keeping Spark UI open for screenshots

Set `SPARK_UI_HOLD_SECONDS=120` before running the application to keep the Spark UI available for two minutes after the calculations finish. On Windows PowerShell, run `$env:SPARK_UI_HOLD_SECONDS="120"` first. See [EVIDENCE_CAPTURE_GUIDE.md](EVIDENCE_CAPTURE_GUIDE.md) for the complete screenshot checklist. The setting is optional and defaults to zero, so CI runs are not delayed.
