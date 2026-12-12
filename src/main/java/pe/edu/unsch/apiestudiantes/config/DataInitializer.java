package pe.edu.unsch.apiestudiantes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.unsch.apiestudiantes.model.Usuario;
import pe.edu.unsch.apiestudiantes.repository.UsuarioRepository;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedUsuarios(UsuarioRepository usuarioRepository, PasswordEncoder encoder) {
        return args -> {
            crearSiNoExiste(usuarioRepository, encoder, "admin", "admin123", "ROLE_ADMIN");
            crearSiNoExiste(usuarioRepository, encoder, "docente", "docente123", "ROLE_DOCENTE");
            crearSiNoExiste(usuarioRepository, encoder, "estudiante", "est123", "ROLE_ESTUDIANTE");
        };
    }

    private void crearSiNoExiste(UsuarioRepository repo, PasswordEncoder encoder, String username, String rawPass, String rol) {
        if (!repo.existsByUsername(username)) {
            repo.save(new Usuario(username, encoder.encode(rawPass), rol, true));
            log.info("[RBAC-SEED] Usuario inicial creado: {} con rol {}", username, rol);
        }
    }
}
