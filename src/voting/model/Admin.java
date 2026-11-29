package voting.model;

/**
 * INHERITANCE: Admin extends Person.
 * Admins have special privileges to manage the election.
 *
 * OOP Concepts Demonstrated:
 * - Inheritance (extends Person)
 * - Method Overriding
 * - Constructor chaining with 'super'
 * - Polymorphism (Admin IS-A Person)
 */
public class Admin extends Person {

    private String adminCode;       // Secret admin code for extra security
    private int level;              // Admin privilege level (1=basic, 2=super)

    // STATIC: default admin level
    private static final int DEFAULT_LEVEL = 1;

    /**
     * CONSTRUCTOR OVERLOADING: Full admin constructor
     */
    public Admin(String id, String name, String email, String password, String adminCode, int level) {
        super(id, name, email, password);   // 'super' to call Person constructor
        this.adminCode = adminCode;
        this.level = level;
    }

    /**
     * CONSTRUCTOR OVERLOADING: Default level admin
     */
    public Admin(String id, String name, String email, String password, String adminCode) {
        this(id, name, email, password, adminCode, DEFAULT_LEVEL);  // delegates to full constructor
    }

    // ABSTRACTION: Implementing abstract methods
    @Override
    public String getRole() {
        return level == 2 ? "SUPER_ADMIN" : "ADMIN";
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Control Panel — " + getName();
    }

    // ENCAPSULATION: Getters
    public String getAdminCode() { return adminCode; }
    public int getLevel()        { return level; }
    public boolean isSuperAdmin(){ return level == 2; }

    // ENCAPSULATION: Setters
    public void setAdminCode(String adminCode) { this.adminCode = adminCode; }
    public void setLevel(int level)            { this.level = level; }

    /**
     * METHOD OVERRIDING: Custom string representation for Admin
     */
    @Override
    public String toString() {
        return super.toString() + " | Level: " + level;
    }

    /**
     * Converts admin to CSV format for file storage
     */
    public String toCsv() {
        return String.join(",",
            getId(), getName(), getEmail(), getPassword(), adminCode, String.valueOf(level)
        );
    }

    /**
     * STATIC FACTORY: Creates Admin from CSV
     */
    public static Admin fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 6) return null;
        return new Admin(parts[0], parts[1], parts[2], parts[3], parts[4], Integer.parseInt(parts[5]));
    }
}
