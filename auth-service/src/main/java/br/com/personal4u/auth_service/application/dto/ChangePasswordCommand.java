package br.com.personal4u.auth_service.application.dto;

public record ChangePasswordCommand(String email, String currentPassword, String newPassword) {}
