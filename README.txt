SETUP
1. Install JDK 17+, Maven, MySQL Server (+ Workbench).
2. Run sql/schema.sql in MySQL Workbench.
3. Edit src/main/java/com/traffic/DB.java -> set your MySQL password.
4. In the project folder run:  mvn clean javafx:run
Logins: admin/admin123 (full access), officer/officer123 (cannot delete vehicles)
