package com.proyectomobiliario.melaminastock.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Cuentas de muestra para el perfil demo. */
@Component
@Profile("demo")
public class UsuariosDemo implements CommandLineRunner {
    private final JdbcUserDetailsManager usuarios;
    private final PasswordEncoder codificador;

    public UsuariosDemo(JdbcUserDetailsManager usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    @Override
    @Transactional
    public void run(String... args) {
        crear("admin", "DemoAdmin-2026", "ADMIN");
        crear("almacen", "DemoAlmacen-2026", "ALMACEN");
        crear("taller", "DemoTaller-2026", "TALLER");
    }

    // Solo crea la cuenta si no existe, para no reiniciar una contraseña cambiada por el administrador
    private void crear(String nombre, String clave, String rol) {
        if (!usuarios.userExists(nombre)) {
            usuarios.createUser(User.withUsername(nombre)
                .password(codificador.encode(clave)).roles(rol).build());
        }
    }
}
