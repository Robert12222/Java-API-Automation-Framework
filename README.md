# Java API Automation Framework

[![API Automation Tests](https://github.com/Robert12222/Java-API-Automation-Framework/actions/workflows/api-tests.yml/badge.svg?branch=main)](https://github.com/Robert12222/Java-API-Automation-Framework/actions/workflows/api-tests.yml)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.6-green)
![TestNG](https://img.shields.io/badge/TestNG-7.10.2-blue)
![Docker](https://img.shields.io/badge/Docker-supported-blue)

## Overview

A Java-based REST API automation framework for [Restful Booker](https://github.com/mwinteringham/restful-booker), designed to demonstrate maintainable API regression testing, reusable service clients, isolated test data, parallel execution, structured reporting and continuous integration.

The framework covers authentication, booking CRUD operations, end-to-end booking workflows, JSON schema validation, model mapping, external test datasets and diagnostic protection tests. A locally hosted Docker service provides a controlled alternative to the shared public demonstration API.

## Key results

| Metric | Result |
| --- | ---: |
| Final regression suite | 59 test invocations |
| Final benchmark | 885/885 passed |
| Final benchmark runs | 15/15 successful |
| Failures, errors and skips during benchmark | 0 |
| Fastest mean suite time | 4.456 seconds (6 threads) |
| Default method-level workers | 4 |
| Combined benchmark executions across two suite versions | 1,650/1,650 passed |

Test invocation counts include parameterised cases and diagnostic protection tests, rather than 59 distinct API endpoints. Benchmark results are historical measurements, not guarantees of future performance.

## Technology stack

| Technology | Version / purpose |
| --- | --- |
| Java | Compilation target 17; tested with JDK 25 |
| REST Assured | 5.5.6 — HTTP requests and assertions |
| TestNG | 7.10.2 — test lifecycle and parallel execution |
| Jackson | 2.19.2 — JSON processing and model mapping |
| JSON Schema Validator | 5.5.6 — response contract validation |
| SLF4J | 1.7.36 — logging |
| ExtentReports | 5.1.2 — HTML reporting |
| Maven Compiler Plugin | 3.14.1 |
| Maven Surefire Plugin | 3.5.4 |
| Docker | Local API hosting |
| GitHub Actions | Automated CI regression |
| PowerShell | Repeatable performance benchmarking |

## Architecture

```mermaid
flowchart TD
    T[TestNG test classes] --> C[API clients]
    T --> D[Test data factories and JSON datasets]
    T --> S[JSON schemas]
    T --> L[TestNG listener]
    C --> M[Booking models]
    C --> R[Request specification factory]
    C --> A[Token management]
    R --> F[HTTP diagnostics filter]
    R --> G[API configuration]
    F --> B[Restful Booker API]
    F --> H[Thread-local HTTP evidence]
    H --> L
    L --> E[ExtentReports and failure diagnostics]
```

The diagram represents the logical responsibilities and evidence flow rather than an exhaustive class dependency graph.

### Design principles

- **Separation of concerns:** HTTP operations are separated from test assertions and configuration.
- **Encapsulation:** reusable API clients expose booking and authentication operations.
- **Composition:** request specifications, filters, models and utilities provide reusable building blocks.
- **Inheritance:** common booking test setup and cleanup are centralised in `BaseBookingTest`.
- **Data-driven testing:** external JSON datasets support multiple inputs without duplicating test logic.
- **Isolation:** generated booking data and thread-local state reduce interference between concurrent tests.
- **Observability:** reports and sanitised HTTP evidence support failure investigation.

## Project structure

```text
Java-API-Automation-Framework/
├── .github/workflows/api-tests.yml
├── scripts/
│   └── benchmark.ps1
├── src/
│   ├── main/java/
│   │   ├── clients/
│   │   │   ├── AuthClient.java
│   │   │   └── BookingClient.java
│   │   ├── config/
│   │   │   ├── ApiConfig.java
│   │   │   └── RequestSpecFactory.java
│   │   ├── filters/
│   │   │   └── ApiDiagnosticsFilter.java
│   │   ├── models/
│   │   │   ├── Booking.java
│   │   │   ├── BookingDates.java
│   │   │   └── BookingResponse.java
│   │   └── utils/
│   │       ├── ApiDiagnostics.java
│   │       ├── BookingDataFactory.java
│   │       ├── JsonDataLoader.java
│   │       └── TokenManager.java
│   └── test/
│       ├── java/
│       │   ├── listeners/TestListener.java
│       │   ├── tests/
│       │   │   ├── ApiDiagnosticsTest.java
│       │   │   ├── AuthTest.java
│       │   │   ├── BaseBookingTest.java
│       │   │   ├── BookingLifecycleTest.java
│       │   │   ├── BookingModelTest.java
│       │   │   ├── BookingTest.java
│       │   │   ├── CreateBookingTest.java
│       │   │   ├── DataDrivenAuthTest.java
│       │   │   ├── DataDrivenBookingTest.java
│       │   │   ├── DeleteBookingTest.java
│       │   │   ├── HealthCheckTest.java
│       │   │   ├── SchemaValidationTest.java
│       │   │   └── UpdateBookingTest.java
│       │   └── utils/ExtentReportManager.java
│       └── resources/
│           ├── schemas/
│           │   ├── auth-error-schema.json
│           │   ├── auth-schema.json
│           │   ├── booking-list-schema.json
│           │   ├── booking-schema.json
│           │   └── create-booking-schema.json
│           └── testdata/
│               ├── auth-test-data.json
│               └── booking-test-data.json
├── .gitignore
├── pom.xml
└── README.md
```

## Test coverage

| Test class | Responsibility |
| --- | --- |
| `HealthCheckTest` | API availability |
| `AuthTest` | Authentication and token behaviour |
| `BookingTest` | Booking retrieval, filtering and response checks |
| `CreateBookingTest` | Booking creation and persistence |
| `UpdateBookingTest` | Full and partial booking updates |
| `DeleteBookingTest` | Booking deletion and subsequent retrieval |
| `BookingLifecycleTest` | End-to-end booking workflow |
| `BookingModelTest` | Booking model mapping and serialisation |
| `SchemaValidationTest` | JSON response contracts |
| `DataDrivenAuthTest` | Authentication datasets |
| `DataDrivenBookingTest` | Booking datasets |
| `ApiDiagnosticsTest` | Diagnostic protection behaviour |

The final suite contains 51 API, model and data-driven invocations and eight diagnostic protection invocations.

### API endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | `/ping` | Health check (HTTP 201) |
| POST | `/auth` | Authentication |
| GET | `/booking` | List or filter bookings |
| GET | `/booking/{id}` | Retrieve booking |
| POST | `/booking` | Create booking |
| PUT | `/booking/{id}` | Full update |
| PATCH | `/booking/{id}` | Partial update |
| DELETE | `/booking/{id}` | Delete booking |

Assertions follow the Restful Booker contract, including its nonstandard health-check status and authentication error responses.

## Getting started

### Prerequisites

Install Git, Maven, JDK 17 or later (JDK 25 is used in CI), and Docker with a running Linux container engine. PowerShell is required for the supplied benchmark script.

```powershell
java -version
mvn -version
git --version
docker --version
```

### Clone the framework

```powershell
git clone https://github.com/Robert12222/Java-API-Automation-Framework.git
cd Java-API-Automation-Framework
```

### Start the local API

From the framework directory, clone the upstream service into a sibling directory:

```powershell
git clone https://github.com/mwinteringham/restful-booker.git ../restful-booker
git -C ../restful-booker checkout --detach 619d03162c050baae7d22fdcf983a22f9da6faed
docker build -t restful-booker-local ../restful-booker
docker run -d --name restful-booker -p 127.0.0.1:3001:3001 restful-booker-local
```

Check readiness before executing tests:

```powershell
docker ps
curl.exe -i http://localhost:3001/ping
```

Expected status: `201 Created`. If the service is still starting, retry after a few seconds. The pinned source revision matches CI; it does not guarantee immutable upstream container dependencies.

### Configuration

| Setting | Configuration | Default |
| --- | --- | --- |
| API base URL | Maven `-DbaseUrl` | `https://restful-booker.herokuapp.com` |
| Username | `API_USERNAME` environment variable | Public demo username |
| Password | `API_PASSWORD` environment variable | Public demo password |
| Parallel mode | `-Dparallel` | `methods` |
| Method workers | `-DthreadCount` | `4` |
| Data provider workers | `-DdataProviderThreadCount` | `1` |

The local API is recommended for regression and benchmarking. The public demonstration service is shared and may be reset or affected by other users. Run destructive tests only against authorised test environments.

For non-demo credentials, prefer environment variables rather than Maven command-line properties, which can be recorded in build output or reports.

## Running tests

All commands below are run from the framework root in PowerShell.

### Full regression — default four workers

```powershell
mvn clean test "-DbaseUrl=http://localhost:3001"
```

### Sequential execution

```powershell
mvn clean test "-DbaseUrl=http://localhost:3001" "-Dparallel=none" "-DthreadCount=1"
```

### Custom parallel execution

```powershell
mvn clean test "-DbaseUrl=http://localhost:3001" "-Dparallel=methods" "-DthreadCount=6"
```

### Run a test class

```powershell
mvn clean test "-DbaseUrl=http://localhost:3001" "-Dtest=AuthTest"
```

### Run a specific test method

```powershell
mvn clean test "-DbaseUrl=http://localhost:3001" "-Dtest=HealthCheckTest#testApiHealthCheck"
```

### Run diagnostic protection tests

```powershell
mvn clean test "-Dtest=ApiDiagnosticsTest"
```

Surefire is configured to fail the build when tests fail or no tests execute.

## Test data and isolation

`BookingDataFactory` generates booking data with unique identifiers. `JsonDataLoader` loads external datasets from `src/test/resources/testdata/`. TestNG data providers execute parameterised cases. Jackson-backed POJOs represent booking payloads and responses.

`BaseBookingTest` maintains per-thread authentication and booking tracking. Created bookings are tracked for cleanup after test execution, reducing shared-state interference. Cleanup errors are preserved alongside original test failures where applicable. Cleanup is not a guarantee against residual records after abrupt process termination or service outages.

## Parallel execution

The framework uses TestNG method-level parallelism with four workers by default and a separately configured data provider thread count of one. Thread-local test state and HTTP evidence, concurrent report tracking and unique diagnostic filenames support concurrent execution.

Parallel execution was exercised across 1, 2, 4, 6 and 8 configured method workers. The configured worker count is not a guarantee that every test runs simultaneously.

## Reporting and diagnostics

| Output | Location |
| --- | --- |
| ExtentReports HTML | `target/reports/` |
| Maven Surefire results | `target/surefire-reports/` |
| Failure diagnostics | `target/diagnostics/` |
| Benchmark CSV and logs | `benchmarks/` |

Open the latest HTML report on Windows:

```powershell
$report = Get-ChildItem .\target\reports\*.html |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1
Invoke-Item $report.FullName
```

The TestNG listener records test outcomes, invocation identifiers, categories, worker information and failure evidence. The HTTP filter captures request method, path, response status, elapsed time and sanitised JSON evidence. Failure diagnostics include exception type, stack frames and available HTTP history.

Generated outputs are excluded from version control. `mvn clean` removes previous `target` outputs, so preserve any evidence required for investigation before running another clean build.

### Failure verification

A controlled health-check failure was introduced on a temporary branch by expecting HTTP 200 instead of the correct HTTP 201. The local test and GitHub Actions job failed as intended, and diagnostic generation was observed. The correct assertion was restored without merging the failure branch.

## Credential protection

The custom diagnostics implementation uses several safeguards:

- Authentication request and response bodies are omitted from diagnostic evidence.
- Header, cookie and query values are excluded from captured HTTP evidence.
- Sensitive JSON fields are redacted recursively using field-name matching.
- Non-JSON bodies are omitted and captured evidence is bounded in size.
- Authentication datasets use placeholders for configured valid credentials, resolved inside test methods.
- Custom reports avoid dumping raw test parameters and exception messages.

A controlled authentication failure using synthetic credential markers was followed by a scan of generated reports, diagnostics and captured console output. Neither marker was detected in the scanned files. Eight diagnostic protection tests are included in the regression suite.

These controls are defence in depth, not a guarantee of secret removal. Field-name redaction cannot detect every sensitive value, and third-party logging, exception handling, paths and Maven/TestNG reporting may expose information outside the custom filter. Use synthetic data, restricted credentials and appropriate artifact access controls. The credentials in the CI workflow are public Restful Booker demonstration credentials only.

## Continuous integration

The GitHub Actions workflow runs on pushes and pull requests targeting `main`, and supports manual dispatch.

```mermaid
flowchart TD
    A[Push, pull request or manual dispatch] --> B[Checkout framework and configure Java]
    B --> C[Checkout pinned API source]
    C --> D[Build and start Docker service]
    D --> E[Wait for HTTP 201 readiness]
    E --> F[Execute regression with four workers]
    F --> G[Upload reports and Surefire results]
    F --> H[Upload diagnostics on failure]
    G --> I[Inspect and clean up container]
    H --> I
```

CI uses Ubuntu, Temurin JDK 25, Maven dependency caching, a 15-minute job timeout and a locally built Restful Booker container. The workflow is configured to attempt report uploads and container cleanup even when tests fail.

| Artifact | Upload condition | Retention |
| --- | --- | --- |
| `api-extent-reports` | Always | 14 days |
| `api-surefire-results` | Always | 14 days |
| `api-failure-diagnostics` | On failure | 14 days |

Artifacts are available from the relevant [GitHub Actions run](https://github.com/Robert12222/Java-API-Automation-Framework/actions), when successfully uploaded. Successful and deliberately failing CI runs have been exercised. Failure diagnostic generation was observed; separate failure artifact upload and container removal have not been independently verified in the recorded evidence. Cleanup is best effort because the workflow tolerates a Docker removal error.

## Performance benchmarking

### Methodology

The final benchmark was conducted on 12 December 2026 against the local Docker API, on a Windows machine with an AMD Ryzen 9 5900HX and 64 GB RAM. The same 59-test suite was run three times for each configured worker count. Each run used `mvn clean test`, with sequential mode for one worker and method-level parallelism otherwise. Suite elapsed time and total Maven build time were recorded separately.

### Final results

| Workers | Run 1 (s) | Run 2 (s) | Run 3 (s) | Mean suite (s) | Mean Maven (s) | Passed |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | 5.245 | 5.150 | 5.220 | 5.205 | 8.520 | 177/177 |
| 2 | 4.352 | 4.777 | 4.463 | 4.531 | 8.204 | 177/177 |
| 4 | 4.509 | 4.517 | 4.448 | 4.491 | 8.107 | 177/177 |
| 6 | 4.565 | 4.444 | 4.358 | 4.456 | 8.048 | 177/177 |
| 8 | 4.571 | 4.482 | 4.589 | 4.547 | 8.126 | 177/177 |

All 885 invocations passed across 15 runs, with no failures, errors or skips.

Six workers achieved the fastest mean suite time, approximately 14.4% lower than the sequential baseline (1.17x speedup). Four workers achieved approximately 13.7% lower mean suite time and were only 35 milliseconds slower than six workers. Four workers are retained as the default because they require fewer concurrent workers and showed a smaller observed timing range (0.069 seconds versus 0.207 seconds).

An earlier 51-test benchmark completed 765 successful invocations across 15 runs. Combined, the two benchmark exercises recorded 1,650 successful invocations. They represent different suite versions and are not a controlled before-and-after comparison.

### Reproduce the benchmark

Ensure the local API is running, then execute:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\benchmark.ps1
```

The execution-policy override applies to the launched process only. The script expects 59 passing invocations per run and writes individual logs, `results.csv` and `summary.csv` to a timestamped benchmark directory.

```powershell
$latest = Get-ChildItem .\benchmarks -Directory |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1
Import-Csv "$($latest.FullName)\summary.csv" | Format-Table -AutoSize
```

These are small-sample regression execution measurements, not API load or stress tests. Results depend on machine load, service state and JVM behaviour. Three repetitions per configuration and fixed execution order limit statistical conclusions. The benchmark CSV files are generated locally rather than committed to the repository.

## Troubleshooting

| Problem | Suggested check |
| --- | --- |
| Connection refused | Confirm Docker is running and the container is listening on port 3001. |
| Health check fails | Verify `/ping` returns HTTP 201 and allow time for startup. |
| Container name already exists | Inspect the existing container before starting another. |
| Authentication fails | Verify credentials and target environment without printing secrets. |
| PowerShell blocks benchmark | Use the process-scoped invocation shown above. |
| Benchmark reports incorrect count | Update the expected test count when adding or removing cases. |
| Report not found | Check `target/reports/` and whether a subsequent clean removed it. |
| Java compilation error | Check `java -version` and the JDK Maven actually uses via `mvn -version`. |

Stop and remove the local test container when finished:

```powershell
docker rm -f restful-booker
```

This removes the named container and its ephemeral state; it does not remove the built image.

## Future enhancements

- Add broader boundary-value and negative contract scenarios.
- Introduce additional authorised API environments and configuration profiles.
- Extend CI verification of artifact integrity and cleanup outcomes.
- Add dependency and secret scanning.
- Expand benchmark repetitions and randomise configuration order.
- Introduce dedicated performance tooling for throughput and latency testing.

## Related automation projects

- [Java Web Automation Framework](https://github.com/Robert12222/Java-Web-Automation-Framework) — Selenium and TestNG browser automation.
- [Mobile Automation Framework](https://github.com/Robert12222/mobile-automation-framework) — Python, Appium and Pytest Android automation.

## Acknowledgements

The system under test is the open-source [Restful Booker](https://github.com/mwinteringham/restful-booker) demonstration API by Mark Winteringham. This repository contains the automation framework, not the upstream application implementation.

## Author

[Robert James — GitHub](https://github.com/Robert12222)
