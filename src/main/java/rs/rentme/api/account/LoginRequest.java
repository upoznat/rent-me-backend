package rs.rentme.api.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank(message = "Unesi e-mail.")
		@Email(message = "E-mail nije ispravan.")
		@Size(max = 320, message = "E-mail je predugačak.")
		String email,
		@NotBlank(message = "Unesi lozinku.")
		String password
) {
	public LoginRequest {
		email = email == null ? null : email.trim();
	}
}
