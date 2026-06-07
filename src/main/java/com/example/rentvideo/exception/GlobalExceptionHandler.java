package com.example.rentvideo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Object> handleEmailAlreadyExist(EmailAlreadyExistsException e, WebRequest wr){
        return new ResponseEntity<>(bodyBuilder(e, wr), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFound(ResourceNotFoundException e, WebRequest wr){
        return new ResponseEntity<>(bodyBuilder(e,wr), HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException e, WebRequest wr){
        return new ResponseEntity<>(bodyBuilder(e, wr), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAllOther(Exception e, WebRequest wr){
        return new ResponseEntity<>(bodyBuilder(e, wr), HttpStatus.INTERNAL_SERVER_ERROR);
    }


    private HashMap<String, Object> bodyBuilder(Exception e, WebRequest wr){
        HashMap<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("message", e.getMessage());
        body.put("details", wr.getDescription(false));
        return body;
    }

}
