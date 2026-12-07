import socket  # Módulo da biblioteca padrão para comunicação em rede.

HOST = "127.0.0.1"  # Endereço do próprio computador; para outro dispositivo, use o IP do servidor.
PORTA = 5000  # Deve corresponder à porta usada pelo servidor TCP.

# Cria um socket IPv4 que usa TCP (conexão confiável e orientada a fluxo de bytes).
conexao = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
# Inicia a conexão com o servidor no endereço e na porta definidos acima.
conexao.connect((HOST, PORTA))

# Cria interfaces de leitura e escrita de texto sobre a mesma conexão TCP.
entrada = conexao.makefile("r", encoding="utf-8")
saida = conexao.makefile("w", encoding="utf-8")

# Mostra os comandos aceitos pelo jogo.
print("Comandos: ACIMA, ABAIXO, ESQUERDA, DIREITA")
print("Outros comandos: STATUS, REINICIAR, SAIR")

# Continua recebendo comandos do usuário enquanto a conexão estiver ativa.
while True:
    comando = input("Comando: ").strip().upper()  # Remove espaços nas pontas e padroniza em maiúsculas.
    saida.write(comando + "\n")  # Envia o comando terminado em nova linha, conforme o protocolo do servidor.
    saida.flush()  # Garante que os dados escritos sejam enviados sem esperar pelo buffer.

    resposta = entrada.readline()  # Aguarda uma linha de resposta do servidor.

    if resposta == "":  # Uma linha vazia indica que o servidor encerrou a conexão.
        print("Conexão encerrada pelo servidor.")
        break

    print("Servidor:", resposta.strip())  # Exibe a resposta removendo a quebra de linha final.

    if comando == "SAIR":  # Encerra o laço local depois de enviar o comando de saída.
        break

# Fecha os fluxos de leitura e escrita e, por fim, o socket TCP.
entrada.close()
saida.close()
conexao.close()
