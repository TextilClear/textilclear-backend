package com.textilclear.backend.Config;

import com.textilclear.backend.Entity.UsuarioEntity;
import com.textilclear.backend.Repository.UsuarioRepository;
import com.textilclear.backend.Service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Sincroniza los hashes BCrypt de las cuentas semilla cargadas mediante scripts SQL
 * (carpeta /sql) y registra el evento de arranque mediante AuditoriaService -> AuditoriaRepository.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    private static final Map<String, String> DEMO_PASSWORDS = Map.of(
            "admin@textilclear.pe", "admin123",
            "confecciones.lima@textilclear.pe", "fabricante123",
            "creaciones.sur@textilclear.pe", "fabricante123",
            "hilanderia.norte@textilclear.pe", "fabricante123",
            "comprador.dylan@gmail.com", "comprador123",
            "compradora.alexandra@gmail.com", "comprador123",
            "conductor.carlos@textilclear.pe", "conductor123"
    );

    @Override
    public void run(String... args) {
        int actualizados = 0;
        for (Map.Entry<String, String> entry : DEMO_PASSWORDS.entrySet()) {
            var opt = usuarioRepository.findByCorreo(entry.getKey());
            if (opt.isPresent()) {
                UsuarioEntity u = opt.get();
                if (!passwordEncoder.matches(entry.getValue(), u.getContrasenaHash())) {
                    u.setContrasenaHash(passwordEncoder.encode(entry.getValue()));
                    usuarioRepository.save(u);
                    actualizados++;
                }
            }
        }

        if (actualizados > 0) {
            log.info("Credenciales BCrypt sincronizadas para {} cuentas semilla de PostgreSQL.", actualizados);
            auditoriaService.registrar(
                    null,
                    "tm_usuarios",
                    "SEED-SYNC",
                    "UPDATE",
                    "Hashes SQL iniciales",
                    "Sincronizacion BCrypt completada para " + actualizados + " cuentas demo",
                    "127.0.0.1"
            );
        } else {
            log.info("Base de datos PostgreSQL textilclear_db (esquema tx) lista y validada ({} usuarios).", usuarioRepository.count());
        }
    }
}
