# RDD vs DataFrame — execution notes for the viva

## RDD

An RDD (Resilient Distributed Dataset) is Spark's fault-tolerant distributed collection abstraction. RDD transformations such as `map`, `filter`, and `reduceByKey` are lazy and build lineage. Actions such as `count`, `collect`, and `reduce` trigger execution. Spark schedules work over partitions and creates tasks; shuffles redistribute data between partitions and commonly introduce stage boundaries.

## DataFrame

A DataFrame represents distributed data with named columns and a schema. It supports structured operations such as `select`, `filter`, `groupBy`, and `agg`. Spark SQL's Catalyst optimizer analyzes and optimizes declarative queries before physical execution. The Assignment 2 application prints the extended plan so the parsed, analyzed, optimized, and physical plans can be inspected.

## Difference in this coursework

- Assignment 1 focuses on explicit RDD transformations and actions.
- Assignment 2 uses DataFrame expressions and grouped aggregations, then computes the same category revenue with an RDD to compare the approaches.
- Both abstractions execute across partitions. The main difference is the programming interface and the optimizations available to structured DataFrame/SQL queries.

## Explain the cluster flow

1. The driver creates the Spark application and builds the computation.
2. An action creates a job.
3. Spark divides the job into stages at shuffle boundaries.
4. Each stage is divided into tasks, generally one task per partition.
5. Executors run tasks and exchange shuffle data when needed.
6. Results are returned to the driver or written to storage.

## Evidence to capture

Use the Spark UI at `http://localhost:4040` while a program is running. Capture the Jobs, Stages, SQL, and DAG Visualization pages. The RDD `toDebugString` output is useful lineage evidence but is not a replacement for a Spark UI DAG screenshot.
