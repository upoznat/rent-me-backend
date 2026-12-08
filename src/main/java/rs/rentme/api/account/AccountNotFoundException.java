package rs.rentme.api.account;

public class AccountNotFoundException extends RuntimeException {

	public AccountNotFoundException() {
		super("Nalog sa ovim e-mailom ne postoji.");
	}
}
