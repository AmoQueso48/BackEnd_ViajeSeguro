package com.example.identidad.model;

import java.util.Set;

/** Roles validos del sistema. Se guardan como texto en la columna rol. */
public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String CLIENTE = "CLIENTE";
    public static final String CONDUCTOR = "CONDUCTOR";

    public static final Set<String> TODOS = Set.of(ADMIN, CLIENTE, CONDUCTOR);

    private Roles() {
    }
}
