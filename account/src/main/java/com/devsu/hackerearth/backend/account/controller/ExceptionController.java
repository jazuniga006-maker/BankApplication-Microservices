package com.devsu.hackerearth.backend.account.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.devsu.hackerearth.backend.account.exception.CustomException;

@RestControllerAdvice
public class ExceptionController {
    @ExceptionHandler({
            CustomException.class,
            MethodArgumentNotValidException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> customException(Exception ex) {
        Map<String, String> error = new HashMap<>();

        error.put("date", new Date().toString());
        error.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.BAD_REQUEST.value() + "");

        return error;
    }
}
