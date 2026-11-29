# SE3002 - Software Quality Engineering (Assignment 3)
## System Under Test: Voyara Travel Agency (Spring Boot)

### 1. Running the Application Locally
```bash
cd travel-agency
./mvnw spring-boot:run
```
- **URL:** `http://localhost:8080`
- **Seeded Customer Login:** `demo@voyara.travel` / `Voyara#Demo2025`
- **Seeded Admin Login:** `admin@voyara.travel` / `Voyara#Admin2025`

### 2. Running Selenium WebDriver Tests (Task 4)
```bash
cd selenium-tests
npm install
npm test
```
Automated test scripts execute against Chrome and output execution logs plus `.png` screenshots.

### 3. Running Postman API Tests (Task 5)
1. Import `postman/Voyara-API-Tests.postman_collection.json` into Postman.
2. Ensure the Spring Boot application is running on `http://localhost:8080`.
3. Run the collection via **Collection Runner** to verify all status-code and JSON assertions.

### 4. Running Apache JMeter Load Tests (Task 6)
1. Open `jmeter/Voyara-LoadTest.jmx` in Apache JMeter.
2. Run the test plan to compare **Config 1 (5 Concurrent Users)** vs **Config 2 (20 Concurrent Users)** on `GET /api/quote`.
3. Inspect the **Summary Report** for Average Response Time, Throughput, and Error Rate.
