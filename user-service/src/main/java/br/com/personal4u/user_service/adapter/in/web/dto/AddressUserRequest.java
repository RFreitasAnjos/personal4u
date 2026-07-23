package br.com.personal4u.user_service.adapter.in.web.dto;

public record AddressUserRequest(
    String street,
    String city,
    String state,
    String zipCode,
    String reference
) {}
