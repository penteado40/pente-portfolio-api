package com.felipepenteado.portfolioapi.exception;

public record ErrorResponse(int status, String error, String message) {
}
