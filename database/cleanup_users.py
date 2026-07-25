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
    
    emails = ['mukesh_doc@example.com', 'ravi_patient@example.com']
    
    # Get user IDs
    cur.execute("SELECT id FROM users WHERE email IN %s", (tuple(emails),))
    user_ids = [str(r[0]) for r in cur.fetchall()]
    
    if user_ids:
        print(f"Deleting data for user IDs: {user_ids}")
        
        # Delete from messages
        cur.execute("DELETE FROM messages WHERE sender_id IN %s OR receiver_id IN %s", (tuple(user_ids), tuple(user_ids)))
        print("Deleted from messages")
        
        # Delete from invite_codes
        cur.execute("DELETE FROM invite_codes WHERE doctor_id IN %s", (tuple(user_ids),))
        print("Deleted from invite_codes")
        
        # Delete from exercise_logs (via daily_logs)
        cur.execute("SELECT id FROM daily_logs WHERE user_id IN %s", (tuple(user_ids),))
        daily_log_ids = [str(r[0]) for r in cur.fetchall()]
        if daily_log_ids:
            cur.execute("DELETE FROM exercise_logs WHERE daily_log_id IN %s", (tuple(daily_log_ids),))
            print("Deleted from exercise_logs")
            
        # Delete from daily_logs
        cur.execute("DELETE FROM daily_logs WHERE user_id IN %s", (tuple(user_ids),))
        print("Deleted from daily_logs")
        
        # Clear references in users table first to prevent self-referencing foreign key issues
        cur.execute("UPDATE users SET doctor_id = NULL, caretaker_id = NULL, linked_patient_id = NULL WHERE doctor_id IN %s OR caretaker_id IN %s OR linked_patient_id IN %s", 
                    (tuple(user_ids), tuple(user_ids), tuple(user_ids)))
        
        # Delete from users
        cur.execute("DELETE FROM users WHERE id IN %s", (tuple(user_ids),))
        print("Deleted from users")
        
        conn.commit()
    else:
        print("No users found to delete.")
        
    cur.close()
    conn.close()

if __name__ == '__main__':
    main()
