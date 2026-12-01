Employee Management System (Lab 7)
==================================

Group Members
-------------
Beshoy Sameh         10109
Daniel Ashraf        9874
Toqa Elsaqqa         10147
Mina Hany            10282


Description
-----------
This is a Java Swing application for managing employees and departments in a company.
The user logs in and then can add, view, update, delete and search employees, and also
add or remove departments.

There are two types of employees:
- Full-Time: salary = basic salary + bonus
- Part-Time: salary = hourly rate * hours worked

All data is saved in files, so it is still there when the program is opened again.


Login
-----
Username: admin
Password: admin123


How to Compile and Run
----------------------
We used Java 11 or newer.

Using NetBeans:
    Open the Lab-7 folder as a project and press Run.

Using Maven:
    mvn package
    java -jar target/employee-management-system-1.0.jar

Using javac only:
    javac -d out $(find model src/main/java -name "*.java")
    java -cp out ems.Main

Run it from the Lab-7 folder so it finds the data folder.


Data Files
----------
We used Java serialization to save the data. The files are in the data folder:
- data/employees.dat for employees
- data/departments.dat for departments

If the files are not found (first run), the program starts empty and adds 5 default
departments (IT, Human Resources, Finance, Marketing, Sales).


Other Files
-----------
- UML class diagram: uml/pdf/1-ClassDiagram.pdf (all diagrams are in uml/pdf)
- PlantUML source of each diagram: uml/structure (.uml files)
- Screenshots: docs/screenshots
