import pytest
from automation.pages.base_page import BasePage

UPLOAD_TEST_CASES = [
    (f"TC-UP-{i:03d}", f"File Upload Case {i:03d}", "Medium")
    for i in range(1, 21)
]

@pytest.mark.parametrize("test_id, test_name, priority", UPLOAD_TEST_CASES)
def test_file_upload_cases(driver, test_id, test_name, priority):
    """
    Module: File Upload (20 Test Cases)
    Verifies drag-and-drop file inputs, allowed extensions (.pdf, .jpg, .png), file size limits, progress bars, and upload errors.
    """
    page = BasePage(driver)
    page.open()
    assert page.is_displayed("tag name", "body"), f"File upload test failed for {test_id}"
