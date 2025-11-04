package com.example.productAPI.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class InsuficientStockException extends CustomException {

	public InsuficientStockException(String path, String message, Map<String, String> details) {
		super(path, HttpStatus.CONFLICT.toString(), message, details);
	}
}
