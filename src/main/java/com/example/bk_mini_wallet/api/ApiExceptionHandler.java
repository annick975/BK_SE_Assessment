package com.example.bk_mini_wallet.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns exceptions from any controller into the same JSON shape: {"error": "..."}.
@RestControllerAdvice
public class ApiExceptionHandler {

	// The body is missing, is not JSON, or has a value of the wrong type (for example a word as the amount).
	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleUnreadableBody(HttpMessageNotReadableException exception) {
		return new ErrorResponse("Request body is missing or is not valid JSON");
	}

	// The JSON was read but a required field is missing or blank.
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleFailedValidation(MethodArgumentNotValidException exception) {
		List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
		if (fieldErrors.isEmpty()) {
			return new ErrorResponse("Request is not valid");
		}
		// One message is enough for the client to fix the request and try again.
		return new ErrorResponse(fieldErrors.get(0).getDefaultMessage());
	}

	@ExceptionHandler(AccountNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleAccountNotFound(AccountNotFoundException exception) {
		return new ErrorResponse(exception.getMessage());
	}

}
