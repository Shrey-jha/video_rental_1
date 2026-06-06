package com.example.rentvideo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Object> handleEmailAlreadyExist(EmailAlreadyExistsException e, WebRequest wr){
        HashMap<String, Object> body = new HashMap<>();
        body.put("TimeStamp", LocalDateTime.now());
        body.put("Message", e.getMessage());
        body.put("Details", wr.getDescription(false));
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }
}
