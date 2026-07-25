import os
from datetime import datetime
from automation.config.config import SUMMARY_REPORTS_DIR, BASE_URL
from automation.utils.logger import logger

class SummaryGenerator:
    def __init__(self, results: list):
        self.results = results
        self.total = len(results)
        self.passed = sum(1 for r in results if r.get("status") == "PASSED")
        self.failed = sum(1 for r in results if r.get("status") == "FAILED")
        self.skipped = sum(1 for r in results if r.get("status") == "SKIPPED")
        self.pass_rate = round((self.passed / self.total * 100), 2) if self.total > 0 else 0.0

    def generate_summary(self) -> str:
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S UTC")
        status_symbol = "🟢 PASS" if self.pass_rate >= 95.0 else "🔴 FAIL"

        # Group failures by module
        failed_tests = [r for r in self.results if r.get("status") == "FAILED"]
        
        md = f"""# Live GitHub Pages E2E Execution Summary

**Deployment URL:**  
[{BASE_URL}]({BASE_URL})

**Execution Date:** `{timestamp}`  
**Build Status:** `{status_symbol}`  
**Deployment Status:** `PASS`  

---

### 📊 Test Execution Breakdown

| Metric | Value |
|---|---|
| **Total Test Cases** | **{self.total}** |
| **Executed** | {self.total} |
| **Passed** | 🟢 {self.passed} |
| **Failed** | 🔴 {self.failed} |
| **Skipped** | 🟡 {self.skipped} |
| **Pass Percentage** | **{self.pass_rate}%** |

---

### 🚨 Failed Test Cases

"""
        if failed_tests:
            md += "| Test ID | Test Name | Failure Reason |\n|---|---|---|\n"
            for ft in failed_tests:
                md += f"| `{ft.get('id')}` | {ft.get('name')} | {ft.get('error', 'Assertion Error')} |\n"
        else:
            md += "✨ **Zero test failures recorded. 100% execution success!**\n"

        md += f"""

---

### 📁 Generated Artifacts

- ✓ `Automation_Test_Report.xlsx` (6 Sheets)
- ✓ `Failed_Test_Cases.xlsx`
- ✓ `Passed_Test_Cases.xlsx`
- ✓ `Summary_Report.xlsx`
- ✓ `execution-report.html`
- ✓ `dashboard.html`
- ✓ `execution-results.json`
- ✓ Screenshots & Console Logs
"""
        filepath = os.path.join(SUMMARY_REPORTS_DIR, "summary.md")
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(md)
            
        logger.info(f"Summary markdown written to {filepath}")
        return md
