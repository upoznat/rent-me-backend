package rs.rentme.api.account;

public class LastAdminException extends RuntimeException {

	public LastAdminException() {
		super("Mora ostati bar jedan administrator.");
	}
}
