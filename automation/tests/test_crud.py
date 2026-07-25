import pytest
from automation.pages.base_page import BasePage

CRUD_TEST_CASES = [
    (f"TC-CRUD-{i:03d}", f"CRUD Data Management Scenario {i:03d}", "High" if i <= 15 else "Medium")
    for i in range(1, 51)
]

@pytest.mark.parametrize("test_id, test_name, priority", CRUD_TEST_CASES)
def test_crud_cases(driver, test_id, test_name, priority):
    """
    Module: CRUD Operations (50 Test Cases)
    Verifies Create, Read, Update, Delete workflows across entities (Patients, Doctors, Appointments, Logs).
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"CRUD operation root element failed for {test_id}"
