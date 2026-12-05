# CS 4472 Assignment 2: White-Box Testing

This report covers white-box testing of `bank.utils.FeesCalculator`. Expected fees come from the
Assignment 2 specification ("The business logic: fee requirements"), and each test maps to a
structure in the code.

| Operation | Method | Technique | JUnit class | Tests |
|---|---|---|---|---|
| Withdrawal | `calculateWithdrawalFee` | Slice on FinalUse(`fee`), statement coverage | `bank.utils.WithdrawalSliceTest` | TC-W01 to TC-W05 |
| Deposit | `calculateDepositInterest` | DU-paths of `interestPercentage` | `bank.utils.DepositDuPathTest` | TC-D01 to TC-D08 |
| Transfer | `calculateTransferFee` | Basis path testing | `bank.utils.TransferBasisPathTest` | TC-T01 to TC-T16 |
| Bonus | `BankTransfer.perform`, `BankWithdrawal.perform` | DU-paths | `bank.transactions.BankTransactionDataFlowTest` | TC-B01, TC-B02 |

## 1. Process, assumptions and analysis

### 1.1 Withdrawal: slice-based testing

#### Process

1. **Set the criterion** FinalUse(`fee`), the statement `return fee` at line 30. The slice is
   S(fee, 30).
2. **Work backwards** from line 30, adding every statement that the value of `fee` depends on
   through data. Then add the decisions that control those statements, and the definitions those
   decisions use, until nothing new is added.
3. **Choose tests** until every executable statement in the slice has run at least once.
4. **Take the expected fee** from the specification rule that each test's inputs satisfy.

#### Assumptions

- **WA1 - Code under test.** The analysis uses `src/main/java/bank/utils/FeesCalculator.java` as provided in the
  course repository (commit `a617ec3`). All line numbers refer to that file. The provided method has no rounding call to ignore.
- **WA2 - Declaration.** Line 8 (`double feePercentage;`) assigns no value, so it is not a slice
  element. It would only be kept to make the slice compile.
- **WA3 - Parameters.** Line 6 is the method entry, where the four parameters are defined.
- **WA4 - Compound decision.** Line 12 is one statement. Statement coverage needs both of its
  outcomes, because they lead to lines 13 and 15, but not every combination of its two conditions.
  One weekend day (Saturday) is enough.
- **WA5 - Day of week.** `dayOfWeek` uses the `java.util.Calendar` constants.
- **WA6 - Specification gap.** The specification gives no fee for a non-student whose balance is
  exactly $10,000. We do not test that value; TC-W05 uses $20,000.
- **WA7 - Inputs and oracle.** Inputs are valid and away from the thresholds. The expected fee is
  the amount times the specified rate, compared with a tolerance of 1e-9.

#### Slice S(fee, 30)

| Line | Statement | Why it is in the slice |
|---|---|---|
| 30 | `return fee` | The slicing criterion |
| 28 | `double fee = amount * feePercentage` | Defines `fee`, used at 30 |
| 13 | `feePercentage = 0.0` | Definition of `feePercentage` that reaches 28 |
| 15 | `feePercentage = 0.001` | Definition of `feePercentage` that reaches 28 |
| 19 | `feePercentage = 0.002` | Definition of `feePercentage` that reaches 28 |
| 21 | `feePercentage = 0.001` | Definition of `feePercentage` that reaches 28 |
| 23 | `feePercentage = 0.0` | Definition of `feePercentage` that reaches 28 |
| 12 | `if (dayOfWeek is SATURDAY or SUNDAY)` | Controls 13 and 15 |
| 18 | `if (accountBalance < 1000.00)` | Controls 19 and 20 |
| 20 | `else if (accountBalance < 10000.00)` | Controls 21 and 23 |
| 10 | `if (student)` | Controls 12 and 18 |
| 6 | Method entry | Defines `amount` (used at 28), `student` (10), `dayOfWeek` (12) and `accountBalance` (18, 20) |

S(fee, 30) = {6, 10, 12, 13, 15, 18, 19, 20, 21, 23, 28, 30}. This is every executable statement in
the method, because the method computes only `fee`.

The five definitions of `feePercentage` are on mutually exclusive branches. One test can execute
only one of them, so at least five tests are needed, and the five in section 2.1 cover the whole slice.

### 1.2 Deposit: DU-path testing

#### Process

1. **Find the definitions** of `interestPercentage`: every statement that assigns it a value.
2. **Find its uses.** The only one is the computation use (c-use) at line 70,
   `double interest = amount * interestPercentage`.
3. **List the paths from each definition to the use** and check that each is definition-clear.
4. **Find the execution path** that reaches each definition. A DU-path starts at its definition,
   so the decisions before it are not part of the DU-path, but a test must satisfy them to reach it.
5. **Pick one test case per DU-path.** It executes every statement on that DU-path. The expected
   fee comes from the specification rule that the inputs satisfy.

#### Assumptions

- **DA1 - Code under test.** The analysis uses `src/main/java/bank/utils/FeesCalculator.java` as provided in the
  course repository (commit `a617ec3`). Following the assignment's note, the use is the statement in
  the provided code, which has no rounding call.
- **DA2 - Declaration.** Line 35 (`double interestPercentage;`) assigns no value, so it is not a
  definition. It is merged into the entry node 33.
- **DA3 - Terminology.** The method returns "interest", but the specification calls the same
  amount a fee. We compare the return value with the specified fee.
- **DA4 - Inputs and oracle.** Inputs are valid and away from the thresholds. The expected fee is
  the amount times the specified rate, compared with a tolerance of 1e-9.

#### DU-paths for `interestPercentage`

| DU-path | Definition | Use | Node sequence | Definition-clear | Execution path that covers it |
|---|---|---|---|---|---|
| DU1 | 42 | 70 (c-use) | 42-70 | Yes | 33-37-39-41-42-70-72 |
| DU2 | 44 | 70 (c-use) | 44-70 | Yes | 33-37-39-41-44-70-72 |
| DU3 | 48 | 70 (c-use) | 48-70 | Yes | 33-37-39-47-48-70-72 |
| DU4 | 50 | 70 (c-use) | 50-70 | Yes | 33-37-39-47-50-70-72 |
| DU5 | 56 | 70 (c-use) | 56-70 | Yes | 33-37-54-55-56-70-72 |
| DU6 | 58 | 70 (c-use) | 58-70 | Yes | 33-37-54-55-58-70-72 |
| DU7 | 62 | 70 (c-use) | 62-70 | Yes | 33-37-54-61-62-70-72 |
| DU8 | 64 | 70 (c-use) | 64-70 | Yes | 33-37-54-61-64-70-72 |

The eight definitions are on mutually exclusive branches, and control goes straight from each one
to line 70. No path can therefore redefine the variable before its use, and all eight DU-paths
are definition-clear.

### 1.3 Transfer: basis path testing

#### Process

1. **Build the control-flow graph** from the code as it is, one node per executable statement,
   named by its source line number.
2. **Compute the cyclomatic complexity** V(G) in three independent ways to fix the number of basis
   paths we need (16).
3. **Derive a basis set** of 16 linearly independent paths with McCabe's baseline method, and check
   that each path adds a new edge and that the set covers every edge.
4. **Write down the input conditions** that force execution down each path.
5. **Map each path to the specification rule** whose conditions it satisfies. That rule, not the
   code, gives the expected fee.
6. **Pick one test case per path** from its conditions, compute the expected fee from the
   specification, and run it as a JUnit test against `calculateTransferFee`.

#### Assumptions

- **TA1 - Code under test.** The CFG is drawn from `src/main/java/bank/utils/FeesCalculator.java`
  as provided in the course repository (commit `a617ec3`); all line numbers refer to that file.
- **TA2 - Node granularity.** One node per executable statement. Line 77 (`double feePercentage;`)
  declares but does not assign, so it is merged into the entry node 75. Comments, blank lines and
  braces are not nodes. Lines 142 and 144 are kept as separate nodes; merging them would remove one
  node and one edge and leave V(G) unchanged.
- **TA3 - Simple predicates.** Every decision tests a single condition (no `&&` or `||`), so no
  decision has to be split into several nodes before counting.
- **TA4 - Feasibility.** The four parameters are independent inputs with no validation in the
  method, so every combination of decision outcomes, and therefore every basis path, is feasible.
- **TA5 - Valid inputs only.** Test inputs are valid values (amount > 0, balances ≥ 0). The method
  has no branches for invalid input, so such values would add no new path.
- **TA6 - Values away from boundaries.** Basis path testing exercises paths, not boundaries. Each
  test value is chosen well inside its condition (e.g. 50 for "amount < 100") so that a test
  exposes faults on its path, not threshold faults; the thresholds were the subject of
  Assignment 1.
- **TA7 - Oracle.** The expected fee is `amount × rate`, where the rate comes from the Assignment 2
  specification, converted from a percentage to a fraction (0.1% = 0.001). Fees are compared with
  a tolerance of 1e-9 to allow for floating-point rounding.

#### Control-flow graph

Each node is named by its line number in `src/main/java/bank/utils/FeesCalculator.java`.
Comments, blank lines and closing braces are not nodes. Line 77 (`double feePercentage;`) only
declares a variable, so it is part of the entry node 75. `fp` stands for `feePercentage`.
`T` and `F` mark the true and false edges of each decision.
A zoomable copy of the same graph is in [transfer-cfg.svg](transfer-cfg.svg).

```mermaid
flowchart TD
    n75(["75: entry (amount, fromAccountBalance, toAccountBalance, student)"])
    n79{"79: student"}
    n80{"80: amount #60; 100"}
    n81{"81: fromAccountBalance #60; 1000"}
    n82{"82: toAccountBalance #60; 1000"}
    n88{"88: toAccountBalance #60; 1000"}
    n95{"95: fromAccountBalance #60; 1000"}
    n96{"96: toAccountBalance #60; 1000"}
    n102{"102: toAccountBalance #60; 1000"}
    n110{"110: amount #60; 100"}
    n111{"111: fromAccountBalance #60; 1000"}
    n112{"112: toAccountBalance #60; 1000"}
    n118{"118: toAccountBalance #60; 1000"}
    n125{"125: fromAccountBalance #60; 1000"}
    n126{"126: toAccountBalance #60; 1000"}
    n132{"132: toAccountBalance #60; 1000"}

    n83["83: fp = 0.01"]
    n85["85: fp = 0.005"]
    n89["89: fp = 0.05"]
    n91["91: fp = 0.025"]
    n97["97: fp = 0.005"]
    n99["99: fp = 0.0025"]
    n103["103: fp = 0.025"]
    n105["105: fp = 0.0125"]
    n113["113: fp = 0.02"]
    n115["115: fp = 0.01"]
    n119["119: fp = 0.1"]
    n121["121: fp = 0.05"]
    n127["127: fp = 0.01"]
    n129["129: fp = 0.005"]
    n133["133: fp = 0.05"]
    n135["135: fp = 0.055"]

    n142["142: fee = amount * fp"]
    n144(["144: return fee"])

    n75 --> n79
    n79 -- T --> n80
    n79 -- F --> n110

    n80 -- T --> n81
    n80 -- F --> n95
    n81 -- T --> n82
    n81 -- F --> n88
    n82 -- T --> n83
    n82 -- F --> n85
    n88 -- T --> n89
    n88 -- F --> n91
    n95 -- T --> n96
    n95 -- F --> n102
    n96 -- T --> n97
    n96 -- F --> n99
    n102 -- T --> n103
    n102 -- F --> n105

    n110 -- T --> n111
    n110 -- F --> n125
    n111 -- T --> n112
    n111 -- F --> n118
    n112 -- T --> n113
    n112 -- F --> n115
    n118 -- T --> n119
    n118 -- F --> n121
    n125 -- T --> n126
    n125 -- F --> n132
    n126 -- T --> n127
    n126 -- F --> n129
    n132 -- T --> n133
    n132 -- F --> n135

    n83 --> n142
    n85 --> n142
    n89 --> n142
    n91 --> n142
    n97 --> n142
    n99 --> n142
    n103 --> n142
    n105 --> n142
    n113 --> n142
    n115 --> n142
    n119 --> n142
    n121 --> n142
    n127 --> n142
    n129 --> n142
    n133 --> n142
    n135 --> n142

    n142 --> n144
```

#### Cyclomatic complexity

| Method | Count | V(G) |
|---|---|---|
| Edges and nodes | E = 48, N = 34 (1 entry, 15 decisions, 16 assignments, 142, 144) | E − N + 2 = 48 − 34 + 2 = **16** |
| Decisions | P = 15 binary decisions (lines 79, 80, 81, 82, 88, 95, 96, 102, 110, 111, 112, 118, 125, 126, 132) | P + 1 = **16** |
| Regions | 15 enclosed regions (one per decision) + 1 outer region | **16** |

So there are 16 linearly independent basis paths. Because the decisions form a tree with no loops,
each basis path ends in a different assignment node (83 … 135).

#### Basis paths (McCabe baseline method)

**Process.** We picked a baseline path and then flipped one decision at a time, keeping every other
decision as close to the path it was derived from as possible:

1. **Baseline P1** takes the true edge at every decision (student, amount < 100, from < 1000,
   to < 1000). Every path through this graph passes exactly four decisions, so no path is longer
   than another and the all-true path is as good a baseline as any.
2. **Flip each decision on the baseline** (79, 80, 81, 82) to get P2-P5.
3. **For each new path, flip the decisions on it that have not been flipped yet**, taking the true
   edge at any decision reached for the first time. This gives P6-P16.

A path is accepted only if it uses at least one edge that no earlier path used (the "New edge(s)"
column). Together the 16 paths cover all 48 edges, and the 16 × 48 path-edge incidence matrix has
rank 16, so the set is linearly independent and its size equals V(G).

| Path | Derived from | Flipped decision | Decision outcomes | Node sequence | New edge(s) | Ends at |
|---|---|---|---|---|---|---|
| P1 | baseline | - | 79T, 80T, 81T, 82T | 75-79-80-81-82-83-142-144 | 75→79, 79→80, 80→81, 81→82, 82→83, 83→142, 142→144 | 83 |
| P2 | P1 | 79 (student) → F | 79F, 110T, 111T, 112T | 75-79-110-111-112-113-142-144 | 79→110, 110→111, 111→112, 112→113, 113→142 | 113 |
| P3 | P1 | 80 (amount < 100) → F | 79T, 80F, 95T, 96T | 75-79-80-95-96-97-142-144 | 80→95, 95→96, 96→97, 97→142 | 97 |
| P4 | P1 | 81 (from < 1000) → F | 79T, 80T, 81F, 88T | 75-79-80-81-88-89-142-144 | 81→88, 88→89, 89→142 | 89 |
| P5 | P1 | 82 (to < 1000) → F | 79T, 80T, 81T, 82F | 75-79-80-81-82-85-142-144 | 82→85, 85→142 | 85 |
| P6 | P4 | 88 (to < 1000) → F | 79T, 80T, 81F, 88F | 75-79-80-81-88-91-142-144 | 88→91, 91→142 | 91 |
| P7 | P3 | 95 (from < 1000) → F | 79T, 80F, 95F, 102T | 75-79-80-95-102-103-142-144 | 95→102, 102→103, 103→142 | 103 |
| P8 | P3 | 96 (to < 1000) → F | 79T, 80F, 95T, 96F | 75-79-80-95-96-99-142-144 | 96→99, 99→142 | 99 |
| P9 | P7 | 102 (to < 1000) → F | 79T, 80F, 95F, 102F | 75-79-80-95-102-105-142-144 | 102→105, 105→142 | 105 |
| P10 | P2 | 110 (amount < 100) → F | 79F, 110F, 125T, 126T | 75-79-110-125-126-127-142-144 | 110→125, 125→126, 126→127, 127→142 | 127 |
| P11 | P2 | 111 (from < 1000) → F | 79F, 110T, 111F, 118T | 75-79-110-111-118-119-142-144 | 111→118, 118→119, 119→142 | 119 |
| P12 | P2 | 112 (to < 1000) → F | 79F, 110T, 111T, 112F | 75-79-110-111-112-115-142-144 | 112→115, 115→142 | 115 |
| P13 | P11 | 118 (to < 1000) → F | 79F, 110T, 111F, 118F | 75-79-110-111-118-121-142-144 | 118→121, 121→142 | 121 |
| P14 | P10 | 125 (from < 1000) → F | 79F, 110F, 125F, 132T | 75-79-110-125-132-133-142-144 | 125→132, 132→133, 133→142 | 133 |
| P15 | P10 | 126 (to < 1000) → F | 79F, 110F, 125T, 126F | 75-79-110-125-126-129-142-144 | 126→129, 129→142 | 129 |
| P16 | P14 | 132 (to < 1000) → F | 79F, 110F, 125F, 132F | 75-79-110-125-132-135-142-144 | 132→135, 135→142 | 135 |

`from` = `fromAccountBalance`, `to` = `toAccountBalance`.

#### Path conditions

The input conditions that drive execution down each path. Every path is feasible: the four inputs
are independent parameters, so any combination of outcomes can be produced. Test values for each
path are chosen from these conditions; expected fees come from the A2 specification,
not from the code.

| Path | student | amount | fromAccountBalance | toAccountBalance |
|---|---|---|---|---|
| P1 | true | < 100 | < 1000 | < 1000 |
| P2 | false | < 100 | < 1000 | < 1000 |
| P3 | true | ≥ 100 | < 1000 | < 1000 |
| P4 | true | < 100 | ≥ 1000 | < 1000 |
| P5 | true | < 100 | < 1000 | ≥ 1000 |
| P6 | true | < 100 | ≥ 1000 | ≥ 1000 |
| P7 | true | ≥ 100 | ≥ 1000 | < 1000 |
| P8 | true | ≥ 100 | < 1000 | ≥ 1000 |
| P9 | true | ≥ 100 | ≥ 1000 | ≥ 1000 |
| P10 | false | ≥ 100 | < 1000 | < 1000 |
| P11 | false | < 100 | ≥ 1000 | < 1000 |
| P12 | false | < 100 | < 1000 | ≥ 1000 |
| P13 | false | < 100 | ≥ 1000 | ≥ 1000 |
| P14 | false | ≥ 100 | ≥ 1000 | < 1000 |
| P15 | false | ≥ 100 | < 1000 | ≥ 1000 |
| P16 | false | ≥ 100 | ≥ 1000 | ≥ 1000 |

#### Specification rule for each path

Each path's conditions match exactly one rule of the Assignment 2 transfer specification
("The business logic: fee requirements", Transfer). That rule gives the expected rate used as the
test oracle (TA7).

| Path | Specification rule | Expected rate |
|---|---|---|
| P1 | Student, amount < $100, from < $1,000, to < $1,000 | 0.1% (0.001) |
| P2 | Non-student, amount < $100, from < $1,000, to < $1,000 | 0.2% (0.002) |
| P3 | Student, amount ≥ $100, from < $1,000, to < $1,000 | 0.05% (0.0005) |
| P4 | Student, amount < $100, from ≥ $1,000, to < $1,000 | 0.5% (0.005) |
| P5 | Student, amount < $100, from < $1,000, to ≥ $1,000 | 0.05% (0.0005) |
| P6 | Student, amount < $100, from ≥ $1,000, to ≥ $1,000 | 0.25% (0.0025) |
| P7 | Student, amount ≥ $100, from ≥ $1,000, to < $1,000 | 0.25% (0.0025) |
| P8 | Student, amount ≥ $100, from < $1,000, to ≥ $1,000 | 0.025% (0.00025) |
| P9 | Student, amount ≥ $100, from ≥ $1,000, to ≥ $1,000 | 0.125% (0.00125) |
| P10 | Non-student, amount ≥ $100, from < $1,000, to < $1,000 | 0.1% (0.001) |
| P11 | Non-student, amount < $100, from ≥ $1,000, to < $1,000 | 1% (0.01) |
| P12 | Non-student, amount < $100, from < $1,000, to ≥ $1,000 | 0.1% (0.001) |
| P13 | Non-student, amount < $100, from ≥ $1,000, to ≥ $1,000 | 0.5% (0.005) |
| P14 | Non-student, amount ≥ $100, from ≥ $1,000, to < $1,000 | 0.5% (0.005) |
| P15 | Non-student, amount ≥ $100, from < $1,000, to ≥ $1,000 | 0.05% (0.0005) |
| P16 | Non-student, amount ≥ $100, from ≥ $1,000, to ≥ $1,000 | 0.25% (0.0025) |

### 1.4 Bonus: faults outside `FeesCalculator`

**Technique.** DU-path testing of the variables that hold the new account balance. The tests are in
`src/test/java/bank/transactions/BankTransactionDataFlowTest.java`. They use the real
`FeesCalculator` and mock only `DBHandler`, because its constructor opens the real database.

**Assumptions.**

- **BA1 - Transfer.** The balance saved for an account must be the one the receipt reports for it.
  This does not depend on the fee amount, so the rate faults TF-1 to TF-16 cannot cause the failure.
- **BA2 - Withdrawal.** The specification gives the fee but not the new balance. We take a fee to be
  a charge, so it lowers the balance. `calculateWithdrawalFee` returns the correct fee for these
  inputs (TC-W03), so a fee fault cannot cause the failure.

## 2. Test cases

### 2.1 Withdrawal

Implemented in `src/test/java/bank/utils/WithdrawalSliceTest.java`.

| Test case | Slice statements executed | student | amount | accountBalance | dayOfWeek | Specification rule (Withdrawal) | Expected fee ($) |
|---|---|---|---|---|---|---|---|
| TC-W01 | 6-10-12-13-28-30 | true | 200 | 500 | Saturday | Student, weekend: no fee | 0.00 |
| TC-W02 | 6-10-12-15-28-30 | true | 200 | 500 | Monday | Student, otherwise: 0.1% | 0.20 |
| TC-W03 | 6-10-18-19-28-30 | false | 200 | 500 | Monday | Non-student, balance < $1,000: 0.2% | 0.40 |
| TC-W04 | 6-10-18-20-21-28-30 | false | 200 | 5000 | Monday | Non-student, $1,000 ≤ balance < $10,000: 0.1% | 0.20 |
| TC-W05 | 6-10-18-20-23-28-30 | false | 200 | 20000 | Monday | Non-student, balance > $10,000: no fee | 0.00 |

### 2.2 Deposit

Implemented in `src/test/java/bank/utils/DepositDuPathTest.java`.

| Test case | DU-path | student | amount | accountBalance | Specification rule (Deposit) | Expected fee ($) |
|---|---|---|---|---|---|---|
| TC-D01 | DU1 | true | 200 | 2000 | Student, amount > $100, balance > $1,000: 1% | 2.00 |
| TC-D02 | DU2 | true | 200 | 500 | Student, amount > $100, otherwise: 0.5% | 1.00 |
| TC-D03 | DU3 | true | 50 | 6000 | Student, amount ≤ $100, balance > $5,000: 0.5% | 0.25 |
| TC-D04 | DU4 | true | 50 | 2000 | Student, amount ≤ $100, otherwise: no fee | 0.00 |
| TC-D05 | DU5 | false | 1000 | 6000 | Non-student, amount > $500, balance > $5,000: 1% | 10.00 |
| TC-D06 | DU6 | false | 1000 | 2000 | Non-student, amount > $500, otherwise: 0.5% | 5.00 |
| TC-D07 | DU7 | false | 200 | 20000 | Non-student, amount ≤ $500, balance > $10,000: 0.5% | 1.00 |
| TC-D08 | DU8 | false | 200 | 5000 | Non-student, amount ≤ $500, otherwise: no fee | 0.00 |

### 2.3 Transfer

One test case per basis path, implemented in `src/test/java/bank/utils/TransferBasisPathTest.java`.
Amounts are 50 or 200 and balances are 500 or 2000, all away from the thresholds (TA6). The expected
fee is the amount times the rate in the specification table in section 1.3.

| Test case | Path | student | amount | fromAccountBalance | toAccountBalance | Expected fee ($) |
|---|---|---|---|---|---|---|
| TC-T01 | P1 | true | 50 | 500 | 500 | 50 × 0.001 = 0.05 |
| TC-T02 | P2 | false | 50 | 500 | 500 | 50 × 0.002 = 0.10 |
| TC-T03 | P3 | true | 200 | 500 | 500 | 200 × 0.0005 = 0.10 |
| TC-T04 | P4 | true | 50 | 2000 | 500 | 50 × 0.005 = 0.25 |
| TC-T05 | P5 | true | 50 | 500 | 2000 | 50 × 0.0005 = 0.025 |
| TC-T06 | P6 | true | 50 | 2000 | 2000 | 50 × 0.0025 = 0.125 |
| TC-T07 | P7 | true | 200 | 2000 | 500 | 200 × 0.0025 = 0.50 |
| TC-T08 | P8 | true | 200 | 500 | 2000 | 200 × 0.00025 = 0.05 |
| TC-T09 | P9 | true | 200 | 2000 | 2000 | 200 × 0.00125 = 0.25 |
| TC-T10 | P10 | false | 200 | 500 | 500 | 200 × 0.001 = 0.20 |
| TC-T11 | P11 | false | 50 | 2000 | 500 | 50 × 0.01 = 0.50 |
| TC-T12 | P12 | false | 50 | 500 | 2000 | 50 × 0.001 = 0.05 |
| TC-T13 | P13 | false | 50 | 2000 | 2000 | 50 × 0.005 = 0.25 |
| TC-T14 | P14 | false | 200 | 2000 | 500 | 200 × 0.005 = 1.00 |
| TC-T15 | P15 | false | 200 | 500 | 2000 | 200 × 0.0005 = 0.10 |
| TC-T16 | P16 | false | 200 | 2000 | 2000 | 200 × 0.0025 = 0.50 |

### 2.4 Bonus

| Test case | Class | Variable | DU-path | Inputs (non-student) | Expected |
|---|---|---|---|---|---|
| TC-B01 | `BankTransfer` | `newFromAmount` | 46-47-48-50-51 (definition at 46, use at 51) | Chequing $5,000 to Savings $2,000, amount $200 | Chequing is saved with the balance reported for Chequing |
| TC-B02 | `BankWithdrawal` | `amountRequired` | 44-47-48-50 (definition at 44, use at 50) | Chequing $500, amount $200 | Chequing is saved as 500 − 200 − 0.40 = $299.60 |

## 3. Test results

These results are from CI [run 46546402441](https://github.com/hainguyenphc/cs4472-assignment2-atm/actions/runs/46546402441) on PR #9.

| Bucket | JUnit class | Tests | Passed | Failed |
|---|---|---|---|---|
| Withdrawal | `WithdrawalSliceTest` | 5 | 5 | 0 |
| Deposit | `DepositDuPathTest` | 8 | 7 | 1 |
| Transfer | `TransferBasisPathTest` | 16 | 0 | 16 |
| **Required total** | | **29** | **12** | **17** |
| Bonus | `BankTransactionDataFlowTest` | 2 | 0 | 2 |
| **Total with bonus** | | **31** | **12** | **19** |

The full CI suite has 34 tests: 15 pass and 19 fail. The other three tests come with the course
starter code, and all pass.

| Test case | Operation | Expected fee ($) | Actual fee ($) | Result |
|---|---|---|---|---|
| TC-W01 | Withdrawal | 0.00 | 0.00 | Pass |
| TC-W02 | Withdrawal | 0.20 | 0.20 | Pass |
| TC-W03 | Withdrawal | 0.40 | 0.40 | Pass |
| TC-W04 | Withdrawal | 0.20 | 0.20 | Pass |
| TC-W05 | Withdrawal | 0.00 | 0.00 | Pass |
| TC-D01 | Deposit | 2.00 | 2.00 | Pass |
| TC-D02 | Deposit | 1.00 | 1.00 | Pass |
| TC-D03 | Deposit | 0.25 | 0.25 | Pass |
| TC-D04 | Deposit | 0.00 | 0.10 | **Fail** |
| TC-D05 | Deposit | 10.00 | 10.00 | Pass |
| TC-D06 | Deposit | 5.00 | 5.00 | Pass |
| TC-D07 | Deposit | 1.00 | 1.00 | Pass |
| TC-D08 | Deposit | 0.00 | 0.00 | Pass |
| TC-T01 | Transfer | 0.05 | 0.50 | **Fail** |
| TC-T02 | Transfer | 0.10 | 1.00 | **Fail** |
| TC-T03 | Transfer | 0.10 | 1.00 | **Fail** |
| TC-T04 | Transfer | 0.25 | 2.50 | **Fail** |
| TC-T05 | Transfer | 0.025 | 0.25 | **Fail** |
| TC-T06 | Transfer | 0.125 | 1.25 | **Fail** |
| TC-T07 | Transfer | 0.50 | 5.00 | **Fail** |
| TC-T08 | Transfer | 0.05 | 0.50 | **Fail** |
| TC-T09 | Transfer | 0.25 | 2.50 | **Fail** |
| TC-T10 | Transfer | 0.20 | 2.00 | **Fail** |
| TC-T11 | Transfer | 0.50 | 5.00 | **Fail** |
| TC-T12 | Transfer | 0.05 | 0.50 | **Fail** |
| TC-T13 | Transfer | 0.25 | 2.50 | **Fail** |
| TC-T14 | Transfer | 1.00 | 10.00 | **Fail** |
| TC-T15 | Transfer | 0.10 | 1.00 | **Fail** |
| TC-T16 | Transfer | 0.50 | 11.00 | **Fail** |

The bonus tests check saved balances, not fees:

| Test case | Operation | Expected saved balance ($) | Actual saved balance ($) | Result |
|---|---|---|---|---|
| TC-B01 | Transfer | 4789.00 (the balance on the receipt) | 2189.00 | **Fail** |
| TC-B02 | Withdrawal | 299.60 | 300.40 | **Fail** |

## 4. Fault localization

### 4.1 `FeesCalculator`

All of these faults are in `src/main/java/bank/utils/FeesCalculator.java`. Each failing test
reaches a different faulty assignment, so no two tests share an entry.

| Fault | Failing test | Method | Line | Justification |
|---|---|---|---|---|
| DF-1 | TC-D04 | `calculateDepositInterest` | 50 | The fee is $0.10 instead of $0.00 because DU4 carries `interestPercentage = 0.002` to line 70, but this rule has no fee. |
| TF-1 | TC-T01 | `calculateTransferFee` | 83 | The fee is $0.50 instead of $0.05 because P1 assigns `feePercentage = 0.01`; the specified rate is 0.001. |
| TF-2 | TC-T02 | `calculateTransferFee` | 113 | The fee is $1.00 instead of $0.10 because P2 assigns `feePercentage = 0.02`; the specified rate is 0.002. |
| TF-3 | TC-T03 | `calculateTransferFee` | 97 | The fee is $1.00 instead of $0.10 because P3 assigns `feePercentage = 0.005`; the specified rate is 0.0005. |
| TF-4 | TC-T04 | `calculateTransferFee` | 89 | The fee is $2.50 instead of $0.25 because P4 assigns `feePercentage = 0.05`; the specified rate is 0.005. |
| TF-5 | TC-T05 | `calculateTransferFee` | 85 | The fee is $0.25 instead of $0.025 because P5 assigns `feePercentage = 0.005`; the specified rate is 0.0005. |
| TF-6 | TC-T06 | `calculateTransferFee` | 91 | The fee is $1.25 instead of $0.125 because P6 assigns `feePercentage = 0.025`; the specified rate is 0.0025. |
| TF-7 | TC-T07 | `calculateTransferFee` | 103 | The fee is $5.00 instead of $0.50 because P7 assigns `feePercentage = 0.025`; the specified rate is 0.0025. |
| TF-8 | TC-T08 | `calculateTransferFee` | 99 | The fee is $0.50 instead of $0.05 because P8 assigns `feePercentage = 0.0025`; the specified rate is 0.00025. |
| TF-9 | TC-T09 | `calculateTransferFee` | 105 | The fee is $2.50 instead of $0.25 because P9 assigns `feePercentage = 0.0125`; the specified rate is 0.00125. |
| TF-10 | TC-T10 | `calculateTransferFee` | 127 | The fee is $2.00 instead of $0.20 because P10 assigns `feePercentage = 0.01`; the specified rate is 0.001. |
| TF-11 | TC-T11 | `calculateTransferFee` | 119 | The fee is $5.00 instead of $0.50 because P11 assigns `feePercentage = 0.1`; the specified rate is 0.01. |
| TF-12 | TC-T12 | `calculateTransferFee` | 115 | The fee is $0.50 instead of $0.05 because P12 assigns `feePercentage = 0.01`; the specified rate is 0.001. |
| TF-13 | TC-T13 | `calculateTransferFee` | 121 | The fee is $2.50 instead of $0.25 because P13 assigns `feePercentage = 0.05`; the specified rate is 0.005. |
| TF-14 | TC-T14 | `calculateTransferFee` | 133 | The fee is $10.00 instead of $1.00 because P14 assigns `feePercentage = 0.05`; the specified rate is 0.005. |
| TF-15 | TC-T15 | `calculateTransferFee` | 129 | The fee is $1.00 instead of $0.10 because P15 assigns `feePercentage = 0.005`; the specified rate is 0.0005. |
| TF-16 | TC-T16 | `calculateTransferFee` | 135 | The fee is $11.00 instead of $0.50 because P16 assigns `feePercentage = 0.055`; the specified rate is 0.0025. |

### 4.2 Bonus

| Fault | Failing test | Class, method and line | Justification |
|---|---|---|---|
| BF-1 | TC-B01 | `BankTransfer.perform`, lines 50-51 | `newToAmount` is saved to the source account and `newFromAmount` to the destination, so the saved balances are swapped. |
| BF-2 | TC-B02 | `BankWithdrawal.perform`, line 44 | `amountRequired = amount - fees` subtracts the fee instead of adding it, so the fee is added back to the balance: $300.40 is saved instead of $299.60. |

## 5. Coverage

JaCoCo figures (covered/total) for `FeesCalculator`, from the "Report FeesCalculator coverage" step
of the CI run in section 3:

| Method | Instructions | Lines | Branches |
|---|---|---|---|
| `calculateWithdrawalFee` | 36/36 | 11/11 | 9/10 |
| `calculateDepositInterest` | 55/55 | 17/17 | 14/14 |
| `calculateTransferFee` | 111/111 | 33/33 | 30/30 |
| Whole class (including the constructor) | 205/205 | 62/62 | 53/54 |

Every line is covered, which supports the statement coverage claims for the withdrawal slice and
the deposit DU-paths. All 30 transfer branches are covered, as expected from the basis paths. The
one missed branch is the Sunday outcome in line 12, which statement coverage does not need (WA4).
These figures are for the full suite, including the starter test `withdrawalTest`. That test only
follows the path already covered by TC-W04, so it adds no coverage.

The coverage comment on the PR shows a lower figure because it covers the whole project, including
the UI, session and database code that this assignment does not target.
