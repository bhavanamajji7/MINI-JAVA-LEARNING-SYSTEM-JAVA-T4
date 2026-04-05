import java.sql.*;
import java.util.*;

public class JavaLearningCLI {

    static Scanner sc = new Scanner(System.in);
    static Map<String, String> topics = new LinkedHashMap<>();
    static Map<String, List<Question>> quizzes = new LinkedHashMap<>();
    static final String SCORE_FILE = "scores.txt";
    static String currentUser;

    static class Question {
        String q, a;
        Question(String q, String a) {
            this.q = q;
            this.a = a.toLowerCase();
        }
    }

    public static void main(String[] args) {
        loadTopics();
        loadQuizzes();

        while (true) {
            System.out.println("\n==== JAVA LEARNING SYSTEM ====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) register();
            else if (choice == 2) login();
            else break;
        }
    }

    // ================= DATABASE REGISTER =================

    static void register() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Username: ");
            String u = sc.nextLine();

            PreparedStatement check = con.prepareStatement(
                "SELECT * FROM users WHERE username=?");
            check.setString(1, u);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("User already exists!");
                con.close();
                return;
            }

            System.out.print("Password: ");
            String p = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (username, password) VALUES (?, ?)");
            ps.setString(1, u);
            ps.setString(2, p);
            ps.executeUpdate();

            System.out.println("Registered successfully!");
            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= DATABASE LOGIN =================

    static void login() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Username: ");
            String u = sc.nextLine();
            System.out.print("Password: ");
            String p = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, u);
            ps.setString(2, p);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentUser = u;
                System.out.println("Login successful!");
                learningMenu();
            } else {
                System.out.println("Invalid login!");
            }

            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= MENU =================

    static void learningMenu() {
        while (true) {
            System.out.println("\n==== MENU ====");
            System.out.println("1. View Topics");
            System.out.println("2. View My Scores");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            int c = sc.nextInt();
            sc.nextLine();

            if (c == 1) topicMenu();
            else if (c == 2) viewScores();
            else return;
        }
    }

    static void topicMenu() {
        int i = 1;
        System.out.println("\n==== TOPICS ====");
        for (String t : topics.keySet()) {
            System.out.println(i++ + ". " + t);
        }

        System.out.print("Choose topic: ");
        int c = sc.nextInt();
        sc.nextLine();

        String topic = new ArrayList<>(topics.keySet()).get(c - 1);
        System.out.println("\n--- " + topic + " ---");
        System.out.println(topics.get(topic));

        System.out.print("\nStart Quiz? (yes/no): ");
        if (sc.nextLine().equalsIgnoreCase("yes")) {
            startQuiz(topic);
        }
    }

    // ================= QUIZ =================

    static void startQuiz(String topic) {
        int score = 0;
        int i = 1;

        for (Question q : quizzes.get(topic)) {
            System.out.println("\nQ" + i++ + ": " + q.q);
            System.out.print("Answer: ");
            String ans = sc.nextLine().toLowerCase();
            if (ans.equals(q.a)) score++;
        }

        System.out.println("\nScore: " + score + "/10");
        saveScore(currentUser, topic, score);
    }

    static void saveScore(String user, String topic, int score) {
    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO scores (username, topic, score) VALUES (?, ?, ?)"
        );

        ps.setString(1, user);
        ps.setString(2, topic);
        ps.setInt(3, score);

        ps.executeUpdate();

        System.out.println("Score saved to database!");
        con.close();

    } catch (Exception e) {
        System.out.println("Error saving score: " + e.getMessage());
    }
}

    static void viewScores() {
    System.out.println("\n==== MY SCORES ====");

    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT topic, score FROM scores WHERE username=?"
        );

        ps.setString(1, currentUser);
        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {
            System.out.println("Topic: " + rs.getString("topic") +
                               " | Score: " + rs.getInt("score") + "/10");
            found = true;
        }

        if (!found) {
            System.out.println("No scores yet.");
        }

        con.close();

    } catch (Exception e) {
        System.out.println("Error fetching scores: " + e.getMessage());
    }
}

    // ================= TOPICS =================

    static void loadTopics() {

    topics.put("Java Basics",
        "1. Java is an object-oriented programming language.\n" +
        "2. It was developed by James Gosling in 1995.\n" +
        "3. Java follows Write Once Run Anywhere principle.\n" +
        "4. Java programs are compiled into bytecode.\n" +
        "5. Bytecode runs on the Java Virtual Machine (JVM).\n" +
        "6. Java is platform independent.\n" +
        "7. It supports multithreading.\n" +
        "8. It has automatic garbage collection.\n" +
        "9. Java is secure and robust.\n" +
        "10. It is widely used in enterprise applications."
    );

    topics.put("OOP Concepts",
        "1. OOP stands for Object-Oriented Programming.\n" +
        "2. It is based on classes and objects.\n" +
        "3. Encapsulation hides internal data.\n" +
        "4. Inheritance allows code reuse.\n" +
        "5. Polymorphism allows multiple forms.\n" +
        "6. Abstraction hides implementation details.\n" +
        "7. Classes are blueprints for objects.\n" +
        "8. Objects represent real-world entities.\n" +
        "9. Constructors initialize objects.\n" +
        "10. OOP improves maintainability."
    );

    topics.put("JVM",
        "1. JVM stands for Java Virtual Machine.\n" +
        "2. It executes Java bytecode.\n" +
        "3. JVM provides runtime environment.\n" +
        "4. It handles memory management.\n" +
        "5. Includes garbage collector.\n" +
        "6. Uses class loader system.\n" +
        "7. Verifies bytecode security.\n" +
        "8. Makes Java platform independent.\n" +
        "9. Includes JIT compiler.\n" +
        "10. Essential for Java execution."
    );

    topics.put("Exception Handling",
        "1. Exceptions are runtime errors.\n" +
        "2. try block contains risky code.\n" +
        "3. catch block handles exception.\n" +
        "4. finally block always executes.\n" +
        "5. throw keyword throws exception.\n" +
        "6. throws declares exception.\n" +
        "7. Checked exceptions at compile time.\n" +
        "8. Unchecked at runtime.\n" +
        "9. Custom exceptions possible.\n" +
        "10. Improves reliability."
    );

    topics.put("Collections Framework",
        "1. Framework to store objects.\n" +
        "2. List allows duplicates.\n" +
        "3. Set does not allow duplicates.\n" +
        "4. Map stores key-value pairs.\n" +
        "5. ArrayList is dynamic array.\n" +
        "6. HashSet stores unique values.\n" +
        "7. HashMap stores mapping.\n" +
        "8. Located in java.util.\n" +
        "9. Supports iterators.\n" +
        "10. Improves data handling."
    );

    topics.put("Multithreading",
        "1. Allows multiple tasks simultaneously.\n" +
        "2. Thread class creates threads.\n" +
        "3. Runnable interface alternative.\n" +
        "4. start() begins execution.\n" +
        "5. sleep() pauses thread.\n" +
        "6. Synchronization avoids conflicts.\n" +
        "7. Improves performance.\n" +
        "8. Used in real-time systems.\n" +
        "9. Thread lifecycle stages.\n" +
        "10. Important in scalable apps."
    );

    topics.put("JDBC",
        "1. Java Database Connectivity.\n" +
        "2. Connects Java to database.\n" +
        "3. Uses DriverManager.\n" +
        "4. Connection object manages session.\n" +
        "5. PreparedStatement executes SQL.\n" +
        "6. ResultSet stores results.\n" +
        "7. Prevents SQL injection.\n" +
        "8. Works with MySQL.\n" +
        "9. Used in backend systems.\n" +
        "10. Enables data persistence."
    );

    topics.put("File Handling",
        "1. Java supports file operations.\n" +
        "2. File class represents file.\n" +
        "3. FileReader reads text.\n" +
        "4. FileWriter writes text.\n" +
        "5. BufferedReader improves speed.\n" +
        "6. PrintWriter writes formatted data.\n" +
        "7. IOException handles file errors.\n" +
        "8. Used for data storage.\n" +
        "9. Supports text & binary files.\n" +
        "10. Important for persistence."
    );

    topics.put("Streams",
        "1. Streams process collections.\n" +
        "2. Introduced in Java 8.\n" +
        "3. Supports functional style.\n" +
        "4. filter() method filters data.\n" +
        "5. map() transforms data.\n" +
        "6. reduce() aggregates values.\n" +
        "7. forEach() iterates elements.\n" +
        "8. Improves readability.\n" +
        "9. Works with lambda expressions.\n" +
        "10. Supports parallel streams."
    );

    topics.put("Spring Framework",
        "1. Popular Java framework.\n" +
        "2. Used for enterprise apps.\n" +
        "3. Supports dependency injection.\n" +
        "4. Spring Boot simplifies setup.\n" +
        "5. Used for REST APIs.\n" +
        "6. Integrates with databases.\n" +
        "7. Supports microservices.\n" +
        "8. Provides security module.\n" +
        "9. Reduces boilerplate code.\n" +
        "10. Widely used in industry."
    );}
    static void loadQuizzes() {

    //  Java Basics
    quizzes.put("Java Basics", List.of(
        new Question("Who developed Java?", "james gosling"),
        new Question("Java runs on?", "jvm"),
        new Question("Java file extension?", ".java"),
        new Question("Main method return type?", "void"),
        new Question("Keyword to create object?", "new"),
        new Question("Java is platform independent yes/no?", "yes"),
        new Question("Java supports OOP yes/no?", "yes"),
        new Question("Compiled into?", "bytecode"),
        new Question("Bytecode runs on?", "jvm"),
        new Question("Java is strongly typed yes/no?", "yes")
    ));

    //  OOP Concepts
    quizzes.put("OOP Concepts", List.of(
        new Question("OOP stands for?", "object oriented programming"),
        new Question("Hiding data is called?", "encapsulation"),
        new Question("Reusing code is called?", "inheritance"),
        new Question("Many forms means?", "polymorphism"),
        new Question("Hiding implementation?", "abstraction"),
        new Question("Blueprint of object?", "class"),
        new Question("Instance of class?", "object"),
        new Question("Special method to initialize object?", "constructor"),
        new Question("Access modifier private allows outside access yes/no?", "no"),
        new Question("Method overriding is example of?", "polymorphism")
    ));

    // JVM
    quizzes.put("JVM", List.of(
        new Question("JVM stands for?", "java virtual machine"),
        new Question("JVM executes?", "bytecode"),
        new Question("JVM is platform dependent yes/no?", "yes"),
        new Question("JVM manages?", "memory"),
        new Question("Garbage collection done by?", "jvm"),
        new Question("JVM is part of?", "jre"),
        new Question("Loads classes using?", "class loader"),
        new Question("JVM improves?", "portability"),
        new Question("Stack memory stores?", "methods"),
        new Question("Heap memory stores?", "objects")
    ));

    // Exception Handling
    quizzes.put("Exception Handling", List.of(
        new Question("Block to handle exception?", "catch"),
        new Question("Block that always executes?", "finally"),
        new Question("Keyword to create exception?", "throw"),
        new Question("Keyword to declare exception?", "throws"),
        new Question("Checked exception checked at compile time yes/no?", "yes"),
        new Question("ArithmeticException is checked yes/no?", "no"),
        new Question("Try block contains?", "risky code"),
        new Question("Parent class of exceptions?", "exception"),
        new Question("NullPointerException occurs when?", "null object"),
        new Question("Multiple catch blocks allowed yes/no?", "yes")
    ));

    //  Collections
    quizzes.put("Collections Framework", List.of(
        new Question("Collection package?", "java.util"),
        new Question("Ordered collection?", "list"),
        new Question("Unique elements stored in?", "set"),
        new Question("Key value pair stored in?", "map"),
        new Question("Resizable array?", "arraylist"),
        new Question("Stores unique elements?", "hashset"),
        new Question("Stores key value pairs?", "hashmap"),
        new Question("List allows duplicates yes/no?", "yes"),
        new Question("Set allows duplicates yes/no?", "no"),
        new Question("Map stores keys unique yes/no?", "yes")
    ));

    //  Multithreading
    quizzes.put("Multithreading", List.of(
        new Question("Thread class is in package?", "java.lang"),
        new Question("Method to start thread?", "start"),
        new Question("Method executed by thread?", "run"),
        new Question("Interface for thread?", "runnable"),
        new Question("Allows multiple threads yes/no?", "yes"),
        new Question("Thread sleep method?", "sleep"),
        new Question("Synchronization avoids?", "race condition"),
        new Question("Thread life cycle includes new state yes/no?", "yes"),
        new Question("Daemon thread runs in background yes/no?", "yes"),
        new Question("Multithreading improves?", "performance")
    ));

    //  File Handling
    quizzes.put("File Handling", List.of(
        new Question("Class to represent file?", "file"),
        new Question("Package for file handling?", "java.io"),
        new Question("Reads file line by line?", "bufferedreader"),
        new Question("Writes file?", "filewriter"),
        new Question("Exception in file handling?", "ioexception"),
        new Question("append mode true means add content yes/no?", "yes"),
        new Question("FileReader reads?", "characters"),
        new Question("PrintWriter writes?", "text"),
        new Question("close() method closes file yes/no?", "yes"),
        new Question("File handling used for permanent storage yes/no?", "yes")
    ));

    //  JDBC
    quizzes.put("JDBC", List.of(
        new Question("JDBC stands for?", "java database connectivity"),
        new Question("Used to connect to?", "database"),
        new Question("Class to get connection?", "drivermanager"),
        new Question("Interface for connection?", "connection"),
        new Question("Executes SQL?", "statement"),
        new Question("Prepared statement prevents?", "sql injection"),
        new Question("ResultSet stores?", "query result"),
        new Question("executeUpdate used for insert yes/no?", "yes"),
        new Question("executeQuery used for select yes/no?", "yes"),
        new Question("JDBC used in backend yes/no?", "yes")
    ));

    //  Streams
    quizzes.put("Streams", List.of(
        new Question("Streams introduced in?", "java 8"),
        new Question("Method to filter elements?", "filter"),
        new Question("Method to transform data?", "map"),
        new Question("Method to combine values?", "reduce"),
        new Question("Streams work on?", "collections"),
        new Question("Streams support parallel processing yes/no?", "yes"),
        new Question("forEach used to iterate yes/no?", "yes"),
        new Question("Streams improve?", "readability"),
        new Question("Streams use?", "lambda"),
        new Question("Stream is stored permanently yes/no?", "no")
    ));

    //  Lambda Expressions
    quizzes.put("Lambda Expressions", List.of(
        new Question("Lambda introduced in?", "java 8"),
        new Question("Symbol used in lambda?", "->"),
        new Question("Lambda works with?", "functional interface"),
        new Question("Lambda reduces?", "boilerplate"),
        new Question("Functional interface has how many abstract methods?", "one"),
        new Question("Lambda improves?", "readability"),
        new Question("Runnable is functional interface yes/no?", "yes"),
        new Question("Lambda used in streams yes/no?", "yes"),
        new Question("Lambda provides concise code yes/no?", "yes"),
        new Question("Lambda supports functional programming yes/no?", "yes")
    ));
}
}

