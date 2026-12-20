package com.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App {

    private static final String DATABASE = "myFirstDataBase";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    // Kept in a field so the level we set is not lost.
    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        // Hibernate logs many INFO and WARN lines. Show only errors, so the printouts are easy to read.
        HIBERNATE_LOG.setLevel(Level.SEVERE);

        String password = readPassword(args);

        // try-with-resources closes the sessions and the factory, also when something fails.
        try (SessionFactory factory = getSessionFactory(password)) {
            System.out.println("Connected to MySQL, database " + DATABASE + ".");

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
        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            System.err.println("The program stopped: " + root.getMessage());
            System.err.println("If this is a connection problem, check that MySQL is running on localhost:3306"
                    + " and that the password is correct.");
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
            char[] typed = console.readPassword(question);
            return typed == null ? "" : new String(typed);
        }
        // No terminal (for example the Run window of IntelliJ): read a normal line.
        System.out.print(question);
        Scanner in = new Scanner(System.in);
        return in.hasNextLine() ? in.nextLine() : "";
    }

    private static SessionFactory getSessionFactory(String password) throws SQLException {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.password", password);

        // All the entity classes are added here.
        configuration.addAnnotatedClass(Student.class);
        configuration.addAnnotatedClass(Lecturer.class);
        configuration.addAnnotatedClass(Course.class);
        configuration.addAnnotatedClass(Lesson.class);

        dropOldDatabase(configuration);

        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();
        return configuration.buildSessionFactory(serviceRegistry);
    }

    // The database name is fixed by the lab, so tables of another program may be left in it
    // and clash with ours. The old database is deleted here. The MySQL driver creates an empty
    // one when Hibernate connects (createDatabaseIfNotExist=true in the URL).
    private static void dropOldDatabase(Configuration configuration) throws SQLException {
        String url = configuration.getProperty("hibernate.connection.url");
        String user = configuration.getProperty("hibernate.connection.username");
        String password = configuration.getProperty("hibernate.connection.password");
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP DATABASE IF EXISTS " + DATABASE);
        }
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
            session.save(levi);
            session.save(cohen);
            session.save(mizrahi);
            session.flush();

            // 4 courses, each with one lecturer (Levi runs two of them)
            Course softwareEng = new Course("Software Engineering", 3140, 4, levi);
            Course oop = new Course("Object-Oriented Programming", 1120, 3, levi);
            Course algorithms = new Course("Algorithms", 2410, 4, cohen);
            Course databases = new Course("Databases", 2050, 3, mizrahi);
            Course[] courses = {softwareEng, oop, algorithms, databases};
            for (Course c : courses) {
                session.save(c);
            }
            session.flush();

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
                session.save(s);
            }
            session.flush();   // also writes the rows of the link table student_course

            // 12 lessons: 3 per course, one week apart, starting Monday 4/1/2027
            String[] rooms = {"Room 101", "Room 202", "Lab 3"};
            for (int c = 0; c < courses.length; c++) {
                for (int week = 0; week < 3; week++) {
                    LocalDateTime when = LocalDateTime.of(2027, 1, 4, 10 + 2 * c, 0).plusWeeks(week);
                    session.save(new Lesson(when, 2, rooms[week], courses[c]));
                }
            }
            session.flush();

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
