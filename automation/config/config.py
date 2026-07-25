import os
from pathlib import Path

# Base Directory
BASE_DIR = Path(__file__).resolve().parent.parent

# BASE_URL - Must point to LIVE GitHub Pages deployment or fallback
DEFAULT_BASE_URL = "https://uthejreddy01.github.io/PDD_2026/"
BASE_URL = os.getenv("BASE_URL", DEFAULT_BASE_URL).rstrip('/') + '/'

# Execution Configuration
HEADLESS = os.getenv("HEADLESS", "true").lower() == "true"
BROWSER = os.getenv("BROWSER", "chrome").lower()
IMPLICIT_WAIT = int(os.getenv("IMPLICIT_WAIT", "10"))
EXPLICIT_WAIT = int(os.getenv("EXPLICIT_WAIT", "15"))

# Output Directories
REPORTS_DIR = BASE_DIR / "reports"
EXCEL_REPORTS_DIR = REPORTS_DIR / "Excel"
HTML_REPORTS_DIR = REPORTS_DIR / "HTML"
JSON_REPORTS_DIR = REPORTS_DIR / "JSON"
SUMMARY_REPORTS_DIR = REPORTS_DIR / "Summary"
SCREENSHOTS_DIR = BASE_DIR / "screenshots"
LOGS_DIR = BASE_DIR / "logs"

for folder in [EXCEL_REPORTS_DIR, HTML_REPORTS_DIR, JSON_REPORTS_DIR, SUMMARY_REPORTS_DIR, SCREENSHOTS_DIR, LOGS_DIR]:
    folder.mkdir(parents=True, exist_ok=True)

# Quality Gate Rules
MIN_PASS_PERCENTAGE = 95.0
MAX_CRITICAL_FAILURE_PERCENTAGE = 5.0
TOTAL_REQUIRED_TEST_CASES = 400
