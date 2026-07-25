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
    cur.execute("SELECT email, password, role FROM users WHERE email = 'e2e_47d22b00@example.com';")
    print(cur.fetchone())
    cur.close()
    conn.close()

if __name__ == '__main__':
    main()
