package com.br.agendaki.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(
            Authentication authentication,
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            HttpServletRequest request,
            Model model
    ) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        HttpSession session = request.getSession(false);
        Object erroSessao = session != null ? session.getAttribute("erroLogin") : null;
        if (erroSessao != null) {
            model.addAttribute("erroLogin", erroSessao.toString());
            session.removeAttribute("erroLogin");
        } else if (error != null) {
            model.addAttribute("erroLogin", "Usuário ou senha não encontrados.");
        }

        if (logout != null) {
            model.addAttribute("logoutSucesso", true);
        }

        return "login";
    }
}
