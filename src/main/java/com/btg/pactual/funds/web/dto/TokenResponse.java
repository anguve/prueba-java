package com.btg.pactual.funds.web.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {}
