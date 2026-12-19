package org.example.javamediaportal.api.error;

import java.util.Map;

public record ApiError(String code, String message, Map<String, String> details) {
}
