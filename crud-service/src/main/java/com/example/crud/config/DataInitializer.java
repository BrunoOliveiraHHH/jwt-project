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
 * Inicializador de dados executado na primeira inicializacao da aplicacao.
 *
 * <p>Garante um usuario admin inicial (login: admin / senha: admin) com perfil ADMIN.
 * Os perfis ADMIN/USER ja sao criados via Flyway (V2__seed_perfis.sql).</p>
 *
 * <p>Implementa {@link CommandLineRunner}, sendo executado automaticamente apos a
 * inicializacao do contexto Spring. A criacao e idempotente: nada e feito se o usuario
 * admin ja existir.</p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    /** Repositorio de usuarios usado para verificar e criar o admin inicial. */
    private final UsuarioRepository usuarioRepo;
    /** Repositorio de perfis usado para localizar/criar o perfil ADMIN. */
    private final PerfilRepository perfilRepo;
    /** Codificador de senhas BCrypt aplicado a senha do admin inicial. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Cria o inicializador com as dependencias injetadas.
     *
     * @param usuarioRepo     o repositorio de usuarios
     * @param perfilRepo      o repositorio de perfis
     * @param passwordEncoder o codificador de senhas BCrypt
     */
    public DataInitializer(UsuarioRepository usuarioRepo, PerfilRepository perfilRepo,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.perfilRepo = perfilRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cria o usuario admin inicial e seu perfil ADMIN, caso ainda nao existam.
     *
     * <p>Operacao idempotente: se o login {@code admin} ja existir, encerra sem alteracoes.</p>
     *
     * @param args argumentos de linha de comando (nao utilizados)
     */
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
