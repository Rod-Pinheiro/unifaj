import socket  # Módulo da biblioteca padrão para comunicação em rede.

HOST = "0.0.0.0"  # Escuta em todas as interfaces IPv4 disponíveis nesta máquina.
PORTA = 5001  # Porta UDP na qual o servidor aguarda datagramas.

# Labirinto: # representa parede e . representa caminho livre.
MAPA = [
    "#########",
    "#.......#",
    "#.###.#.#",
    "#...#.#.#",
    "###.#...#",
    "#...#.#.#",
    "#.......#",
    "#########",
]

INICIO = (1, 1)  # Coordenadas iniciais do jogador (x, y).
SAIDA = (7, 6)  # Coordenadas da saída do labirinto (x, y).


def desenhar_labirinto(mapa, jogador, saida):
    """Mostra o labirinto usando caracteres ASCII."""
    print("\n# = parede | . = caminho | J = jogador | S = saída")

    # Percorre cada posição do mapa e escolhe o caractere a exibir.
    for y in range(len(mapa)):
        linha = ""
        for x in range(len(mapa[y])):
            if (x, y) == jogador:
                linha = linha + "J "
            elif (x, y) == saida:
                linha = linha + "S "
            else:
                linha = linha + mapa[y][x] + " "
        print(linha)


def processar_mensagem(mensagem, estado):
    # Separa os campos do protocolo, delimitados pelo caractere |.
    partes = mensagem.split("|")

    if len(partes) < 2:  # Toda mensagem precisa conter pelo menos o tipo e o número.
        return "ERRO|MENSAGEM_INVALIDA"

    tipo = partes[0]

    # Valida o formato esperado antes de considerar o número da mensagem.
    if tipo not in ["STATUS", "REINICIAR", "SAIR", "MOVER"]:
        return "ERRO|MENSAGEM_INVALIDA"

    if tipo == "MOVER" and len(partes) != 3:
        return "ERRO|MENSAGEM_INVALIDA"

    if tipo != "MOVER" and len(partes) != 2:
        return "ERRO|MENSAGEM_INVALIDA"

    # Converte o número e rejeita valor ausente, não numérico ou não positivo.
    try:
        numero = int(partes[1])
    except ValueError:
        return "ERRO|SEQUENCIA_INVALIDA"

    if numero <= 0:
        return "ERRO|SEQUENCIA_INVALIDA"

    # Recusa mensagens repetidas ou antigas antes de executar qualquer ação.
    if numero == estado["ultima_sequencia"]:
        return "ERRO|MENSAGEM_REPETIDA"

    if numero < estado["ultima_sequencia"]:
        return "ERRO|MENSAGEM_ANTIGA"

    # Registra o número aceito; números maiores podem saltar lacunas.
    estado["ultima_sequencia"] = numero

    # Responde com as coordenadas atuais quando recebe uma consulta de status.
    if tipo == "STATUS" and len(partes) == 2:
        return "STATUS|" + str(estado["x"]) + "|" + str(estado["y"])

    # Volta à posição inicial e reabre o jogo.
    if tipo == "REINICIAR" and len(partes) == 2:
        estado["x"] = INICIO[0]
        estado["y"] = INICIO[1]
        estado["fim"] = False
        return "OK|REINICIADO"

    # Confirma a solicitação de saída; o servidor continua ativo para outros datagramas.
    if tipo == "SAIR" and len(partes) == 2:
        return "OK|ATE_LOGO"

    # Neste protocolo, uma mensagem de movimento deve ter exatamente três campos.
    if tipo != "MOVER" or len(partes) != 3:
        return "ERRO|MENSAGEM_INVALIDA"

    comando = partes[2]
    # Cada direção corresponde ao deslocamento (dx, dy) no mapa.
    direcoes = {
        "ACIMA": (0, -1),
        "ABAIXO": (0, 1),
        "ESQUERDA": (-1, 0),
        "DIREITA": (1, 0),
    }

    if comando not in direcoes:
        return "ERRO|COMANDO_INVALIDO"

    # Impede movimentos depois que o jogador já venceu.
    if estado["fim"]:
        return "ERRO|JOGO_FINALIZADO"

    # Calcula a posição pretendida com base na direção solicitada.
    dx, dy = direcoes[comando]
    novo_x = estado["x"] + dx
    novo_y = estado["y"] + dy

    # Recusa o movimento se a próxima posição for uma parede.
    if MAPA[novo_y][novo_x] == "#":
        return "ERRO|OBSTACULO"

    # Atualiza a posição após um movimento válido.
    estado["x"] = novo_x
    estado["y"] = novo_y

    # Marca o jogo como concluído ao alcançar a saída.
    if (novo_x, novo_y) == SAIDA:
        estado["fim"] = True
        return "FIM|VITORIA"

    return "OK|MOVIDO"


def main():
    # Cria o socket IPv4 de tipo UDP; não há conexão persistente com cada cliente.
    servidor = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    servidor.bind((HOST, PORTA))  # Associa o socket ao endereço e à porta configurados.

    # O estado guarda a posição, o fim do jogo e o último número aceito.
    estado = {"x": INICIO[0], "y": INICIO[1], "fim": False, "ultima_sequencia": 0}

    print("Servidor UDP iniciado na porta", PORTA)
    desenhar_labirinto(MAPA, (estado["x"], estado["y"]), SAIDA)

    # Recebe e responde a datagramas continuamente.
    while True:
        dados, endereco = servidor.recvfrom(1024)  # Aguarda até 1024 bytes e identifica remetente.
        mensagem = dados.decode("utf-8").strip().upper()  # Converte os bytes recebidos em texto.
        resposta = processar_mensagem(mensagem, estado)  # Interpreta o pedido e atualiza o estado.

        servidor.sendto(resposta.encode("utf-8"), endereco)  # Envia a resposta ao endereço remetente.
        print("Mensagem:", mensagem, "| Resposta:", resposta)

        if resposta == "OK|ATE_LOGO":
            break

        # Redesenha o labirinto quando uma mensagem pode alterar a posição ou reiniciar o jogo.
        if mensagem.startswith("MOVER|") or mensagem.startswith("REINICIAR|"):
            desenhar_labirinto(MAPA, (estado["x"], estado["y"]), SAIDA)


# Inicia o servidor quando este arquivo é executado.
main()
