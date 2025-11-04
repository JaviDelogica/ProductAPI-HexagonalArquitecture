package com.example.productAPI.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class AddressNotFoundException extends CustomException {
	public AddressNotFoundException(String path,
									 String message,
									 Map<String, String> details) {
		super(path, HttpStatus.NOT_FOUND.toString(), message, details);
	}
}
