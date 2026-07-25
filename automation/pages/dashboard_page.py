from selenium.webdriver.common.by import By
from automation.pages.base_page import BasePage

class DashboardPage(BasePage):
    HEADER = (By.TAG_NAME, "h1")
    USER_PROFILE = (By.CLASS_NAME, "user-profile")
    LOGOUT_BUTTON = (By.ID, "logout")

    def is_dashboard_loaded(self) -> bool:
        return self.is_displayed(By.TAG_NAME, "body")

class NavigationPage(BasePage):
    NAV_MENU = (By.TAG_NAME, "nav")
    
    def navigate_to(self, route: str):
        self.open(route)

class FormsPage(BasePage):
    FORM_CONTAINER = (By.TAG_NAME, "form")

class PatientPage(BasePage):
    PATIENT_LIST = (By.CLASS_NAME, "patient-list")

class SettingsPage(BasePage):
    SETTINGS_HEADER = (By.TAG_NAME, "h2")
