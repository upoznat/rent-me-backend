package rs.rentme.api.account;

public class EmailTakenException extends RuntimeException {

	public EmailTakenException() {
		super("Nalog sa ovim e-mailom već postoji.");
	}
}
