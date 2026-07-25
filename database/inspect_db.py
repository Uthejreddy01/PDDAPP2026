import psycopg2

def main():
    conn = psycopg2.connect(
        host='localhost',
        database='oral_rehab_db',
        user='postgres',
        password='9959586364',
        port='5432'
    )
    cur = conn.cursor()
    
    # List tables
    cur.execute("SELECT tablename FROM pg_catalog.pg_tables WHERE schemaname = 'public'")
    tables = [r[0] for r in cur.fetchall()]
    print("Tables in public schema:", tables)
    
    for table in tables:
        cur.execute(f"SELECT column_name, data_type FROM information_schema.columns WHERE table_name = '{table}'")
        cols = cur.fetchall()
        print(f"\nTable: {table}")
        for col in cols:
            print(f"  - {col[0]}: {col[1]}")
            
    cur.close()
    conn.close()

if __name__ == '__main__':
    main()
