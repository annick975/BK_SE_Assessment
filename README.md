# Mini Wallet

My solution to the Bank of Kigali intern practical exercise.

The program loads a list of accounts and a list of transfers from two CSV
files, processes the transfers in the order given, and prints a report with:

- the final balance of every account,
- the total fees collected,
- the rejected transfers, each with its reason.

It is written in Java 21 with Spring Boot 4.2.1 and built with Maven.

## Prerequisites

- JDK 21 or newer (`java -version` to check).
- Nothing else. The Maven wrapper (`./mvnw`) downloads Maven on first use, so
  an internet connection is needed the first time.

## How to run

From the project folder:

```
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd` in place of `./mvnw`.

The report is printed just after the line `Started BkMiniWalletApplication`.
The application then keeps running; stop it with `Ctrl+C`.

Expected output for the supplied data:

```
FINAL BALANCES
1000123401  Aline Uwase               259500
1000123402  Jean Bosco Habimana        30000
1000123403  Grace Mukamana            897000
1000123404  Eric Niyonzima            200000
1000123405  Diane Ingabire             15000
1000123406  Patrick Mugisha            45003
1000123407  Claudine Uwimana          678800
1000123408  Samuel Nkurunziza           5000
1000123409  Josiane Umutoni               50
1000123410  Kevin Ndayisaba            90000

TOTAL FEES COLLECTED
5147 RWF

REJECTED TRANSFERS
T03  Sender balance is lower than amount plus fee
T04  Account does not exist
T05  Sender and receiver are the same account
T06  Amount must be greater than zero
T07  Amount must be greater than zero
T09  Sender balance is lower than amount plus fee
T15  Sender balance is lower than amount plus fee
```

## How to run the tests

```
./mvnw test
```

To run one test class, for example the end-to-end batch test:

```
./mvnw test -Dtest=BatchProcessorTest
```

`BatchProcessorTest` runs the real CSV files through the whole program and
checks the outcome of every transfer, every final balance, the total fees,
and that final balances plus fees equal the total the accounts started with.

## The rules

A transfer is rejected if:

| Order | Check | Reason | Message |
|---|---|---|---|
| 1 | Sender and receiver both exist | `ACCOUNT_NOT_FOUND` | Account does not exist |
| 2 | Amount is greater than zero | `INVALID_AMOUNT` | Amount must be greater than zero |
| 3 | Sender and receiver differ | `SAME_ACCOUNT` | Sender and receiver are the same account |
| 4 | Sender balance covers amount plus fee | `INSUFFICIENT_FUNDS` | Sender balance is lower than amount plus fee |

Fee: 1% of the amount for a transfer above 10,000 RWF, rounded down to a
whole franc. The sender pays it; the receiver gets the full amount.

## Where things are

The data files are in `src/main/resources/data/`. The code is under
`src/main/java/com/example/bk_mini_wallet/`:

| Package | What it holds |
|---|---|
| `domain` | `Account`, `Transfer`, `TransferResult`, `RejectionReason` |
| `service` | `TransferService` (all the rules), `FeePolicy`, `BatchProcessor`, `BatchReport` |
| `repository` | `AccountRepository` and its in-memory implementation |
| `io` | The two CSV loaders, `ReportPrinter`, and `BatchRunner`, which runs the batch at startup |

## Assumptions

- **Check order.** The checks run in the order of the table above. The brief
  lists the rejection rules but not an order, so I chose one and tested it.
- **First failure is the one reported.** A transfer that breaks several rules
  gets one reason: the first check it fails. For example, a negative amount
  sent to an unknown account is reported as `ACCOUNT_NOT_FOUND`.
- **Fee boundary.** "Above 10,000" means strictly more than 10,000. A transfer
  of exactly 10,000 is free; 10,001 pays 100.
- **Whole francs.** All money is a whole number of Rwandan francs, held as a
  `long`. The fee uses integer division, which rounds down: 10,199 pays 101.
- **A rejected transfer changes nothing.** No balance moves and no fee is
  charged.
- **Fees are only totalled.** The fee leaves the sender's balance and is added
  to the total in the report. There is no bank account that receives it.
- **In-memory state.** Balances live in memory and are reloaded from the CSV
  files on every start. Nothing is saved between runs.
- **Clean input files.** The CSV files have a header row, no quoted fields and
  no commas inside values. A malformed row stops the program at startup.

## What I would improve with more time

- **Store the data in a database**, with each transfer applied in a
  transaction, so balances survive a restart and a failure halfway through a
  transfer cannot lose money.
- **Keep a history of transfers**, accepted and rejected, so a balance can be
  explained and audited.
- **Handle bad input rows better**: report the line number and the problem
  instead of stopping at the first bad row.
- **Make the fee configurable** (threshold and rate in
  `application.properties`) instead of constants in the code.
- **Record fees in a real fee account** instead of only totalling them.
- **Take the file locations as arguments**, so the same program can process
  other files without a rebuild.
