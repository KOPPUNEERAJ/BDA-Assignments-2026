# Assignment 2 — Dataset-derived expected results

These summary values are calculated from the committed synthetic CSV after applying the validation rules in the Scala program. The application itself prints every valid transaction's revenue and all requested analytic tables.

## Data quality

- Raw rows: **39**
- Valid rows retained: **36**
- Invalid rows rejected: **3**
- Rejected IDs: **T037** (quantity is zero), **T038** (unit price is negative), **T039** (date cannot be parsed).

## Revenue

Total revenue across valid transactions: **₹8,49,545.00**

### Revenue by category

| Category | Total revenue |
|---|---:|
| Electronics | ₹6,25,975.00 |
| Furniture | ₹1,93,300.00 |
| Stationery | ₹30,270.00 |

### Top five products by units sold

| Product | Units sold |
|---|---:|
| Pen Set | 197 |
| Notebook Pack | 118 |
| Mouse | 85 |
| Keyboard | 37 |
| Office Chair | 16 |

### Revenue by store location

| Location | Revenue |
|---|---:|
| Delhi | ₹2,75,975.00 |
| Bengaluru | ₹2,24,570.00 |
| Chennai | ₹1,76,200.00 |
| Mumbai | ₹1,72,800.00 |

The application also prints all transactions with revenue above ₹10,000, the RDD/DataFrame category comparison, and the extended DataFrame query plan.
