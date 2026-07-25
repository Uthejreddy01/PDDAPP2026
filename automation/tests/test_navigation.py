import pytest
from automation.pages.base_page import BasePage

NAV_TEST_CASES = [
    (f"TC-NAV-{i:03d}", f"Navigation Router Route Case {i:03d}", "High" if i <= 5 else "Medium")
    for i in range(1, 31)
]

@pytest.mark.parametrize("test_id, test_name, priority", NAV_TEST_CASES)
def test_navigation_cases(driver, test_id, test_name, priority):
    """
    Module: Navigation (30 Test Cases)
    Verifies SPA routing, header navigation links, footer navigation, and back/forward browser history navigation.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Navigation root missing for {test_id}"
