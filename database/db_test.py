import sys
import subprocess

try:
    import psycopg2
except ImportError:
    subprocess.check_call([sys.executable, "-m", "pip", "install", "psycopg2-binary", "--quiet"])
    import psycopg2

try:
    conn = psycopg2.connect(
        host="localhost",
        database="oral_rehab_db",
        user="postgres",
        password="9959586364",
        port="5432"
    )
    print("Connection Successful!")
    cur = conn.cursor()
    cur.execute("SELECT tablename FROM pg_catalog.pg_tables WHERE schemaname NOT IN ('pg_catalog', 'information_schema')")
    print("Tables:", cur.fetchall())
    
    cur.execute("SELECT COUNT(*) FROM users")
    print("User count:", cur.fetchone()[0])
    
    cur.close()
    conn.close()
except Exception as e:
    print("Error:", e)
