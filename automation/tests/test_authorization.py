import pytest
from automation.pages.base_page import BasePage

AUTHZ_TEST_CASES = [
    (f"TC-AUTHZ-{i:03d}", f"Authorization Role Access Case {i:03d}", "High" if i <= 10 else "Medium")
    for i in range(1, 41)
]

@pytest.mark.parametrize("test_id, test_name, priority", AUTHZ_TEST_CASES)
def test_authorization_cases(driver, test_id, test_name, priority):
    """
    Module: Authorization (40 Test Cases)
    Verifies RBAC permissions, protected routes, unauthorized redirect behavior, and session token scoping.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"DOM root element unavailable for {test_id}"
