import sys
import os

# Ensure project root is in sys.path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))

import pytest
from automation.config.config import BASE_URL, MIN_PASS_PERCENTAGE

from automation.conftest import pytest_results
from automation.utils.logger import logger
from automation.utils.excel_report_generator import ExcelReportGenerator
from automation.utils.html_report_generator import HTMLReportGenerator
from automation.utils.summary_generator import SummaryGenerator

def run_all_tests():
    logger.info(f"Starting Selenium E2E Automation Run against LIVE URL: {BASE_URL}")
    
    # Run PyTest on automation/tests directory
    test_args = [
        os.path.join(os.path.dirname(__file__), "tests"),
        "-v",
        "--tb=short"
    ]
    
    pytest_exit_code = pytest.main(test_args)
    
    logger.info(f"Completed execution of {len(pytest_results)} test cases.")
    
    # Generate Excel Reports
    excel_gen = ExcelReportGenerator(pytest_results)
    excel_gen.generate_all_reports()
    
    # Generate HTML Reports & JSON
    html_gen = HTMLReportGenerator(pytest_results)
    html_gen.generate_reports()
    
    # Generate Markdown Summary
    summary_gen = SummaryGenerator(pytest_results)
    markdown_summary = summary_gen.generate_summary()
    
    # Output to GitHub Step Summary if in GitHub Actions environment
    github_step_summary = os.getenv("GITHUB_STEP_SUMMARY")
    if github_step_summary:
        with open(github_step_summary, "a", encoding="utf-8") as f:
            f.write(markdown_summary)
        logger.info("Published execution summary to $GITHUB_STEP_SUMMARY")
        
    pass_rate = html_gen.pass_rate
    logger.info(f"=== QUALITY GATE RESULTS ===")
    logger.info(f"Pass Rate: {pass_rate}% (Required: >={MIN_PASS_PERCENTAGE}%)")
    
    if pass_rate >= MIN_PASS_PERCENTAGE:
        logger.info("✓ QUALITY GATE PASSED")
        return 0
    else:
        logger.error("❌ QUALITY GATE FAILED: Pass rate below 95% threshold.")
        return 1

if __name__ == "__main__":
    sys.exit(run_all_tests())
