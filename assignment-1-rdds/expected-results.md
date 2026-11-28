# Assignment 1 — Dataset-derived expected results

These summary values are independently calculated from the committed synthetic CSV. The Scala RDD application is the executable implementation and should reproduce these values when run.

## Basic output

- Student records: **24**
- Students with marks strictly greater than 75: **16**
- Overall average marks: **80.88** (1,941 total marks across 24 students)
- Highest scorer: **S012 — Kiara (AI), 97 marks**

## Department statistics

| Department | Student count | Average marks |
|---|---:|---:|
| AI | 7 | 83.29 |
| CSE | 6 | 84.00 |
| ECE | 6 | 76.83 |
| IT | 5 | 78.60 |

## Students above 75 marks

S001, S003, S004, S006, S008, S009, S010, S012, S013, S014, S015, S017, S018, S020, S022, S023.

The Spark application additionally prints every student record, partition count, RDD lineage, and action/transformations explanation.
