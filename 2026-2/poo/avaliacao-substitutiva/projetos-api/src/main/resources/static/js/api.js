/*
 * Questão 5 - acesso à interface REST com fetch.
 * Todas as páginas HTML usam estas funções.
 */
const API = (() => {
  const BASE = "/projeto";

  async function requisitar(url, opcoes = {}) {
    const resposta = await fetch(url, opcoes);
    if (!resposta.ok) {
      let mensagem = `Erro HTTP ${resposta.status}`;
      try {
        const corpo = await resposta.json();
        if (corpo && corpo.mensagem) {
          mensagem = corpo.mensagem;
        }
      } catch (erro) {
        /* corpo sem JSON */
      }
      throw new Error(mensagem);
    }
    if (resposta.status === 204) {
      return null;
    }
    return resposta.json();
  }

  function json(opcoes = {}) {
    return {
      ...opcoes,
      headers: {
        "Content-Type": "application/json",
        ...(opcoes.headers || {})
      }
    };
  }

  return {
    listarProjetos() {
      return requisitar(BASE);
    },

    obterProjeto(id) {
      return requisitar(`${BASE}/${id}`);
    },

    incluirProjeto(projeto) {
      return requisitar(BASE, json({
        method: "POST",
        body: JSON.stringify(projeto)
      }));
    },

    atualizarProjeto(id, projeto) {
      return requisitar(`${BASE}/${id}`, json({
        method: "PUT",
        body: JSON.stringify(projeto)
      }));
    },

    finalizarProjeto(id) {
      return requisitar(`${BASE}/${id}/estado`, json({
        method: "PATCH",
        body: JSON.stringify({ estado: "FINALIZADO" })
      }));
    },

    excluirProjeto(id) {
      return requisitar(`${BASE}/${id}`, { method: "DELETE" });
    },

    listarGerentesProjeto() {
      return requisitar("/gerente-projeto");
    },

    listarGerentesFuncionais() {
      return requisitar("/gerente-funcional");
    },

    rotuloEstado(estado) {
      const rotulos = {
        NAO_INICIADO: "Não iniciado",
        ATIVO: "Ativo",
        CANCELADO: "Cancelado",
        FINALIZADO: "Finalizado"
      };
      return rotulos[estado] || estado || "-";
    },

    classeEstado(estado) {
      const classes = {
        NAO_INICIADO: "nao-iniciado",
        ATIVO: "ativo",
        CANCELADO: "cancelado",
        FINALIZADO: "finalizado"
      };
      return classes[estado] || "nao-iniciado";
    },

    formatarData(dataIso) {
      if (!dataIso) {
        return "-";
      }
      const [ano, mes, dia] = dataIso.split("-");
      return `${dia}/${mes}/${ano}`;
    },

    escaparHtml(valor) {
      return String(valor ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
    },

    mostrarMensagem(elemento, texto, tipo = "info") {
      elemento.className = `mensagem visivel ${tipo}`;
      elemento.textContent = texto;
    }
  };
})();

window.API = API;
