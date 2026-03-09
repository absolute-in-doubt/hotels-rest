package com.example.hotels.controller;

import com.example.hotels.controller.model.ErrorResponseDto;
import com.example.hotels.exception.HotelNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.service.spi.ServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = HotelNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> hotelNotFoundHandler(HotelNotFoundException e){
        return new ResponseEntity<>(new ErrorResponseDto(e.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = {ServiceException.class})
    public ResponseEntity<ErrorResponseDto> handleServiceException(ServiceException e){
        return new ResponseEntity<>(new ErrorResponseDto(e.getMessage()), HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<ErrorResponseDto> handleIllegalArgumentException(Exception e){
        return ResponseEntity.badRequest().body(new ErrorResponseDto("Encountered exception: " + e));
    }
}
