package com.agcp.group_service.model;

// Etat d'une demande de constitution de groupes
public enum RequestStatus {
    PENDING,     // en cours (appel a MS4)
    COMPLETED,   // groupes crees
    FAILED       // MS4 indisponible ou a refuse la demande
}