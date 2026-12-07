package rs.rentme.api.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank(message = "Unesi e-mail.")
		@Email(message = "E-mail nije ispravan.")
		@Size(max = 320, message = "E-mail je predugačak.")
		String email,
		@NotBlank(message = "Unesi lozinku.")
		@Size(min = 10, max = 72, message = "Lozinka mora imati od 10 do 72 znaka.")
		String password,
		@NotBlank(message = "Unesi ime.")
		@Size(max = 80, message = "Ime može imati najviše 80 znakova.")
		String displayName
) {
	public RegisterRequest {
		email = email == null ? null : email.trim();
		displayName = displayName == null ? null : displayName.trim();
	}
}
