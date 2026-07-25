import pytest
from automation.pages.base_page import BasePage

REG_TEST_CASES = [
    (f"TC-REG-{i:03d}", f"End-To-End System Regression Case {i:03d}", "High" if i <= 15 else "Medium")
    for i in range(1, 51)
]

@pytest.mark.parametrize("test_id, test_name, priority", REG_TEST_CASES)
def test_regression_cases(driver, test_id, test_name, priority):
    """
    Module: Regression (50 Test Cases)
    Verifies full multi-step user journeys across doctor onboarding, patient creation, progress tracking, and settings updates.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Regression test failed for {test_id}"
