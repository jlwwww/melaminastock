package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import com.proyectomobiliario.melaminastock.service.MovimientoService;
import com.proyectomobiliario.melaminastock.service.OrdenNoDisponibleException;
import com.proyectomobiliario.melaminastock.service.StockInsuficienteException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;
    private final MaterialService materialService;

    public MovimientoController(MovimientoService movimientoService, MaterialService materialService) {
        this.movimientoService = movimientoService;
        this.materialService = materialService;
    }

    @GetMapping
    public String historial(Model model) {
        model.addAttribute("movimientos", movimientoService.listarTodos());
        model.addAttribute("materiales", materialService.listarTodos());
        // Solo las órdenes en proceso pueden recibir salidas
        model.addAttribute("ordenes", materialService.listarOrdenesEnProceso());
        return "movimientos/historial";
    }

    /** El responsable se toma de la sesión. */
    @PostMapping("/entrada")
    public String registrarEntrada(@RequestParam("materialId") Integer materialId,
                                   @RequestParam("cantidad") Integer cantidad,
                                   @RequestParam(value = "observacion", required = false) String observacion,
                                   Principal principal,
                                   RedirectAttributes redirectAttributes) {
        boolean exito = movimientoService.registrarEntrada(materialId, cantidad, responsable(principal), observacion);
        if (exito) {
            redirectAttributes.addFlashAttribute("mensajeExito", "Entrada de stock registrada correctamente.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo registrar la entrada. Verifique los datos ingresados.");
        }
        return "redirect:/movimientos";
    }

    @PostMapping("/salida")
    public String registrarSalida(@RequestParam("materialId") Integer materialId,
                                  @RequestParam("cantidad") Integer cantidad,
                                  @RequestParam("ordenTrabajoId") Integer ordenTrabajoId,
                                  @RequestParam(value = "observacion", required = false) String observacion,
                                  Principal principal,
                                  RedirectAttributes redirectAttributes) {
        try {
            Material material = movimientoService.registrarSalida(materialId, cantidad, ordenTrabajoId,
                    responsable(principal), observacion);
            if (material != null) {
                redirectAttributes.addFlashAttribute("mensajeExito", "Salida de material registrada correctamente con cargo a la Orden de Trabajo.");
                if (material.estaBajoMinimo()) {
                    redirectAttributes.addFlashAttribute("mensajeAdvertencia", 
                            "Atención: " + material.getNombre() + " quedó en " + material.getStockActual() + " " + material.getUnidadMedida() + ", mínimo " + material.getStockMinimo());
                }
            } else {
                redirectAttributes.addFlashAttribute("mensajeError", "No se pudo registrar la salida. Verifique los datos ingresados.");
            }
        } catch (StockInsuficienteException | OrdenNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/movimientos";
    }

    private String responsable(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
