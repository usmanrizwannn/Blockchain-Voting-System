package voting.auth;

/**
 * INTERFACE: Validatable defines a contract for input validation.
 *
 * OOP Concepts Demonstrated:
 * - Interface (multiple interfaces can be implemented by one class)
 */
public interface Validatable {

    /**
     * Returns true if the provided data is valid.
     * @param data - the input to validate
     */
    boolean validate(String data);

    /**
     * Returns a human-readable message describing validation rules.
     */
    String getValidationMessage();
}
