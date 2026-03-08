package com.example.hotels.controller;

import com.example.hotels.controller.model.ErrorResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = {IllegalArgumentException.class})
    public ErrorResponseDto handleIllegalArgumentException(IllegalArgumentException e){
        return null;
    }
}
