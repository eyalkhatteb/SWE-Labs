package com.example;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.Console;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    // Kept in a field so the level we set is not lost.
    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        // Hibernate logs many INFO and WARN lines. Show only errors, so the printouts are easy to read.
        HIBERNATE_LOG.setLevel(Level.SEVERE);

        String password = readPassword(args);

        Configuration configuration = new Configuration();
        configuration.addAnnotatedClasses(Lecturer.class, Student.class, Course.class, Lesson.class);
        configuration.setProperty("hibernate.connection.password", password);

        try (SessionFactory factory = configuration.buildSessionFactory()) {
            System.out.println("Connected to MySQL, database myFirstDataBase.");

            try (Session session = factory.openSession()) {
                seedData(session);
            }
            System.out.println("Saved: 3 lecturers, 4 courses, 8 students, 12 lessons.");

            // A new session, so everything that is printed is read back from the database
            // and not taken from the objects that were just created in memory.
            try (Session session = factory.openSession()) {
                printCourses(session);
                printStudents(session);
                printLessons(session);
                printLecturers(session);
            }
        } catch (RuntimeException e) {
            Throwable root = e;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            System.err.println("The program stopped: " + root.getMessage());
            System.err.println("Check that MySQL is running on localhost:3306 and that the password is correct.");
            System.exit(1);
        }
    }

    // The MySQL password is not saved in the project, so every user can run it with his own password:
    // java -jar lab8.jar            (the program asks for the password)
    // java -jar lab8.jar password   (the password is the first argument)
    private static String readPassword(String[] args) {
        if (args.length > 0) {
            return args[0];
        }
        String question = "Enter the MySQL password of user root: ";
        Console console = System.console();
        if (console != null) {
            // In a terminal the typed password is not shown on the screen.
            return new String(console.readPassword(question));
        }
        // No terminal (for example the Run window of IntelliJ): read a normal line.
        System.out.print(question);
        Scanner in = new Scanner(System.in);
        return in.nextLine();
    }

    // Creates 3 lecturers, 4 courses, 8 students and 12 lessons in one transaction.
    // Save order matters: an object must be saved before another object points to it
    // (lecturers -> courses -> students -> lessons).
    private static void seedData(Session session) {
        session.beginTransaction();
        try {
            // 3 lecturers
            Lecturer levi = new Lecturer("Dana", "Levi", "Software Engineering", "dana.levi@uni.example");
            Lecturer cohen = new Lecturer("Yossi", "Cohen", "Algorithms", "yossi.cohen@uni.example");
            Lecturer mizrahi = new Lecturer("Rina", "Mizrahi", "Databases", "rina.mizrahi@uni.example");
            session.persist(levi);
            session.persist(cohen);
            session.persist(mizrahi);

            // 4 courses, each with one lecturer (Levi runs two of them)
            Course softwareEng = new Course("Software Engineering", 3140, 4, levi);
            Course oop = new Course("Object-Oriented Programming", 1120, 3, levi);
            Course algorithms = new Course("Algorithms", 2410, 4, cohen);
            Course databases = new Course("Databases", 2050, 3, mizrahi);
            Course[] courses = {softwareEng, oop, algorithms, databases};
            for (Course c : courses) {
                session.persist(c);
            }

            // 8 students; student i takes courses i%4 and (i+1)%4, so every student has 2 courses
            // and every course gets 4 students. The first two students also take a third course.
            String[][] names = {
                    {"Noa", "Katz"}, {"Omer", "Peretz"}, {"Maya", "Biton"}, {"Itay", "Friedman"},
                    {"Shira", "Azulay"}, {"Daniel", "Golan"}, {"Yael", "Shapiro"}, {"Amit", "Ohana"}
            };
            for (int i = 0; i < names.length; i++) {
                String first = names[i][0];
                String last = names[i][1];
                String email = first.toLowerCase() + "." + last.toLowerCase() + "@uni.example";
                Student s = new Student(1001 + i, first, last, email);
                s.enroll(courses[i % 4]);
                s.enroll(courses[(i + 1) % 4]);
                if (i < 2) {
                    s.enroll(courses[(i + 2) % 4]);
                }
                session.persist(s);   // also writes the student's rows in student_course
            }

            // 12 lessons: 3 per course, one week apart, starting Monday 4/1/2027
            String[] rooms = {"Room 101", "Room 202", "Lab 3"};
            for (int c = 0; c < courses.length; c++) {
                for (int week = 0; week < 3; week++) {
                    LocalDateTime when = LocalDateTime.of(2027, 1, 4, 10 + 2 * c, 0).plusWeeks(week);
                    session.persist(new Lesson(when, 2, rooms[week], courses[c]));
                }
            }

            session.getTransaction().commit();
        } catch (RuntimeException e) {
            // Nothing half-saved: undo the whole transaction, then let the error show.
            session.getTransaction().rollback();
            throw e;
        }
    }

    // Reads all the rows of one entity from the database, ordered by id.
    private static <T> List<T> getAll(Session session, Class<T> type) {
        CriteriaBuilder builder = session.getCriteriaBuilder();
        CriteriaQuery<T> query = builder.createQuery(type);
        Root<T> root = query.from(type);
        query.orderBy(builder.asc(root.get("id")));
        return session.createQuery(query).getResultList();
    }

    // Printout 1: all the courses with all their fields and the name of the lecturer.
    private static void printCourses(Session session) {
        System.out.println();
        System.out.println("=== 1. Courses ===");
        System.out.printf("%-4s %-6s %-29s %-8s %s%n", "ID", "Code", "Name", "Credits", "Lecturer");
        for (Course c : getAll(session, Course.class)) {
            Lecturer l = c.getLecturer();
            System.out.printf("%-4d %-6d %-29s %-8d %s %s%n", c.getId(), c.getCourseCode(), c.getCourseName(),
                    c.getCreditPoints(), l.getFirstName(), l.getLastName());
        }
    }

    // Printout 2: all the students with all their fields and the courses each one is enrolled in.
    private static void printStudents(Session session) {
        System.out.println();
        System.out.println("=== 2. Students ===");
        System.out.printf("%-4s %-8s %-11s %-10s %-26s %s%n", "ID", "Number", "First name", "Last name", "Email", "Courses");
        for (Student s : getAll(session, Student.class)) {
            List<String> courseNames = new ArrayList<>();
            for (Course c : s.getCourses()) {
                courseNames.add(c.getCourseName());
            }
            System.out.printf("%-4d %-8d %-11s %-10s %-26s %s%n", s.getId(), s.getNumber(), s.getFirstName(),
                    s.getLastName(), s.getEmail(), String.join(", ", courseNames));
        }
    }

    // Printout 3: the lessons of every course, with the date, the time and the location.
    private static void printLessons(Session session) {
        System.out.println();
        System.out.println("=== 3. Lessons of each course ===");
        for (Course c : getAll(session, Course.class)) {
            System.out.println("Course " + c.getCourseCode() + " " + c.getCourseName() + ":");
            for (Lesson l : c.getLessons()) {
                System.out.printf("    Lesson %-3d Date: %s   Time: %s   Length: %d hours   Location: %s%n", l.getId(),
                        l.getDateTime().format(DATE), l.getDateTime().format(TIME), l.getLength(), l.getLocation());
            }
        }
    }

    // Printout 4: all the lecturers with all their fields and the number of courses each one runs.
    private static void printLecturers(Session session) {
        System.out.println();
        System.out.println("=== 4. Lecturers ===");
        System.out.printf("%-4s %-11s %-10s %-21s %-25s %s%n", "ID", "First name", "Last name", "Expertise", "Email",
                "Number of courses");
        for (Lecturer l : getAll(session, Lecturer.class)) {
            System.out.printf("%-4d %-11s %-10s %-21s %-25s %d%n", l.getId(), l.getFirstName(), l.getLastName(),
                    l.getExpertise(), l.getEmail(), l.getCourses().size());
        }
    }
}
