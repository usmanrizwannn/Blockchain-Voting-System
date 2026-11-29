package voting.model;

/**
 * ABSTRACTION: Person is an abstract class that cannot be instantiated directly.
 * It defines common properties and behaviors for all persons in the system.
 * 
 * OOP Concepts Demonstrated:
 * - Abstraction (abstract class with abstract methods)
 * - Encapsulation (private fields with getters/setters)
 */
public abstract class Person {

    // ENCAPSULATION: private fields accessible only through getters/setters
    private String id;
    private String name;
    private String email;
    private String password;

    // Static counter to track total persons created
    // STATIC MEMBER: shared across all instances
    private static int totalPersons = 0;

    /**
     * CONSTRUCTOR OVERLOADING: Full constructor
     */
    public Person(String id, String name, String email, String password) {
        this.id = id;               // 'this' keyword to refer to current object
        this.name = name;
        this.email = email;
        this.password = password;
        totalPersons++;             // increment static counter
    }

    /**
     * CONSTRUCTOR OVERLOADING: Constructor without password (for display purposes)
     */
    public Person(String id, String name, String email) {
        this(id, name, email, "");  // Delegates to full constructor using 'this()'
    }

    // ABSTRACTION: Abstract methods must be implemented by subclasses
    public abstract String getRole();
    public abstract String getDashboardTitle();

    // ENCAPSULATION: Getters
    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }

    // ENCAPSULATION: Setters
    public void setName(String name)         { this.name = name; }
    public void setEmail(String email)       { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    // STATIC METHOD: accessed without creating an instance
    public static int getTotalPersons() { return totalPersons; }
    public static void resetCounter()   { totalPersons = 0; }

    /**
     * METHOD OVERRIDING: toString overridden from Object class
     */
    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Name: %s | Email: %s", getRole(), id, name, email);
    }
}
