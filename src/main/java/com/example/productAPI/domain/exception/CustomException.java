package com.example.productAPI.domain.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class CustomException extends RuntimeException {

	private final String PATH;
	private final String CODE;
	private final String MESSAGE;
	private final Map<String, String> DETAILS;

	public CustomException(String path, String code, String message, Map<String, String> details) {
		this.PATH = path;
		this.CODE = code;
		this.MESSAGE = message;
		this.DETAILS = details;
	}
}
