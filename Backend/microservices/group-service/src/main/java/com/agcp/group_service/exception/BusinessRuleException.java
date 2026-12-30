package com.agcp.group_service.exception;

// Lancee quand une regle metier n'est pas respectee -> 409 Conflict
// (ex : groupe deja valide, nom deja pris, plus de 10 membres...)
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}