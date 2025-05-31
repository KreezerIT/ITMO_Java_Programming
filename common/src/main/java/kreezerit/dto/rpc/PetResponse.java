package kreezerit.dto.rpc;


import kreezerit.dto.PetDto;

public record PetResponse(boolean success, String message, PetDto pet) {}

