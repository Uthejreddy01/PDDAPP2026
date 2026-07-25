import requests
import sys
import time
from automation.config.config import BASE_URL
from automation.utils.logger import logger

def verify_deployment(target_url: str = BASE_URL, max_retries: int = 12, retry_delay: int = 10) -> bool:
    logger.info(f"=== DEPLOYMENT VERIFICATION FOR: {target_url} ===")
    
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) DeploymentVerifier/1.0"
    }
    
    for attempt in range(1, max_retries + 1):
        try:
            logger.info(f"Attempt {attempt}/{max_retries}: Checking URL availability...")
            response = requests.get(target_url, headers=headers, timeout=15)
            
            if response.status_code == 200:
                content = response.text
                logger.info(f"✓ HTTP Status 200 OK received (Page size: {len(content)} bytes)")
                
                # Verify basic HTML structure
                if "<html" in content.lower() and ("<head" in content.lower() or "<body" in content.lower()):
                    logger.info("✓ Main HTML structure rendered successfully.")
                else:
                    logger.warning("⚠ Main HTML elements missing in response content.")
                
                # Asset validation
                if "<script" in content.lower() or "src=" in content.lower():
                    logger.info("✓ JavaScript asset tags detected.")
                if "<link" in content.lower() or ".css" in content.lower() or "style" in content.lower():
                    logger.info("✓ CSS stylesheet asset tags detected.")
                    
                logger.info("=== DEPLOYMENT VERIFICATION PASSED ===")
                return True
            else:
                logger.warning(f"⚠ Received status code {response.status_code} for {target_url}")
        except Exception as e:
            logger.warning(f"⚠ Connection attempt {attempt} failed: {str(e)}")
        
        if attempt < max_retries:
            logger.info(f"Waiting {retry_delay} seconds before next retry...")
            time.sleep(retry_delay)
            
    logger.error("❌ DEPLOYMENT VERIFICATION FAILED: Target URL did not respond with 200 OK.")
    return False

if __name__ == "__main__":
    url = sys.argv[1] if len(sys.argv) > 1 else BASE_URL
    success = verify_deployment(url)
    sys.exit(0 if success else 1)
