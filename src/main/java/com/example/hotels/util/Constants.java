package com.example.hotels.util;

public class Constants {
    public static final int SINGLE_AMENITY_SAVE_MAX_ATTEMPTS = 3;
    public static final int SINGLE_AMENITY_SAVE_BACKOFF_MILLIS = 100;

    public static final String FAILED_TO_SAVE_SINGLE_AMENITY_LOG = "{} failed to save amenity {} due to it's constant creation and deletion by other transactions";
    public static final String FAILED_TO_SAVE_SINGLE_AMENITY_ERROR = "Failed to save amenity: ";

    public static final int AMENITIES_SAVE_MAX_ATTEMPTS = 3;
    public static final int AMENITIES_SAVE_BACKOFF_MILLIS = 100;

    public static final String HOTEL_NOT_FOUND_ERROR_MESSAGE = "Couldn't find a hotel with id: ";
    public static final String FAILED_TO_SAVE_AMENITIES_OPTIMISTICALLY_LOG = "{} failed to save amenities optimistically";
    public static final String FAILED_TO_SAVE_AMENITIES_OPTIMISTICALLY_ERROR_MESSAGE = "Failed to add amenities after retries";
}
