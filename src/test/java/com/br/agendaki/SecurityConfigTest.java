package com.br.agendaki;

import com.br.agendaki.config.SecurityConfig;
import com.br.agendaki.config.UsuarioUserDetailsService;
import com.br.agendaki.controllers.AgendamentoController;
import com.br.agendaki.controllers.HomeController;
import com.br.agendaki.controllers.LoginController;
import com.br.agendaki.models.Usuario;
import com.br.agendaki.repository.UsuarioRepository;
import com.br.agendaki.services.AgendamentoService;
import com.br.agendaki.services.CategoriaService;
import com.br.agendaki.services.ClienteService;
import com.br.agendaki.services.ProfissionalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({LoginController.class, HomeController.class, AgendamentoController.class})
@Import({SecurityConfig.class, UsuarioUserDetailsService.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private AgendamentoService agendamentoService;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private ProfissionalService profissionalService;

    @MockitoBean
    private CategoriaService categoriaService;

    @Test
    void devePermitirAcessoPublicoAoLoginEEstaticos() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Acessar o Painel")))
                .andExpect(content().string(not(containsString("action=\"/logout\""))));

        mockMvc.perform(get("/login?error=true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alerta-caixa")))
                .andExpect(content().string(containsString("Usuário ou senha não encontrados.")));

        mockMvc.perform(get("/css/styles.css"))
                .andExpect(status().isOk());
    }

    @Test
    void deveRedirecionarParaLoginQuandoNaoAutenticado() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/agendamentos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/agendamentos/novo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void deveAutenticarComEmailESenhaValidosComCsrf() throws Exception {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setNome("Administrador");
        admin.setEmail("admin@agendaki.local");
        admin.setSenha(passwordEncoder.encode("segredo123"));
        admin.setRole("ADMIN");
        admin.setAtivo(true);

        when(usuarioRepository.findByEmailIgnoreCase("admin@agendaki.local"))
                .thenReturn(Optional.of(admin));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "admin@agendaki.local")
                        .param("password", "segredo123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void deveRejeitarLoginSemCsrfOuExibirCaixaQuandoUsuarioOuSenhaNaoEncontrados() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "admin@agendaki.local")
                        .param("password", "segredo123"))
                .andExpect(status().isForbidden());

        when(usuarioRepository.findByEmailIgnoreCase("naoexiste@gmail.com"))
                .thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", "naoexiste@gmail.com")
                        .param("password", "errada"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);

        mockMvc.perform(get("/login?error=true").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alerta-caixa")))
                .andExpect(content().string(containsString("Usuário ou senha não encontrados.")))
                .andExpect(content().string(containsString("campo-erro")));
    }

    @Test
    @WithMockUser(username = "admin@agendaki.local", roles = "ADMIN")
    void deveExibirPainelEBotaoSairQuandoAutenticadoEFazerLogout() throws Exception {
        when(agendamentoService.buscarUltimosTres()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("Sair")));

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }
}
