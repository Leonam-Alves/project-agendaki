function aplicarValidacaoBasica(formId, campoIds) {
    const formulario = document.getElementById(formId);
    if (!formulario) {
        return;
    }

    const campos = campoIds.map((id) => document.getElementById(id)).filter(Boolean);
    const mensagem = document.getElementById("mensagem-erro");

    formulario.addEventListener("submit", function (event) {
        let formularioValido = true;

        campos.forEach((campo) => {
            if (campo.value.trim() === "") {
                campo.classList.add("campo-erro");
                formularioValido = false;
            } else {
                campo.classList.remove("campo-erro");
            }
        });

        if (!formularioValido) {
            event.preventDefault();
            if (mensagem) {
                mensagem.textContent = "Preencha os campos obrigatórios.";
                mensagem.classList.add("mensagem-erro");
            }
        } else {
            const confirmarEnvio = confirm("Deseja realmente salvar este registro?");

            if (confirmarEnvio === false) {
                event.preventDefault();
                if (mensagem) {
                    mensagem.classList.remove("mensagem-erro");
                    mensagem.textContent = "";
                }
            }
        }
    });
}

function inicializarNavegacao() {
    const nav = document.getElementById("site-nav");
    const toggle = document.getElementById("nav-toggle");

    if (toggle && nav) {
        toggle.addEventListener("click", function () {
            const aberto = nav.classList.toggle("is-open");
            toggle.setAttribute("aria-expanded", String(aberto));
        });
    }

    if (!nav) {
        return;
    }

    const path = window.location.pathname.replace(/\/+$/, "") || "/";
    const links = Array.from(nav.querySelectorAll("a"));

    // Prioriza correspondência exata antes de correspondência por prefixo
    let linkAtivo = links.find((link) => {
        const href = new URL(link.href, window.location.origin).pathname.replace(/\/+$/, "") || "/";
        return href === path;
    });

    if (!linkAtivo) {
        linkAtivo = links.find((link) => {
            const href = new URL(link.href, window.location.origin).pathname.replace(/\/+$/, "") || "/";
            return href !== "/" && path.startsWith(href + "/");
        });
    }

    if (linkAtivo) {
        linkAtivo.classList.add("nav-ativo");
        linkAtivo.setAttribute("aria-current", "page");
    }
}

inicializarNavegacao();
aplicarValidacaoBasica("form-agendamento", ["clienteId", "profissionalId", "categoriaId", "data", "hora"]);
aplicarValidacaoBasica("form-categoria", ["nome"]);
aplicarValidacaoBasica("form-profissional", ["nome", "registroProfissional", "telefone", "categoriaId"]);
aplicarValidacaoBasica("form-cliente", ["nome", "telefone"]);
