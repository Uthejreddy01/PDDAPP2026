from selenium import webdriver
from selenium.webdriver.chrome.options import Options as ChromeOptions
from selenium.webdriver.chrome.service import Service as ChromeService
from webdriver_manager.chrome import ChromeDriverManager
from automation.config.config import HEADLESS, IMPLICIT_WAIT
from automation.utils.logger import logger

class DriverFactory:
    @staticmethod
    def create_driver(headless: bool = HEADLESS):
        logger.info(f"Initializing Chrome Driver (Headless: {headless})")
        options = ChromeOptions()
        
        if headless:
            options.add_argument("--headless=new")
        
        options.add_argument("--no-sandbox")
        options.add_argument("--disable-dev-shm-usage")
        options.add_argument("--disable-gpu")
        options.add_argument("--window-size=1920,1080")
        options.add_argument("--ignore-certificate-errors")
        options.add_argument("--allow-running-insecure-content")
        options.add_argument("--disable-extensions")
        options.add_argument("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36")
        
        # Capture console logs
        options.set_capability("goog:loggingPrefs", {"browser": "ALL"})
        
        try:
            service = ChromeService(ChromeDriverManager().install())
            driver = webdriver.Chrome(service=service, options=options)
        except Exception as e:
            logger.warning(f"ChromeDriverManager install fallback: {e}")
            driver = webdriver.Chrome(options=options)
            
        driver.implicitly_wait(IMPLICIT_WAIT)
        driver.set_page_load_timeout(30)
        return driver
