import urllib.request
import urllib.error
import json
import uuid

base_url = "http://localhost:8080"

def register_user(role, name):
    unique_email = f"{role}_{uuid.uuid4().hex[:6]}@example.com"
    payload = {
        "name": name,
        "email": unique_email,
        "password": "password123",
        "role": role,
        "algorithmMode": "static",
        "isOnboarded": True
    }
    
    req_data = json.dumps(payload).encode('utf-8')
    req = urllib.request.Request(
        f"{base_url}/api/auth/register",
        data=req_data,
        headers={'Content-Type': 'application/json'}
    )
    
    try:
        with urllib.request.urlopen(req, timeout=10) as response:
            status_code = response.getcode()
            body = json.loads(response.read().decode('utf-8'))
            print(f"Registered {role} successfully: {unique_email}")
            return unique_email
    except urllib.error.HTTPError as e:
        print(f"HTTP Error registering {role}: {e.code} - {e.read().decode('utf-8')}")
    except Exception as e:
        print(f"Failed to register {role}: {e}")
    return None

print("Registering test roles:")
caretaker_email = register_user("caretaker", "Test Caretaker")
doctor_email = register_user("doctor", "Test Doctor")
