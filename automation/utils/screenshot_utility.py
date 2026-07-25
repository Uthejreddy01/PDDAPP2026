import os
from datetime import datetime
from automation.config.config import SCREENSHOTS_DIR
from automation.utils.logger import logger

class ScreenshotUtility:
    @staticmethod
    def capture_screenshot(driver, test_id: str, suffix: str = "failure") -> str:
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S_%f")[:19]
        filename = f"{test_id}_{suffix}_{timestamp}.png"
        filepath = os.path.join(SCREENSHOTS_DIR, filename)
        
        try:
            driver.save_screenshot(filepath)
            logger.info(f"Screenshot captured: {filepath}")
            return filepath
        except Exception as e:
            logger.error(f"Failed to capture screenshot for {test_id}: {e}")
            return ""

    @staticmethod
    def get_browser_logs(driver) -> list:
        try:
            logs = driver.get_log("browser")
            return [f"[{log['level']}] {log['message']}" for log in logs]
        except Exception:
            return []
