package com.enterprise.core.user.dto;

import com.enterprise.core.user.Role;

public record RegisterRequest(String email, String password, Role role) {}
