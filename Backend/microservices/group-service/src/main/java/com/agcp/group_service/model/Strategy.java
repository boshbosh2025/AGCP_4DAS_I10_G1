package com.agcp.group_service.model;

// Strategie de constitution des groupes (envoyee a MS4)
public enum Strategy {
    HETEROGENE,   // profils varies dans chaque groupe, groupes equilibres entre eux
    HOMOGENE      // profils proches dans le meme groupe
}