# SE3002 Software Quality Engineering — Assignment 3
## Complete Testing Suite for Voyara Travel Agency Web Application

**GitHub Repository:** https://github.com/p243104-prog/sqe-assignment-3-  
**Application Under Test (AUT):** Voyara Travel Agency (Java 21, Spring Boot 3.4.5, Spring Security 6, Spring Data JPA, Thymeleaf, H2/MySQL)  
**Local Base URL:** `http://localhost:8080/app`

---

## Complete Folder Structure (All Tasks 1–8)

```text
SQE_Assignment3_Voyara_Complete/
├── README.md
├── GITHUB_LINK.txt
├── report/
│   └── SQE_Assignment3_Testing_Report.pdf            # Complete Testing Report (Tasks 1–8)
├── docs/
│   ├── diagrams/
│   │   ├── cfg-booking-quote.png                     # White-Box Control Flow Graph (Task 2)
│   │   ├── state-transition-booking.png              # BookingStatus Lifecycle Diagram (Task 1)
│   │   └── jmeter-performance-comparison.png         # JMeter 5 vs 20 Users Chart (Task 6)
│   └── screenshots/
│       ├── e2e-home.png                              # Homepage Screenshot
│       ├── e2e-admin.png                             # Admin Dashboard Screenshot
│       ├── e2e-admin-booking.png                     # Confirmed Booking Verification Screenshot
│       └── e2e-mobile.png                            # Mobile Responsive View Screenshot
└── tests/
    ├── blackbox/                                     # Task 1 (35 Marks) & Task 3 (10 Marks)
    │   ├── BlackBox_Test_Cases_and_Execution.xlsx    # Dashboard, Scenarios, Derivations, 14 TCs & 4 Defects
    │   ├── blackbox-test-cases.csv
    │   ├── defect-reports.csv
    │   ├── state-transition-booking.png
    │   └── BlackBox_Testing_Documentation.md
    ├── whitebox/                                     # Task 2 (10 Marks)
    │   ├── BookingServiceQuoteWhiteBoxTest.java      # JUnit 5 + Mockito Suite (9 Basis Paths, V(G)=9)
    │   ├── cfg-booking-quote.png
    │   ├── whitebox-basis-paths.csv
    │   └── WhiteBox_Testing_Analysis.md
    ├── selenium/                                     # Task 4 (15 Marks)
    │   ├── package.json
    │   ├── run-tests.js                              # 4 Automated Browser Tests (JavaScript)
    │   └── expected-execution-log.txt
    ├── api/                                          # Task 5 (10 Marks - Postman)
    │   ├── voyara-api-tests.postman_collection.json  # 6 API Requests (GET & POST + Assertions)
    │   ├── voyara-local.postman_environment.json
    │   ├── api-test-results.csv
    │   └── API_Testing_Guide.md
    └── jmeter/                                       # Task 6 (10 Marks)
        ├── voyara-load-test.jmx                      # 5 vs 20 Virtual Users Load Plan
        ├── jmeter-summary-results.csv
        ├── jmeter-performance-comparison.png
        └── JMeter_Performance_Analysis.md
```

---

## Quick Start Commands

### 1. Start the Voyara Spring Boot Application
```bash
mvn spring-boot:run
```
Seeded accounts:
* **Admin:** `admin@voyara.travel` / `Voyara#Admin2025`
* **Customer:** `demo@voyara.travel` / `Voyara#Demo2025`

### 2. Run White-Box JUnit 5 Tests (Task 2)
Copy `tests/whitebox/BookingServiceQuoteWhiteBoxTest.java` into `src/test/java/com/voyara/travel/service/` and run:
```bash
mvn test -Dtest=BookingServiceQuoteWhiteBoxTest
```
Automated test scripts execute against Chrome and output execution logs plus `.png` screenshots.

### 3. Run Selenium WebDriver Tests (Task 4)
```bash
cd tests/selenium
npm install
npm test
```

### 4. Run Postman API Tests (Task 5)
```bash
npx newman run tests/api/voyara-api-tests.postman_collection.json -e tests/api/voyara-local.postman_environment.json
```

### 5. Run Apache JMeter Performance Test (Task 6)
```bash
jmeter -n -t tests/jmeter/voyara-load-test.jmx -l tests/jmeter/live-results.jtl -e -o tests/jmeter/html-report
```

### 6. Git & GitHub Feature Branch / Pull Request Workflow (Task 7)
```bash
git checkout -b feature/sqe-assignment3-complete-suite
git add README.md GITHUB_LINK.txt report/ docs/ tests/
git commit -m "Add complete Black-Box, White-Box, Selenium, API, JMeter suites and PDF report"
git push -u origin feature/sqe-assignment3-complete-suite
```
