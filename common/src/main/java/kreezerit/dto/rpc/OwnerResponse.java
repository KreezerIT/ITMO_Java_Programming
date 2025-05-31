package kreezerit.dto.rpc;


import kreezerit.dto.OwnerDto;

public record OwnerResponse(boolean success, String message, OwnerDto owner) {}
