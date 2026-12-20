# Lab 8 - ORM with Hibernate

A small university database (students, lecturers, courses, lessons) built with Hibernate 5 and MySQL.

## What it does
1. Connects to MySQL on `localhost:3306` as user `root` and uses the database `myFirstDataBase`.
   An old database with this name is deleted first and an empty one is created, so old tables cannot clash with ours.
2. Hibernate builds the tables from the entity classes: `lecturers`, `courses`, `students`, `lessons` and the link table `student_course`.
3. Saves 3 lecturers, 4 courses, 8 students and 12 lessons.
4. Prints four lists: the courses, the students with their courses, the lessons of each course, and the lecturers with their number of courses.

## Run
Java 11 or newer and a running MySQL server are needed.

```
mvn package
java -jar target/lab8.jar
```

The program asks for the MySQL password of `root`. The password can also be given as the first argument:

```
java -jar target/lab8.jar myPassword
```

## Files
- `src/main/java/com/example/` - `App` (main, seed data, printouts) and the entities `Student`, `Lecturer`, `Course`, `Lesson`
- `src/main/resources/hibernate.properties` - the connection settings (without the password)
