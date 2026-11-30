package com.br.agendaki;

import com.br.agendaki.config.AdminBootstrapRunner;
import com.br.agendaki.models.Usuario;
import com.br.agendaki.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminBootstrapRunnerTest {

    @Test
    void deveCriarAdminComSenhaCriptografadaQuandoBancoEstiverVazio() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        when(repository.count()).thenReturn(0L);

        AdminBootstrapRunner runner = new AdminBootstrapRunner(repository, encoder);
        ReflectionTestUtils.setField(runner, "adminNome", "Administrador");
        ReflectionTestUtils.setField(runner, "adminEmail", "Admin@Agendaki.com");
        ReflectionTestUtils.setField(runner, "adminPassword", "SenhaForte@2026");

        runner.run();

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());

        Usuario salvo = captor.getValue();
        assertEquals("Administrador", salvo.getNome());
        assertEquals("admin@agendaki.com", salvo.getEmail());
        assertEquals("ADMIN", salvo.getRole());
        assertTrue(salvo.getAtivo());
        assertNotEquals("SenhaForte@2026", salvo.getSenha());
        assertTrue(encoder.matches("SenhaForte@2026", salvo.getSenha()));
    }

    @Test
    void naoDeveCriarAdminQuandoJaExistiremUsuarios() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        when(repository.count()).thenReturn(1L);

        AdminBootstrapRunner runner = new AdminBootstrapRunner(repository, encoder);
        runner.run();

        verify(repository, never()).save(any());
    }
}
