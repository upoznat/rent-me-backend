package rs.rentme.api.account;

public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException() {
		super("E-mail ili lozinka nisu tačni.");
	}
}
