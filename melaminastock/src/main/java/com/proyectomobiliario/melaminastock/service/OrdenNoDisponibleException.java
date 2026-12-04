package com.proyectomobiliario.melaminastock.service;

/** La orden debe estar en proceso para registrar salidas o retazos. */
public class OrdenNoDisponibleException extends RuntimeException {

    public OrdenNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
