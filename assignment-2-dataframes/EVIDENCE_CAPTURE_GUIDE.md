# Assignment 2 — Evidence capture checklist

The assignment asks for screenshots of the analytical operations. Capture them from the actual running Scala/Spark application, not from mock data or a recreated illustration.

## Run

From the repository root:

```bash
sbt "runMain assignment2.SalesDataFrameAnalysis"
```

Keep the application running while you capture the console output and Spark UI. The application opens Spark UI at:

```
http://localhost:4040
```

If the UI is not reachable, check that the application is still running and that port 4040 is not occupied by another Spark application.

## Screenshots to capture

1. **Schema and sample rows:** the DataFrame schema, raw row count, and sample transaction rows.
2. **Data cleaning:** the three intentionally malformed rows and the count of valid rows retained.
3. **Transaction revenue:** rows showing QuantitySold, UnitPrice, and TotalSalesAmount.
4. **Category and location analysis:** category revenue and location-wise revenue tables.
5. **Top products:** the five products ranked by total units sold.
6. **High-value transactions:** records where TotalSalesAmount exceeds ₹10,000.
7. **RDD vs DataFrame comparison:** the two category-revenue result sets.
8. **Query plan:** the output of explain("extended").
9. **Spark UI evidence (if required by your instructor):** SQL execution details, Jobs/Stages, and DAG Visualization.

Save the images with descriptive names such as `A2-01-schema.png`, `A2-02-data-cleaning.png`, and so on. Include them in the evidence folder or ZIP if the submission instructions permit.

## Expected checks

- 39 raw rows.
- 3 invalid rows excluded: T037 (zero quantity), T038 (negative unit price), and T039 (invalid date).
- 36 valid rows remain.
- Total valid sales revenue: ₹8,49,545.00.
- Top-five products are ranked by units sold, not by revenue.

The repository's GitHub Actions run also saves the application's actual console output as `Assignment-2-Execution-Log.txt` in the submission bundle. This log is useful supporting evidence, but it is not a screenshot.
