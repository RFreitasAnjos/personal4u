package br.com.personal4u.auth_service.application.dto;

public record LoginCommand(String email, String rawPassword) {}
