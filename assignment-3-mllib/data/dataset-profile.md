# Diabetes dataset profile

Source file: `diabetes.csv`  
Direct source: https://raw.githubusercontent.com/plotly/datasets/master/diabetes.csv  
Repository mirror: https://github.com/plotly/datasets/blob/master/diabetes.csv

| Check | Result |
|---|---:|
| Data rows | 768 |
| Input features | 8 |
| Target column | Outcome |
| Outcome = 0 | 500 |
| Outcome = 1 | 268 |
| File size | 23,873 bytes |
| Invalid negative feature rows | 0 |

## Zero-valued markers in clinical measurements

| Feature | Number of zero values |
|---|---:|
| Glucose | 5 |
| BloodPressure | 35 |
| SkinThickness | 227 |
| Insulin | 374 |
| BMI | 11 |

For this project, zero is treated as a missing-value marker only for the five listed clinical measurement columns. A value of zero in Pregnancies is valid and is retained. These values are converted to NaN and imputed using medians fitted on the training subset.

This profile is a count of source CSV values, not a model result. Model accuracy, precision, recall, and F1 are produced by running the Spark MLlib program and are deliberately not filled in with unmeasured estimates.
