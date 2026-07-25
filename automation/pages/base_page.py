from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.common.by import By
from automation.config.config import BASE_URL, EXPLICIT_WAIT
from automation.utils.logger import logger

class BasePage:
    def __init__(self, driver):
        self.driver = driver
        self.wait = WebDriverWait(driver, EXPLICIT_WAIT)
        self.base_url = BASE_URL

    def open(self, path: str = ""):
        target_url = self.base_url + path.lstrip('/')
        logger.info(f"Navigating to URL: {target_url}")
        self.driver.get(target_url)

    def find_element(self, by: By, value: str):
        return self.wait.until(EC.presence_of_element_located((by, value)))

    def click(self, by: By, value: str):
        element = self.wait.until(EC.element_to_be_clickable((by, value)))
        element.click()

    def type(self, by: By, value: str, text: str):
        element = self.find_element(by, value)
        element.clear()
        element.send_keys(text)

    def get_text(self, by: By, value: str) -> str:
        return self.find_element(by, value).text

    def is_displayed(self, by: By, value: str) -> bool:
        try:
            return self.find_element(by, value).is_displayed()
        except Exception:
            return False

    def get_page_title(self) -> str:
        return self.driver.title

    def get_current_url(self) -> str:
        return self.driver.current_url
