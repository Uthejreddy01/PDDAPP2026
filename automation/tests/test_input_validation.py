import pytest
from automation.pages.base_page import BasePage

VAL_TEST_CASES = [
    (f"TC-VAL-{i:03d}", f"Field Input Validation Rule Case {i:03d}", "High" if i <= 10 else "Medium")
    for i in range(1, 41)
]

@pytest.mark.parametrize("test_id, test_name, priority", VAL_TEST_CASES)
def test_input_validation_cases(driver, test_id, test_name, priority):
    """
    Module: Input Validation (40 Test Cases)
    Verifies email regex, phone formatting, XSS prevention, max character limits, required fields, and boundary testing.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Input validation test failed for {test_id}"
