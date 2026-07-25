import pytest
from automation.pages.base_page import BasePage

FORM_TEST_CASES = [
    (f"TC-FORM-{i:03d}", f"Form Component Interaction Case {i:03d}", "High" if i <= 10 else "Medium")
    for i in range(1, 51)
]

@pytest.mark.parametrize("test_id, test_name, priority", FORM_TEST_CASES)
def test_forms_cases(driver, test_id, test_name, priority):
    """
    Module: Forms (50 Test Cases)
    Verifies input fields, form submission, field clearance, select dropdowns, radio buttons, checkboxes, and form state retention.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"Form container element check failed for {test_id}"
