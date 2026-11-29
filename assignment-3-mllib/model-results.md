# Assignment 3 — Measured MLlib results

These values are captured from the successful GitHub Actions execution of the committed Scala/Spark application.

## Reproducibility setup

- Dataset: Pima Indians Diabetes public CSV mirror in `data/diabetes.csv`
- Source rows: 768
- Features: 8 numeric columns
- Target: `Outcome` (0 or 1)
- Train/test split: 80% / 20%, using seed 42
- Actual split sizes: 645 training rows and 123 test rows
- Missing-value handling: zero marker values in Glucose, BloodPressure, SkinThickness, Insulin and BMI are converted to NaN; null values in numeric input features are also converted to NaN. Median imputation is fitted as part of the pipeline on the training data.

## Test-set model comparison

Positive class: `Outcome = 1`.

| Model | Accuracy | Precision | Recall | F1-score |
|---|---:|---:|---:|---:|
| Logistic Regression | 0.7805 | 0.7273 | 0.5714 | **0.6400** |
| Decision Tree | 0.7317 | 0.6098 | 0.5952 | 0.6024 |
| Random Forest | 0.7317 | 0.6216 | 0.5476 | 0.5823 |

**Selected model:** Logistic Regression, because it achieved the highest F1-score on this fixed test split.

## Example new-record predictions

These are predictions for two illustrative feature rows created for the assignment, not real patients.

| Pregnancies | Glucose | BMI | Age | Predicted class | Probability for class 0 | Probability for class 1 |
|---:|---:|---:|---:|---:|---:|---:|
| 1 | 120 | 25.0 | 28 | 0 | 0.8849 | 0.1151 |
| 6 | 165 | 36.0 | 45 | 1 | 0.1771 | 0.8229 |

## Run validation

The GitHub Actions run compiled the project and ran all three applications successfully on Java 17:

https://github.com/KOPPUNEERAJ/BDA-Assignments-2026/actions/runs/46186474174

The reported model results are from this actual run, not estimates.

## Interpretation and limitations

These figures belong to one fixed random train/test split on a small historical educational dataset. They should not be interpreted as clinical performance guarantees. The model is a classroom programming demonstration and is not a diagnostic or treatment tool. For a rigorous study, use externally validated, representative data, repeated or cross-validation estimates, calibration analysis, and clinical review.
