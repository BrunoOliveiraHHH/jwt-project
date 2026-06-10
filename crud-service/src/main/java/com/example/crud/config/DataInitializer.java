package com.example.crud.config;

import com.example.crud.entity.Perfil;
import com.example.crud.entity.Usuario;
import com.example.crud.repository.PerfilRepository;
import com.example.crud.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Garante um usuario admin inicial (login: admin / senha: admin) com perfil ADMIN.
 * Os perfis ADMIN/USER ja sao criados via Flyway (V2__seed_perfis.sql).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final PerfilRepository perfilRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepo, PerfilRepository perfilRepo,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.perfilRepo = perfilRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.existsByLogin("admin")) {
            return;
        }
        Perfil admin = perfilRepo.findByNome("ADMIN")
                .orElseGet(() -> {
                    Perfil p = new Perfil();
                    p.setNome("ADMIN");
                    p.setDescricao("Administrador do sistema");
                    return perfilRepo.save(p);
                });

        Usuario u = new Usuario();
        u.setLogin("admin");
        u.setSenha(passwordEncoder.encode("admin"));
        u.setNome("Administrador");
        u.setEmail("admin@local.dev");
        u.setAtivo(true);
        u.setPerfis(Set.of(admin));
        usuarioRepo.save(u);
    }
}
