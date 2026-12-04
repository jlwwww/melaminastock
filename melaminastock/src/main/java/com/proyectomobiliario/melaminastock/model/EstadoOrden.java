package com.proyectomobiliario.melaminastock.model;

/** Las salidas y los retazos requieren una orden EN_PROCESO. */
public enum EstadoOrden {

    PENDIENTE("Pendiente"),

    EN_PROCESO("En proceso"),

    TERMINADA("Terminada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
