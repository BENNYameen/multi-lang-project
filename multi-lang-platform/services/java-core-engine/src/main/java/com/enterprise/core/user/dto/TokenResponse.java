package com.enterprise.core.user.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInMs) {

  public static TokenResponse of(String jwt, long expiresInMs) {
    return new TokenResponse(jwt, "Bearer", expiresInMs);
  }
}
