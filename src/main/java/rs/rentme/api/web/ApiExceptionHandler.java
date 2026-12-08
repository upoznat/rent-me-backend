package rs.rentme.api.web;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import rs.rentme.api.account.AccountNotFoundException;
import rs.rentme.api.account.EmailTakenException;
import rs.rentme.api.account.InvalidCredentialsException;
import rs.rentme.api.account.LastAdminException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(EmailTakenException.class)
	ResponseEntity<ApiError> emailTaken(EmailTakenException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(AccountNotFoundException.class)
	ResponseEntity<ApiError> missing(AccountNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(LastAdminException.class)
	ResponseEntity<ApiError> lastAdmin(LastAdminException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	ResponseEntity<ApiError> invalidCredentials(InvalidCredentialsException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError(exception.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ApiError> invalid(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getDefaultMessage())
				.filter(text -> text != null && !text.isBlank())
				.collect(Collectors.joining(" "));
		if (message.isBlank()) {
			message = "Proveri unete podatke.";
		}
		return ResponseEntity.badRequest().body(new ApiError(message));
	}
}
