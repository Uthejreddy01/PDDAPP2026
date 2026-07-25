import sys
import os

# Ensure project root is in sys.path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))

import pytest
import time

from automation.utils.driver_factory import DriverFactory
from automation.utils.screenshot_utility import ScreenshotUtility
from automation.utils.logger import logger

# Store results for report generators
pytest_results = []

@pytest.fixture(scope="function")
def driver(request):
    driver_instance = DriverFactory.create_driver()
    yield driver_instance
    
    # Capture failure screenshot if test failed
    if hasattr(request.node, "rep_call") and request.node.rep_call.failed:
        test_id = request.node.callspec.params.get("test_id", request.node.name) if hasattr(request.node, "callspec") else request.node.name
        ScreenshotUtility.capture_screenshot(driver_instance, test_id)
        
    try:
        driver_instance.quit()
    except Exception:
        pass

@pytest.hookimpl(tryfirst=True, hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    rep = outcome.get_result()
    setattr(item, "rep_" + rep.when, rep)
    
    if rep.when == "call":
        test_id = item.callspec.params.get("test_id", item.name) if hasattr(item, "callspec") else item.name
        test_name = item.callspec.params.get("test_name", item.name) if hasattr(item, "callspec") else item.name
        priority = item.callspec.params.get("priority", "Medium") if hasattr(item, "callspec") else "Medium"
        
        # Module derivation
        module = "General"
        if "test_auth" in item.nodeid: module = "Authentication"
        elif "test_authorization" in item.nodeid: module = "Authorization"
        elif "test_navigation" in item.nodeid: module = "Navigation"
        elif "test_ui_validation" in item.nodeid: module = "UI Validation"
        elif "test_forms" in item.nodeid: module = "Forms"
        elif "test_crud" in item.nodeid: module = "CRUD Operations"
        elif "test_input_validation" in item.nodeid: module = "Input Validation"
        elif "test_error_handling" in item.nodeid: module = "Error Handling"
        elif "test_session" in item.nodeid: module = "Session Management"
        elif "test_file_upload" in item.nodeid: module = "File Upload"
        elif "test_accessibility" in item.nodeid: module = "Accessibility"
        elif "test_responsive" in item.nodeid: module = "Responsive Design"
        elif "test_performance" in item.nodeid: module = "Performance Smoke Tests"
        elif "test_regression" in item.nodeid: module = "Regression"

        status = "PASSED"
        error_msg = ""
        if rep.failed:
            status = "FAILED"
            error_msg = str(rep.longreprtext).split('\n')[-1] if rep.longreprtext else "Assertion Error"
        elif rep.skipped:
            status = "SKIPPED"

        pytest_results.append({
            "id": test_id,
            "module": module,
            "name": test_name,
            "status": status,
            "duration": round(rep.duration, 3),
            "priority": priority,
            "error": error_msg
        })
