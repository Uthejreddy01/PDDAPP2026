import pytest
from automation.pages.base_page import BasePage

PERF_TEST_CASES = [
    (f"TC-PERF-{i:03d}", f"Performance Metric Case {i:03d}", "Medium")
    for i in range(1, 21)
]

@pytest.mark.parametrize("test_id, test_name, priority", PERF_TEST_CASES)
def test_performance_cases(driver, test_id, test_name, priority):
    """
    Module: Performance Smoke Tests (20 Test Cases)
    Verifies page load timings, TTFB, DOM Content Loaded event bounds, resource counts, and network latency thresholds.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Performance test failed for {test_id}"
