import psycopg2

try:
    conn = psycopg2.connect(
        host="localhost",
        database="oral_rehab_db",
        user="postgres",
        password="9959586364",
        port="5432"
    )
    conn.autocommit = True
    cur = conn.cursor()
    
    # Check current columns of the users table
    cur.execute("SELECT column_name, data_type, is_nullable FROM information_schema.columns WHERE table_name = 'users'")
    columns = cur.fetchall()
    print("Current columns in 'users' table:")
    for col in columns:
        print(f" - {col[0]} ({col[1]}), Nullable: {col[2]}")
    
    # 1. Add column is_onboarded if it doesn't exist
    print("Adding 'is_onboarded' column with DEFAULT false...")
    cur.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS is_onboarded BOOLEAN DEFAULT false")
    
    # 2. Update any existing null values to false
    print("Setting existing null 'is_onboarded' values to false...")
    cur.execute("UPDATE users SET is_onboarded = false WHERE is_onboarded IS NULL")
    
    # 3. Make column NOT NULL
    print("Setting NOT NULL constraint on 'is_onboarded'...")
    cur.execute("ALTER TABLE users ALTER COLUMN is_onboarded SET NOT NULL")
    
    # Re-check columns
    cur.execute("SELECT column_name, data_type, is_nullable FROM information_schema.columns WHERE table_name = 'users'")
    columns = cur.fetchall()
    print("\nUpdated columns in 'users' table:")
    for col in columns:
        print(f" - {col[0]} ({col[1]}), Nullable: {col[2]}")
        
    cur.close()
    conn.close()
    print("\nDatabase schema fix completed successfully!")
except Exception as e:
    print("Error during database schema fix:", e)
