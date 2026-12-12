# PrestaShop 9.2.1 End-to-End QA Automation Suite

Automated functional, XHR, and performance testing suite targeting the live [PrestaShop 9.2.1 Demo](https://demo.prestashop.com/#/en/front) (Hummingbird storefront & Symfony Back Office inside `<iframe id="framelive">`).

## Deliverables Overview

| # | Deliverable | Location | Highlights |
|---|---|---|---|
| 1 | **Selenium POM Framework** | `selenium-pom-framework/` | Java 17, Selenium 4.27, TestNG 7.10, DataFaker; 6 E2E tests (`TC-SEL-01`–`TC-SEL-06`) across Catalogue, Product, Customer, Order, and Back-Office Cart Rules |
| 2 | **Cypress E2E & XHR Suite** | `cypress-e2e/` | Cypress 13 with `cy.getLiveFrameBody()` iframe helper (`TC-CYP-01`): `POST **/*cart*` HTTP 200 XHR assertion, invalid promo rejection, and HTML5 `:invalid` checkout validation |
| 3 | **JMeter Performance Suite** | `jmeter-performance/` | 3 parameterized `.jmx` plans (`JM-01` Load: 50u/300s, `JM-02` Spike: 10→100u/15s with dynamic `static_token` extraction, `JM-03` Soak: 30u/900s 70/20/10 mix) + `test-data/search_terms.csv` |
| 4 | **ExtentReports HTML Report** | `selenium-pom-framework/target/reports/ExtentReport.html` | Dark-theme ExtentSpark report generated automatically by `TestListener` with per-test steps, assertions, and embedded failure screenshots |
| 5 | **Screenshots & Execution Logs** | `selenium-pom-framework/target/screenshots/`, `target/logs/automation.log`, `cypress-e2e/cypress/screenshots/` | Rolling Log4j2 logs + automatic PNG/Base64 screenshot capture on test failure |
| 6 | **Defect Report** | `docs/Defect_Report.xlsx`, `docs/Defect_Report.csv` | 5 reproducible defects (`DEF-01` Major/P2, `DEF-02`–`DEF-05` Minor/P3) uncovered during exploratory and automated runs |
| 7 | **Requirements Traceability Matrix** | `docs/Requirements_Traceability_Matrix.xlsx`, `docs/Requirements_Traceability_Matrix.csv` | Bidirectional mapping of `REQ-01`–`REQ-12` across all modules to `TC-SEL-01..06`, `TC-CYP-01`, and `JM-01..03` (100% `PASS`) |
| 8 | **Jenkins CI/CD Pipeline** | `Jenkinsfile` | Declarative pipeline running Selenium (headless), Cypress, and JMeter smoke + HTML dashboard report with artifact archiving and `publishHTML` |

## Prerequisites

- **Java 17+** & **Maven 3.9+** (with Google Chrome installed)
- **Node.js 18+** & **npm**
- **Apache JMeter 5.6+** (`brew install jmeter`)

## Local Execution Commands

### 1. Selenium POM Suite (6 TestNG Tests)
```bash
cd selenium-pom-framework
mvn clean test                   # Headed Chrome
mvn clean test -Dheadless=true   # Headless Chrome (CI mode)
```
Reports & logs are generated at `target/reports/ExtentReport.html`, `target/logs/automation.log`, and `target/screenshots/` (on failure).

### 2. Cypress E2E & XHR Suite
```bash
cd cypress-e2e
npm install
unset ELECTRON_RUN_AS_NODE && npx cypress run
```

### 3. Apache JMeter Performance Plans
```bash
cd jmeter-performance

# Quick non-GUI smoke validation
jmeter -n -t test-plans/01_Catalogue_Search_Load.jmx -Jthreads=2 -Jduration=10 -l results/smoke.jtl

# Smoke run with HTML dashboard report (override -Jhost with an active PrestaShop host)
rm -rf results/html-report && mkdir -p results
jmeter -n -t test-plans/01_Catalogue_Search_Load.jmx -Jhost=demo.prestashop.com -Jthreads=5 -Jrampup=5 -Jduration=15 -l results/load.jtl -e -o results/html-report

# Full Spike & Soak plans
jmeter -n -t test-plans/02_Product_AddToCart_Spike.jmx -l results/spike.jtl
jmeter -n -t test-plans/03_Mixed_Checkout_Soak.jmx -l results/soak.jtl
```

## Repository Structure

```text
prestashop-qa-suite/
├── Jenkinsfile
├── README.md
├── .gitignore
├── selenium-pom-framework/   # Deliverable 1, 4 & 5 (POM + TestNG + ExtentReports + Log4j2)
├── cypress-e2e/              # Deliverable 2 (Cypress E2E + XHR interception)
├── jmeter-performance/       # Deliverable 3 (Load, Spike & Soak .jmx plans + CSV data)
└── docs/                     # Deliverables 6 & 7 (Defect Report & RTM in .xlsx and .csv)
```
