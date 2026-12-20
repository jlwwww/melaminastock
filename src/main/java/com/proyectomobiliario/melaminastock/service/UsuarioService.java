package com.proyectomobiliario.melaminastock.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Las cuentas se gestionan por JDBC en las tablas de Spring Security. */
@Service
public class UsuarioService {

    public record Cuenta(String nombre, String rol, boolean activa) {}
    private final JdbcTemplate db;
    private final JdbcUserDetailsManager usuarios;
    private final PasswordEncoder claves;
    private final SessionRegistry sesiones;

    public UsuarioService(JdbcTemplate db, JdbcUserDetailsManager usuarios, PasswordEncoder claves, SessionRegistry sesiones) {
        this.db = db;
        this.usuarios = usuarios;
        this.claves = claves;
        this.sesiones = sesiones;
    }

    public List<Cuenta> listar() {
        return db.query("""
            SELECT u.username, a.authority, u.enabled FROM users u
            JOIN authorities a ON a.username = u.username ORDER BY u.username
            """, (rs, i) -> new Cuenta(rs.getString(1), rs.getString(2).substring(5), rs.getBoolean(3)));
    }

    /** BCrypt limita las contraseñas a 72 bytes. Al editar una cuenta se invalidan sus sesiones. */
    @Transactional
    public void guardar(String actor, String nombre, String rol, String clave, boolean activa, boolean nueva) {
        if (!nombre.matches("[a-zA-Z0-9._-]{3,50}") || !Set.of("ADMIN","ALMACEN","TALLER").contains(rol)) {
            throw new IllegalArgumentException("Revisa el nombre de usuario y el rol.");
        }
        if ((nueva || !clave.isEmpty()) && (clave.isBlank() || clave.length() < 8 || clave.getBytes(StandardCharsets.UTF_8).length > 72)) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres y hasta 72 bytes.");
        }
        // Serializa los cambios de permisos y vuelve a comprobar al administrador que los solicita.
        List<String> admins = db.queryForList("""
            SELECT u.username FROM users u JOIN authorities a ON a.username=u.username
            WHERE u.enabled=TRUE AND a.authority='ROLE_ADMIN' ORDER BY u.username FOR UPDATE
            """, String.class);
        if (admins.stream().noneMatch(actor::equalsIgnoreCase)) {
            throw new IllegalArgumentException("Tu cuenta ya no tiene permisos de administración.");
        }
        if (actor.equalsIgnoreCase(nombre) && (!activa || !rol.equals("ADMIN"))) {
            throw new IllegalArgumentException("Tu cuenta debe conservar el acceso de administrador.");
        }
        if (nueva == usuarios.userExists(nombre)) {
            throw new IllegalArgumentException(nueva ? "El usuario ya existe." : "El usuario ya no existe.");
        }
        var hash = clave.isEmpty() ? usuarios.loadUserByUsername(nombre).getPassword() : claves.encode(clave);
        var cuenta = User.withUsername(nombre).password(hash).roles(rol).disabled(!activa).build();
        if (nueva) {
            usuarios.createUser(cuenta);
        } else {
            usuarios.updateUser(cuenta);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() {
                    for (Object principal : sesiones.getAllPrincipals()) {
                        if (principal instanceof UserDetails user && nombre.equalsIgnoreCase(user.getUsername())) {
                            sesiones.getAllSessions(principal, false).forEach(s -> s.expireNow());
                        }
                    }
                }
            });
        }
    }
}
