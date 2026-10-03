package com.bookly.api.exception;

import java.util.Map;

public record ApiValidationError(int status, String error, Map<String, String> fieldErrors) {
}
