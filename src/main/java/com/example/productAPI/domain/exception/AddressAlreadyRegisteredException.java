package com.example.productAPI.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class AddressAlreadyRegisteredException extends CustomException {
	public AddressAlreadyRegisteredException(String path, String message, Map<String, String> details) {
		super(path, HttpStatus.CONFLICT.toString(), message, details);
	}
}
