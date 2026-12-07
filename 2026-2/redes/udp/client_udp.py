import socket  # Módulo da biblioteca padrão para comunicação em rede.

HOST = "127.0.0.1"  # Endereço do próprio computador; para outro dispositivo, use o IP do servidor.
PORTA = 5001  # Deve corresponder à porta usada pelo servidor UDP.

# Cria um socket IPv4 que usa UDP (envio de datagramas, sem conexão persistente).
cliente = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

numero = 1  # Número incluído nas mensagens do protocolo; o servidor deste exemplo não o utiliza.
ultima_mensagem = ""  # Guarda a última mensagem enviada para permitir repeti-la.

# Mostra os comandos aceitos pelo jogo e pelo cliente.
print("Comandos: ACIMA, ABAIXO, ESQUERDA, DIREITA")
print("Outros comandos: STATUS, REINICIAR, REPETIR, SAIR")

# Permanece aguardando comandos do usuário.
while True:
    comando = input("Comando: ").strip().upper()  # Remove espaços nas pontas e padroniza em maiúsculas.

    if comando == "REPETIR":  # Reenvia exatamente o último datagrama, se houver um.
        if ultima_mensagem == "":
            print("Ainda não há mensagem para repetir.")
        else:
            cliente.sendto(ultima_mensagem.encode("utf-8"), (HOST, PORTA))  # Envia mensagem ao servidor.
            resposta, endereco = cliente.recvfrom(1024)  # Aguarda um datagrama de resposta de até 1024 bytes.
            print("Servidor:", resposta.decode("utf-8"))  # Converte a resposta de bytes para texto.
        continue  # Volta ao início sem montar uma nova mensagem nem incrementar o número.

    # Monta a mensagem com o tipo de operação, número e, quando necessário, direção.
    if comando in ["ACIMA", "ABAIXO", "ESQUERDA", "DIREITA"]:
        mensagem = "MOVER|" + str(numero) + "|" + comando
    elif comando == "STATUS":
        mensagem = "STATUS|" + str(numero)
    elif comando == "REINICIAR":
        mensagem = "REINICIAR|" + str(numero)
    elif comando == "SAIR":
        mensagem = "SAIR|" + str(numero)
    else:
        print("Comando inválido.")
        continue  # Ignora comandos desconhecidos e solicita outro.

    ultima_mensagem = mensagem  # Guarda a mensagem para que o comando REPETIR possa reenviá-la.
    cliente.sendto(mensagem.encode("utf-8"), (HOST, PORTA))  # Codifica e envia o datagrama UDP.
    resposta, endereco = cliente.recvfrom(1024)  # Aguarda a resposta do servidor; UDP não garante entrega.
    print("Servidor:", resposta.decode("utf-8"))  # Exibe o texto recebido.

    numero = numero + 1  # Avança o número para a próxima mensagem nova.

    if comando == "SAIR":  # Termina o cliente depois de receber a resposta ao comando de saída.
        break

# Fecha o socket UDP.
cliente.close()
