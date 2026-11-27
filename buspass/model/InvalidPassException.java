package buspass.model;

/**
 * USER-DEFINED EXCEPTION (CO3): Thrown when pass validation or
 * issuance violates business rules (invalid route, months, age, or ID).
 */
public class InvalidPassException extends Exception {
    public InvalidPassException(String msg) {
        super(msg);
    }
}
