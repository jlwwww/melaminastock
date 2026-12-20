package com.proyectomobiliario.melaminastock.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Estos indicadores controlan la visibilidad en Thymeleaf. Los permisos de las rutas se definen en SeguridadConfig. */
@ControllerAdvice
public class PermisosVista {

    @ModelAttribute
    public void permisos(HttpServletRequest request, Model model) {
        boolean admin = request.isUserInRole("ADMIN");
        model.addAttribute("administra", admin);
        model.addAttribute("gestionaAlmacen", admin || request.isUserInRole("ALMACEN"));
        model.addAttribute("gestionaTaller", admin || request.isUserInRole("TALLER"));
    }
}
