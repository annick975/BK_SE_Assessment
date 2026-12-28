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
The application then keeps running and serves the REST API described below;
stop it with `Ctrl+C`.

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

## The REST API

While the application is running it also serves a small REST API on
`http://localhost:8080`. The batch runs first, so the API starts from the
balances **after** the batch (the ones in the report above), not the ones in
`accounts.csv`. Transfers sent to the API go through the same rules as the
batch. State is in memory, so a restart resets everything.

### Swagger page

The API documents itself. With the application running, open:

```
http://localhost:8080/swagger-ui.html
```

The page lists every endpoint with its request fields, status codes and
response shapes. To try one: open it, press **Try it out**, fill in or keep
the example values, and press **Execute**. The response appears underneath.
Requests sent from the page are real: a transfer made there changes the
balances, exactly as one sent with `curl`.

The same description is available as JSON at
`http://localhost:8080/v3/api-docs`.

The page is generated from the controllers by the `springdoc-openapi` library,
which is the one dependency added beyond the Spring Boot starters.

### GET /accounts

Returns every account, in the order of `accounts.csv`.

```
curl -i http://localhost:8080/accounts
```

| Status | When | Body |
|---|---|---|
| 200 OK | Always | A JSON array; each item has `accountNumber`, `name`, `balance` |

Example response (shortened to the first two of the ten accounts):

```
HTTP/1.1 200
[{"accountNumber":"1000123401","name":"Aline Uwase","balance":259500},{"accountNumber":"1000123402","name":"Jean Bosco Habimana","balance":30000}]
```

### GET /accounts/{id}

Returns one account.

```
curl -i http://localhost:8080/accounts/1000123401
```

| Status | When | Body |
|---|---|---|
| 200 OK | The account exists | `accountNumber`, `name`, `balance` |
| 404 Not Found | No account has that number | `error` |

Example responses:

```
HTTP/1.1 200
{"accountNumber":"1000123401","name":"Aline Uwase","balance":259500}
```

```
HTTP/1.1 404
{"error":"Account 1000123499 does not exist"}
```

### POST /transfers

Makes one transfer. The body is JSON with `fromAccount`, `toAccount` and
`amount` (whole francs). All three are required.

```
curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccount":"1000123401","toAccount":"1000123402","amount":20000}'
```

| Status | When | Body |
|---|---|---|
| 201 Created | The transfer was accepted | `transferId`, `status` "ACCEPTED", `fee`, `fromBalance`, `toBalance` |
| 422 Unprocessable Content | A business rule rejected it | `transferId`, `status` "REJECTED", `reason`, `message` |
| 400 Bad Request | The body is not valid JSON, or a field is missing or blank | `error` |

`reason` is one of `ACCOUNT_NOT_FOUND`, `INVALID_AMOUNT`, `SAME_ACCOUNT`,
`INSUFFICIENT_FUNDS`, as in the rules table. The `transferId` is generated by
the server.

Example responses. Accepted (the request above, sent once after a fresh start):

```
HTTP/1.1 201
{"transferId":"4a85a585-3597-47d7-8108-b2b89ce28320","status":"ACCEPTED","fee":200,"fromBalance":239300,"toBalance":50000}
```

Rejected (the same request with `"amount":0`):

```
HTTP/1.1 422
{"transferId":"873bf2b9-1091-47b2-be25-3731bd115648","status":"REJECTED","reason":"INVALID_AMOUNT","message":"Amount must be greater than zero"}
```

Invalid (the same request without `amount`):

```
HTTP/1.1 400
{"error":"amount is required"}
```

A zero or negative amount is a 422, not a 400: the request is well formed, so
it reaches the rules and comes back with the business reason.

Transfers are processed one at a time, so requests that arrive in parallel
cannot corrupt a balance.

## Where things are

The data files are in `src/main/resources/data/`. The code is under
`src/main/java/com/example/bk_mini_wallet/`:

| Package | What it holds |
|---|---|
| `domain` | `Account`, `Transfer`, `TransferResult`, `RejectionReason` |
| `service` | `TransferService` (all the rules), `FeePolicy`, `BatchProcessor`, `BatchReport` |
| `repository` | `AccountRepository` and its in-memory implementation |
| `io` | The two CSV loaders, `ReportPrinter`, and `BatchRunner`, which runs the batch at startup |
| `api` | `AccountController`, `TransferController`, the request and response records, `ApiExceptionHandler`, and `OpenApiConfig` (the Swagger page title) |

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
