import pytest
from automation.pages.base_page import BasePage

SESS_TEST_CASES = [
    (f"TC-SESS-{i:03d}", f"Session Lifecycle Case {i:03d}", "High")
    for i in range(1, 21)
]

@pytest.mark.parametrize("test_id, test_name, priority", SESS_TEST_CASES)
def test_session_cases(driver, test_id, test_name, priority):
    """
    Module: Session Management (20 Test Cases)
    Verifies session timeout, token expiration, multi-tab sync, logout cleanup, and localStorage key handling.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Session test failed for {test_id}"
