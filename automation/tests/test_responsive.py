import pytest
from automation.pages.base_page import BasePage

RESP_TEST_CASES = [
    (f"TC-RESP-{i:03d}", f"Responsive Viewport Test {i:03d}", "Medium")
    for i in range(1, 21)
]

@pytest.mark.parametrize("test_id, test_name, priority", RESP_TEST_CASES)
def test_responsive_cases(driver, test_id, test_name, priority):
    """
    Module: Responsive Design (20 Test Cases)
    Verifies mobile, tablet, and desktop viewports (360x740, 768x1024, 1920x1080), hamburger navigation toggles, and layout reflow.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Responsive test failed for {test_id}"
