import socket  # Módulo da biblioteca padrão para comunicação em rede.

HOST = "0.0.0.0"  # Escuta em todas as interfaces IPv4 disponíveis nesta máquina.
PORTA = 5000  # Porta TCP na qual o servidor aguarda conexões.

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
CHAVE = (3, 5)  # Coordenadas da chave necessária para abrir a saída (x, y).
LIMITE_MOVIMENTOS = 20  # Número máximo de movimentos válidos em cada partida.


def desenhar_labirinto(mapa, jogador, saida, chave, tem_chave):
    """Mostra o labirinto usando caracteres ASCII."""
    print("\n# = parede | . = caminho | J = jogador | S = saída | C = chave")

    # Percorre cada posição do mapa e escolhe o caractere a exibir.
    for y in range(len(mapa)):
        linha = ""
        for x in range(len(mapa[y])):
            if (x, y) == jogador:
                linha = linha + "J "
            elif (x, y) == chave and not tem_chave:
                linha = linha + "C "
            elif (x, y) == saida:
                linha = linha + "S "
            else:
                linha = linha + mapa[y][x] + " "
        print(linha)


def processar_comando(comando, estado):
    # Padroniza o comando recebido antes de interpretá-lo.
    comando = comando.strip().upper()

    # Consulta as coordenadas atuais do jogador, a chave e os movimentos restantes.
    if comando == "STATUS":
        chave = "SIM" if estado["tem_chave"] else "NAO"
        return "STATUS|" + str(estado["x"]) + "|" + str(estado["y"]) + "|" + chave + "|" + str(estado["movimentos"])

    # Reinicia posição, chave, contador de movimentos e condição de término.
    if comando == "REINICIAR":
        estado["x"] = INICIO[0]
        estado["y"] = INICIO[1]
        estado["tem_chave"] = False
        estado["movimentos"] = LIMITE_MOVIMENTOS
        estado["fim"] = False
        return "OK|REINICIADO"

    # Confirma o pedido de saída; o encerramento da conexão é tratado pelo atendente.
    if comando == "SAIR":
        return "OK|ATE_LOGO"

    # Impede movimentos depois que o jogador já venceu.
    if estado["fim"]:
        return "ERRO|JOGO_FINALIZADO"

    # Cada direção corresponde ao deslocamento (dx, dy) no mapa.
    direcoes = {
        "ACIMA": (0, -1),
        "ABAIXO": (0, 1),
        "ESQUERDA": (-1, 0),
        "DIREITA": (1, 0),
    }

    if comando not in direcoes:
        return "ERRO|COMANDO_INVALIDO"

    # Calcula a posição pretendida com base na direção solicitada.
    dx, dy = direcoes[comando]
    novo_x = estado["x"] + dx
    novo_y = estado["y"] + dy

    # Recusa o movimento se a próxima posição for uma parede.
    if MAPA[novo_y][novo_x] == "#":
        return "ERRO|OBSTACULO"

    # Tranca a saída enquanto o jogador ainda não tiver encontrado a chave.
    if (novo_x, novo_y) == SAIDA and not estado["tem_chave"]:
        return "ERRO|FALTA_CHAVE"

    # Atualiza a posição do jogador após um movimento válido.
    estado["x"] = novo_x
    estado["y"] = novo_y

    # Só um movimento que realmente ocorreu consome uma jogada.
    estado["movimentos"] = estado["movimentos"] - 1

    # Registra que o jogador encontrou a chave ao pisar na posição dela.
    if (novo_x, novo_y) == CHAVE:
        estado["tem_chave"] = True

    # Marca o jogo como concluído ao alcançar a saída.
    if (novo_x, novo_y) == SAIDA:
        estado["fim"] = True
        return "FIM|VITORIA"

    # Encerra a partida se as jogadas acabaram antes da vitória.
    if estado["movimentos"] == 0:
        estado["fim"] = True
        return "FIM|LIMITE"

    return "OK|MOVIDO"


def atender_cliente(conexao):
    # Cria fluxos de texto para ler mensagens e escrever respostas na conexão TCP.
    entrada = conexao.makefile("r", encoding="utf-8")
    saida = conexao.makefile("w", encoding="utf-8")

    # Cada conexão recebe um estado de jogo inicializado na posição de partida.
    estado = {
        "x": INICIO[0],
        "y": INICIO[1],
        "fim": False,
        "tem_chave": False,
        "movimentos": LIMITE_MOVIMENTOS,
    }
    desenhar_labirinto(MAPA, (estado["x"], estado["y"]), SAIDA, CHAVE, estado["tem_chave"])

    # TCP fornece um fluxo de bytes; aqui as mensagens são delimitadas por quebras de linha.
    while True:
        mensagem = entrada.readline()

        if mensagem == "":  # Fim do fluxo: o cliente fechou a conexão.
            break

        comando = mensagem.strip().upper()
        resposta = processar_comando(comando, estado)  # Processa o pedido e atualiza o estado, se necessário.
        saida.write(resposta + "\n")  # Envia a resposta como uma linha de texto.
        saida.flush()  # Descarrega o buffer para que o cliente receba a resposta.

        print("Comando:", comando, "| Resposta:", resposta)  # Registra a troca no terminal do servidor.

        # Atualiza a exibição do labirinto após comandos que podem alterar a partida.
        if comando != "STATUS" and comando != "SAIR":
            desenhar_labirinto(
                MAPA,
                (estado["x"], estado["y"]),
                SAIDA,
                CHAVE,
                estado["tem_chave"],
            )

        if comando == "SAIR":  # Encerra o atendimento desta conexão.
            break

    # Fecha os fluxos associados e a conexão com este cliente.
    entrada.close()
    saida.close()
    conexao.close()


def main():
    # Cria o socket IPv4 de tipo TCP para o servidor.
    servidor = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    servidor.bind((HOST, PORTA))  # Associa o socket ao endereço e à porta configurados.
    servidor.listen(1)  # Começa a aguardar conexões; 1 define o tamanho da fila de espera.

    print("Servidor iniciado na porta", PORTA)

    conexao, endereco = servidor.accept()  # Bloqueia até um cliente se conectar.
    print("Cliente conectado:", endereco)
    atender_cliente(conexao)
    print("Cliente desconectado")


# Inicia o servidor quando este arquivo é executado.
main()

