package com.br.agendaki.config;

import com.br.agendaki.models.Usuario;
import com.br.agendaki.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.nome:Administrador}")
    private String adminNome;

    @Value("${app.admin.email:admin@agendaki.local}")
    private String adminEmail;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    public AdminBootstrapRunner(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        String nome = StringUtils.hasText(adminNome) ? adminNome.trim() : "Administrador";
        String email = StringUtils.hasText(adminEmail) ? adminEmail.trim().toLowerCase() : "admin@agendaki.local";
        String senha = StringUtils.hasText(adminPassword) ? adminPassword : "admin123";

        Usuario admin = new Usuario();
        admin.setNome(nome);
        admin.setEmail(email);
        admin.setSenha(passwordEncoder.encode(senha));
        admin.setRole("ADMIN");
        admin.setAtivo(true);

        usuarioRepository.save(admin);
        logger.info("Usuário administrador padrão criado com e-mail: {}", email);
    }
}
