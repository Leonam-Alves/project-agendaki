package com.br.agendaki.config;

import com.br.agendaki.models.Usuario;
import com.br.agendaki.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));

        String role = usuario.getRole().startsWith("ROLE_")
                ? usuario.getRole().substring(5)
                : usuario.getRole();

        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())
                .roles(role)
                .disabled(!Boolean.TRUE.equals(usuario.getAtivo()))
                .build();
    }
}
