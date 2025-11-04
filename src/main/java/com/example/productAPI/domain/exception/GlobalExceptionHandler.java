package com.example.productAPI.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({
			ProductNotFoundException.class,
			CustomerNotFoundException.class,
			AddressNotFoundException.class,
			OrderNotFoundException.class
	})
	@ResponseBody
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, Object> handleNotFoundException(CustomException ce) {
		return Map.of(
				"timestamp", LocalDate.now(),
				"path", ce.getPATH(),
				"status", HttpStatus.NOT_FOUND,
				"code", ce.getCODE(),
				"message", ce.getMESSAGE(),
				"details", ce.getDETAILS()
		);
	}

	@ExceptionHandler({
			ProductExistException.class,
			CustomerExistException.class,
			AddressAlreadyRegisteredException.class,
			InsuficientStockException.class,
			UpdateOrderException.class
	})
	@ResponseBody
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, Object> handleExistFoundException(CustomException ce) {
		return Map.of(
				"timestamp", LocalDate.now(),
				"path", ce.getPATH(),
				"status", HttpStatus.CONFLICT,
				"code", ce.getCODE(),
				"message", ce.getMESSAGE(),
				"details", ce.getDETAILS()
		);
	}

}
