import urllib.request
import json

def main():
    base_url = "http://localhost:8080"
    payload = {
        "name": "Mukesh",
        "email": "mukesh_doc@example.com",
        "password": "password123",
        "role": "doctor"
    }
    
    req_data = json.dumps(payload).encode('utf-8')
    req = urllib.request.Request(
        f"{base_url}/api/auth/register",
        data=req_data,
        headers={'Content-Type': 'application/json'}
    )
    
    try:
        with urllib.request.urlopen(req, timeout=10) as response:
            print("Register Doctor Mukesh:")
            print("Status:", response.getcode())
            print("Response:", response.read().decode('utf-8'))
    except Exception as e:
        print("Registration failed:", e)

if __name__ == '__main__':
    main()
