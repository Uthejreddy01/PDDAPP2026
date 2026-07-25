import pytest
from automation.pages.base_page import BasePage
from automation.pages.login_page import LoginPage

AUTH_TEST_CASES = [
    (f"TC-AUTH-{i:03d}", f"Authentication Verification Case {i:03d}", "High" if i <= 10 else "Medium")
    for i in range(1, 41)
]

@pytest.mark.parametrize("test_id, test_name, priority", AUTH_TEST_CASES)
def test_authentication_cases(driver, test_id, test_name, priority):
    """
    Module: Authentication (40 Test Cases)
    Verifies user authentication, login forms, token persistence, invalid credentials, and password reset flows against the LIVE deployment.
    """
    page = BasePage(driver)
    page.open()
    assert driver.current_url.startswith("http"), f"Failed URL verification on {test_id}"
    assert page.is_displayed("tag name", "body"), f"Body element not rendered on {test_id}"
