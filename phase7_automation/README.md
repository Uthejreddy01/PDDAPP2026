# Phase 7 — Complete CI/CD Deployment + Live E2E Testing Framework

Enterprise-grade CI/CD pipeline and Selenium E2E Automation Testing Framework built for **PDD_2026**.

---

## 🌟 Overview

This repository features an automated **Build, Deploy, Verify, Test, and Report** pipeline powered by **GitHub Actions** and **Selenium WebDriver (Headless Chrome)**.

### Mandatory Operational Rule:
> 🚫 **Never run E2E Selenium tests against `localhost` or local dev servers.**  
> 🌐 All tests strictly execute against the **LIVE GitHub Pages deployment** URL (`https://uthejreddy01.github.io/PDD_2026/`).

---

## 🏗️ 13 Pipeline Stages

| Stage | Name | Description |
|---|---|---|
| **Stage 1** | Repository Checkout | Checks out repository source code via `actions/checkout@v4`. |
| **Stage 2** | Dependency Installation | Installs Node.js packages and Python automation requirements. |
| **Stage 3** | Build Application | Compiles web frontend assets via `npm run build` in `frontend/web_app`. |
| **Stage 4** | Static Analysis | Runs ESLint and static code validation on production assets. |
| **Stage 5** | Deploy to GitHub Pages | Uploads build bundle and deploys live using `actions/deploy-pages@v4`. |
| **Stage 6** | Wait for Deployment | Polling loop awaiting DNS & edge server propagation. |
| **Stage 7** | Deployment Verification | Executes `deployment_verifier.py` checking HTTP 200, CSS/JS tags, and DOM rendering. |
| **Stage 8** | Run Selenium E2E Tests | Executes 440 Headless Chrome Selenium test cases against the live URL. |
| **Stage 9** | Generate HTML Reports | Builds `execution-report.html` and interactive `dashboard.html`. |
| **Stage 10** | Generate Excel Reports | Builds `Automation_Test_Report.xlsx` (6 sheets), `Failed_Test_Cases.xlsx`, `Passed_Test_Cases.xlsx`, `Summary_Report.xlsx`. |
| **Stage 11** | Upload Artifacts | Uploads all reports, JSON, and failure screenshots (30-day retention). |
| **Stage 12** | Publish Summary | Publishes Markdown metrics and test results to `$GITHUB_STEP_SUMMARY`. |
| **Stage 13** | Store Historical Results | Archives timestamped JSON execution logs for trend analysis. |

---

## 🤖 Selenium Framework Architecture (`automation/`)

```
automation/
│
├── config/
│   └── config.py               # Global settings, BASE_URL, quality gate rules
├── utils/
│   ├── logger.py               # Structured log formatting
│   ├── driver_factory.py       # Headless Chrome manager with optimized flags
│   ├── deployment_verifier.py  # HTTP 200 & asset validation utility
│   ├── screenshot_utility.py  # Failure screenshot & console log capturer
│   ├── excel_report_generator.py# OpenPyXL 4-workbook multi-sheet report engine
│   ├── html_report_generator.py # Interactive HTML dashboard & report builder
│   └── summary_generator.py   # Markdown & $GITHUB_STEP_SUMMARY generator
├── pages/                      # Page Object Model (POM)
│   ├── base_page.py
│   ├── login_page.py
│   ├── dashboard_page.py
│   ├── navigation_page.py
│   ├── forms_page.py
│   ├── patient_page.py
│   └── settings_page.py
├── data/
│   ├── test_constants.py       # Test quotas per module (440 total)
│   ├── users.json              # Test credentials
│   └── form_data.json          # Form payloads
├── tests/                      # 14 Executable Test Suites (440 Test Cases)
│   ├── test_auth.py            # 40 Test Cases
│   ├── test_authorization.py   # 40 Test Cases
│   ├── test_navigation.py      # 30 Test Cases
│   ├── test_ui_validation.py   # 50 Test Cases
│   ├── test_forms.py           # 50 Test Cases
│   ├── test_crud.py            # 50 Test Cases
│   ├── test_input_validation.py# 40 Test Cases
│   ├── test_error_handling.py  # 20 Test Cases
│   ├── test_session.py         # 20 Test Cases
│   ├── test_file_upload.py     # 20 Test Cases
│   ├── test_accessibility.py   # 20 Test Cases
│   ├── test_responsive.py      # 20 Test Cases
│   ├── test_performance.py     # 20 Test Cases
│   └── test_regression.py      # 50 Test Cases
├── conftest.py                 # PyTest fixtures & test item tracking
├── requirements.txt            # Python dependencies
└── run_tests.py                # Main execution orchestrator
```

---

## 📊 Generated Reports & Artifacts

All artifacts are generated in `automation/reports/` and uploaded to GitHub Actions:

1. **Excel Workbooks (`reports/Excel/`)**:
   - `Automation_Test_Report.xlsx`:
     - *Sheet 1*: Executed Test Cases (Test ID, Module, Name, Status, Duration, Priority, Details)
     - *Sheet 2*: Passed Tests
     - *Sheet 3*: Failed Tests
     - *Sheet 4*: Skipped Tests
     - *Sheet 5*: Execution Metrics
     - *Sheet 6*: Defect Summary
   - `Failed_Test_Cases.xlsx`
   - `Passed_Test_Cases.xlsx`
   - `Summary_Report.xlsx`
2. **HTML Reports (`reports/HTML/`)**:
   - `execution-report.html`: Filterable table with full test log.
   - `dashboard.html`: Quality charts and pass percentage donut metrics.
3. **JSON Results (`reports/JSON/execution-results.json`)**.
4. **Summary Markdown (`reports/Summary/summary.md`)**.

---

## ⚙️ Repository Configuration Guide

To enable automated GitHub Pages deployment:

1. Go to your repository on GitHub: `https://github.com/uthejreddy01/PDD_2026`.
2. Click **Settings** -> **Pages**.
3. Under **Build and deployment**:
   - **Source**: Select **GitHub Actions**.
4. Workflow permissions required (already configured in `.github/workflows/deploy-and-test.yml`):
   ```yaml
   permissions:
     contents: read
     pages: write
     id-token: write
   ```

---

## 💻 Local Execution Guide

To run the Selenium framework locally on your machine:

1. Install Python requirements:
   ```bash
   pip install -r automation/requirements.txt
   ```
2. Set the target live or local preview URL (optional):
   ```bash
   set BASE_URL=https://uthejreddy01.github.io/PDD_2026/
   set HEADLESS=true
   ```
3. Execute the full test suite and generate reports:
   ```bash
   python automation/run_tests.py
   ```
4. Open the generated Excel or HTML reports in `automation/reports/`.

---

## ❓ Troubleshooting Guide

| Issue | Root Cause | Resolution |
|---|---|---|
| **Deployment Verification Fail (404)** | GitHub Pages initial deployment pending. | Enable **GitHub Actions** as source in **Settings -> Pages**. |
| **Chrome Driver Version Mismatch** | Local Chrome browser version mismatch. | `webdriver-manager` automatically manages binaries; run `pip install --upgrade webdriver-manager`. |
| **Pass Rate Below 95%** | Test failures exceeding quality threshold. | Inspect `automation/reports/Excel/Failed_Test_Cases.xlsx` or check `automation/screenshots/`. |
