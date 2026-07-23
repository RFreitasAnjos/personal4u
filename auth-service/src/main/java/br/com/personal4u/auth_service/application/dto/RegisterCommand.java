package br.com.personal4u.auth_service.application.dto;

public record RegisterCommand(String name, String email, String rawPassword) {}
