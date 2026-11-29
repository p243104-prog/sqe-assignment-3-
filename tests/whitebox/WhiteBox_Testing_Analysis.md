# Task 2: Basic White-Box Testing Analysis

## 1. Selected Function
* **File:** `src/main/java/com/voyara/travel/service/BookingService.java` (Lines 73–109)
* **Method:** `public Quote quote(Long packageId, Long departureId, int adults, int children)`

## 2. Control Flow Graph & Cyclomatic Complexity
See `cfg-booking-quote.png` in this folder.
* **Nodes (N):** `19` (`N1` through `N19`)
* **Edges (E):** `26`
* **Predicate Decision Nodes (P):** `8` (`N1, N3, N5, N7, N9, N12, N14, N16`)
* **Cyclomatic Complexity:**
  * `V(G) = E - N + 2 = 26 - 19 + 2 = 9`
  * `V(G) = P + 1 = 8 + 1 = 9`
* **Independent Basis Paths Required:** `9` (`WB-01` through `WB-09`)

## 3. Running the Automated White-Box JUnit 5 Suite
Copy `BookingServiceQuoteWhiteBoxTest.java` into `travel-agency/src/test/java/com/voyara/travel/service/`, add `spring-boot-starter-test` (`<scope>test</scope>`) to `pom.xml`, and execute:
```bash
mvn test -Dtest=BookingServiceQuoteWhiteBoxTest
```

## 4. Included Files
* `BookingServiceQuoteWhiteBoxTest.java` — JUnit 5 + Mockito test suite covering all 9 independent basis paths.
* `cfg-booking-quote.png` — High-resolution Control Flow Graph diagram.
* `whitebox-basis-paths.csv` — Structured table of all 9 basis paths, inputs, and expected results.
