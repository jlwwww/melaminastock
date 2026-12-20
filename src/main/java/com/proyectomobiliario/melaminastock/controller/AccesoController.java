package com.proyectomobiliario.melaminastock.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Spring Security procesa el POST de /login. */
@Controller
public class AccesoController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(HttpServletRequest request) {
        return request.isUserInRole("TALLER") ? "redirect:/mermas" : "redirect:/";
    }
}
