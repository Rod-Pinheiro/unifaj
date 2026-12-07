# Lista de Exercícios — Redes de Computadores — P1

**Respostas comentadas**

> Os endereços IP e MAC usados nos exemplos são fictícios, mas seguem o formato real.
> Rede R1: `192.168.1.0/24` · Rede R2: `192.168.2.0/24` · Link entre roteadores: `10.0.0.0/30`.

---

## 1. Quais são as camadas do Modelo OSI e qual a função de cada uma?

O modelo **OSI** (*Open Systems Interconnection*) divide a comunicação em **7 camadas**. Cada camada oferece um serviço à camada de cima e utiliza os serviços da camada de baixo.

| # | Camada | Função principal | PDU | Exemplos |
|---|--------|------------------|-----|----------|
| 7 | **Aplicação** | Interface entre a rede e os programas do usuário; define os protocolos de serviço | Dados | HTTP, HTTPS, DNS, SMTP, FTP, SSH |
| 6 | **Apresentação** | Formatação, codificação, compressão e criptografia dos dados | Dados | JPEG, MP3, ASCII, TLS/SSL |
| 5 | **Sessão** | Abre, mantém, sincroniza e encerra sessões (diálogos) entre aplicações | Dados | RPC, NetBIOS, sockets |
| 4 | **Transporte** | Comunicação **fim a fim**; portas, segmentação, controle de fluxo e de erros | Segmento (TCP) / Datagrama (UDP) | TCP, UDP |
| 3 | **Rede** | Endereçamento lógico (IP) e **roteamento** entre redes diferentes | Pacote | IP, ICMP, roteadores |
| 2 | **Enlace** | Endereçamento físico (MAC), enquadramento, detecção de erros e acesso ao meio | Quadro (*frame*) | Ethernet, Wi-Fi, switch, bridge |
| 1 | **Física** | Transmissão dos **bits** pelo meio: sinais elétricos, ópticos ou de rádio | Bit | Cabo UTP, fibra, rádio, hub, repetidor |

**Mnemônico (de baixo para cima):** Física, Enlace, Rede, Transporte, Sessão, Apresentação, Aplicação.

> Na prática, a Internet usa o modelo **TCP/IP**, que agrupa as camadas OSI em: Acesso à Rede (Física + Enlace), Internet (Rede), Transporte e Aplicação (Sessão + Apresentação + Aplicação).

---

## 2. Rede local com 5 PCs e acesso sem fio

### 2.1 Quais equipamentos de hardware são necessários?

| Equipamento | Quantidade | Para que serve |
|-------------|-----------|----------------|
| **Placa de rede Ethernet (NIC)** | 1 por PC (5) | Conectar cada PC à rede cabeada. Hoje já vem na placa-mãe. |
| **Adaptador Wi-Fi** | 1 por PC que for usar Wi-Fi | Permitir a conexão sem fio em desktops que não têm Wi-Fi integrado. |
| **Roteador wireless** | 1 | Faz o roteamento, o NAT, o DHCP e normalmente já inclui o ponto de acesso Wi-Fi. |
| **Switch** | 1 (8 portas) | Conectar os 5 PCs e o ponto de acesso. O roteador doméstico costuma ter só 4 portas LAN. |
| **Ponto de acesso (AP)** | 1 (opcional) | Melhorar/expandir a cobertura Wi-Fi. Pode ser o Wi-Fi embutido no roteador. |
| **Cabo UTP Cat5e ou Cat6** | 6 a 8 patch cords | Ligar PCs, switch, AP e roteador. Cat5e/Cat6 suportam 1 Gbps até 100 m. |
| **Conectores RJ45 + alicate de crimpagem** | Conforme necessário | Montar os cabos (se não forem comprados prontos). |
| **Modem/ONT do provedor** | 1 | Receber a conexão da operadora (Internet). |
| **Fonte, filtro de linha / nobreak** | 1 | Alimentar os equipamentos com segurança. |

**Observações:**
- Se os 5 PCs forem usar cabo, o switch de 8 portas é necessário porque o roteador normalmente só tem 4 portas LAN.
- Se algum PC for usar Wi-Fi, ele não precisa de cabo, mas precisa de adaptador Wi-Fi.
- Para uma rede **apenas local** (sem Internet), o modem/ONT não é necessário.
- Um **hub** não é recomendado: ele repete os quadros para todas as portas e gera colisões. O switch é a escolha correta.

### 2.2 Como conectar estes equipamentos?

**Topologia física sugerida:**

```
Internet
   │
[ Modem/ONT ]
   │ (cabo UTP)
[ Roteador wireless ]─── Wi-Fi ─── Notebook / Smartphone
   │ (porta LAN)
[ Switch 8 portas ]
   ├── PC1
   ├── PC2
   ├── PC3
   ├── PC4
   ├── PC5
   └── AP (opcional, se quiser mais cobertura Wi-Fi)
```

**Passo a passo:**

1. Conecte o **modem/ONT** à porta **WAN** do roteador wireless.
2. Conecte uma porta **LAN** do roteador ao **switch** (cabo UTP, preferencialmente Cat6).
3. Conecte cada PC a uma porta do **switch** com cabo UTP.
4. Se houver um AP separado, conecte-o ao switch por cabo e configure-o em modo **bridge/AP**.
5. Ligue tudo e verifique os **LEDs** de link/atividade.
6. Acesse o painel do roteador (normalmente `192.168.0.1` ou `192.168.1.1`) e configure a rede.
7. Conecte os dispositivos sem fio ao **SSID** criado.

**Sobre os cabos:**
- Use cabo **direto (straight-through)** para ligar dispositivos diferentes (PC–switch, roteador–switch).
- Cabo **crossover** só é necessário em equipamentos antigos; hoje o **Auto-MDIX** corrige automaticamente.
- O limite do cabo UTP é de **100 metros** por segmento.

---

## 3. Elementos essenciais da configuração lógica da rede

| Elemento | Função | Exemplo |
|----------|--------|---------|
| **Endereço IP** | Identifica o dispositivo na camada de Rede (L3). Deve ser único na rede. | `192.168.1.10` |
| **Máscara de sub-rede** | Separa a parte de **rede** da parte de **host** do IP; define o que é local e o que precisa de gateway. | `255.255.255.0` (`/24`) |
| **Gateway padrão** | IP do roteador que permite sair da rede local para outras redes. | `192.168.1.1` |
| **DNS** | Traduz nomes (ex.: `www.google.com`) em endereços IP. Não é necessário para comunicação por IP, mas é essencial para acessar serviços por nome. | `8.8.8.8` |
| **DHCP** | Serviço que entrega IP, máscara, gateway e DNS automaticamente aos dispositivos. Opcional, mas muito usado. | Faixa `192.168.1.100` a `192.168.1.150` |
| **SSID** | Nome da rede sem fio que aparece nos dispositivos. | `REDE-R1` |
| **Segurança Wi-Fi** | Criptografia e senha da rede sem fio. | WPA2/WPA3-PSK |
| **Canal e banda Wi-Fi** | Definem a frequência usada e evitam interferência entre redes. | 2,4 GHz canal 6; 5 GHz canal 36 |
| **NAT** | Traduz IPs privados em um IP público para acessar a Internet. Não é necessário entre duas LANs locais. | Roteador da borda |
| **Firewall/ACL** | Filtra o tráfego permitido ou bloqueado. | Liberar ICMP entre R1 e R2 |

**Exemplo de configuração de um PC (Windows):**

```
Endereço IP:      192.168.1.10
Máscara:          255.255.255.0
Gateway padrão:   192.168.1.1
DNS preferencial: 8.8.8.8
```

**Exemplo no Linux (temporário):**

```bash
sudo ip addr add 192.168.1.10/24 dev eth0
sudo ip route add default via 192.168.1.1
```

---

## 4. Duas redes locais isoladas: R1 e R2

### 4.1 Qual equipamento é necessário para conectar as duas redes?

É necessário um **roteador** (equipamento de camada 3).

- O roteador possui uma interface em cada rede: uma em R1 e outra em R2.
- Um **switch** (camada 2) ou um **hub** (camada 1) não resolve, pois nenhum dos dois faz roteamento entre redes IP diferentes.
- Também é possível usar um **switch layer 3** ou um **roteador com duas interfaces LAN**.

**Formas de montar:**
1. **Um único roteador com duas interfaces** (uma em R1 e outra em R2).
2. **Dois roteadores** ligados por um link ponto a ponto (é o cenário usado neste documento).

### 4.2 Qual configuração fazer no roteador?

No roteador, é preciso:

1. **Configurar um IP em cada interface** (uma para cada rede).
2. **Ativar as interfaces** (`no shutdown`).
3. **Configurar rotas** para que o roteador saiba chegar à rede do outro lado.
4. **Desativar o NAT** entre as duas LANs (NAT é para Internet, não para interligar redes locais).
5. **Permitir o tráfego** no firewall/ACL, se houver.
6. Opcionalmente, configurar **DHCP** para cada rede.

**Exemplo com dois roteadores (sintaxe Cisco):**

```
! R1
R1(config)# interface GigabitEthernet0/0
R1(config-if)# description LAN R1
R1(config-if)# ip address 192.168.1.1 255.255.255.0
R1(config-if)# no shutdown

R1(config)# interface GigabitEthernet0/1
R1(config-if)# description Link para R2
R1(config-if)# ip address 10.0.0.1 255.255.255.252
R1(config-if)# no shutdown

R1(config)# ip route 192.168.2.0 255.255.255.0 10.0.0.2
```

```
! R2
R2(config)# interface GigabitEthernet0/0
R2(config-if)# description LAN R2
R2(config-if)# ip address 192.168.2.1 255.255.255.0
R2(config-if)# no shutdown

R2(config)# interface GigabitEthernet0/1
R2(config-if)# description Link para R1
R2(config-if)# ip address 10.0.0.2 255.255.255.252
R2(config-if)# no shutdown

R2(config)# ip route 192.168.1.0 255.255.255.0 10.0.0.1
```

**Explicação:**
- As redes diretamente conectadas (`192.168.1.0/24` em R1 e `192.168.2.0/24` em R2) entram automaticamente na tabela de rotas.
- A rota estática ensina cada roteador a chegar à rede do outro lado pelo link `10.0.0.0/30`.
- O link `/30` fornece exatamente 2 endereços utilizáveis: `.1` e `.2`.

> **Em roteadores domésticos:** o mais comum é usar o roteador principal na rede R1 e configurar o segundo roteador em modo **AP/bridge** ou conectar LAN–LAN com DHCP desligado e rotas estáticas. Evite conectar LAN–WAN sem entender o NAT, pois isso cria dois níveis de NAT e pode impedir a comunicação entre as redes.

### 4.3 Configuração do computador em R1 para falar com R2

No computador de R1, basta configurar:

| Parâmetro | Valor |
|-----------|-------|
| IP | `192.168.1.10` |
| Máscara | `255.255.255.0` |
| Gateway padrão | `192.168.1.1` (interface de R1 na LAN) |
| DNS | Opcional (`8.8.8.8`), não necessário para `ping` por IP |

**Por que o gateway é essencial?**
O PC compara o IP de destino (`192.168.2.10`) com a sua máscara. Como o destino está em **outra rede**, o PC não tenta entregar o pacote diretamente: ele envia o pacote para o **gateway** (`192.168.1.1`). O roteador R1 consulta sua tabela de rotas, encaminha para R2 e R2 entrega ao PC de destino.

**Importante:** o PC de R1 **não precisa** saber o MAC do PC de R2. Ele só precisa do MAC do gateway. O MAC do próximo salto é resolvido por **ARP**.

### 4.4 Como verificar a conectividade entre R1 e R2?

**No PC de R1:**

```bash
# 1) Verificar a própria configuração
ipconfig /all          # Windows
ip addr && ip route    # Linux

# 2) Testar o gateway (comunicação local)
ping 192.168.1.1

# 3) Testar o roteador do outro lado (link entre redes)
ping 10.0.0.2          # ou ping 192.168.2.1

# 4) Testar o PC de destino
ping 192.168.2.10

# 5) Ver o caminho percorrido
tracert 192.168.2.10   # Windows
traceroute 192.168.2.10 # Linux

# 6) Ver a tabela ARP
arp -a                 # Windows
ip neigh               # Linux
```

**No roteador (Cisco):**

```
show ip interface brief     ! status das interfaces
show ip route               ! tabela de rotas
show arp                    ! tabela ARP
ping 192.168.2.10           ! teste a partir do roteador
```

**No switch:**

```
show mac address-table      ! tabela MAC (CAM)
```

**Resultado esperado:**
- `ping 192.168.1.1` responde: a configuração local e o cabo estão OK.
- `ping 192.168.2.10` responde: o roteamento entre R1 e R2 está funcionando.
- `tracert` mostra o gateway `192.168.1.1` e depois o destino `192.168.2.10`.
- `arp -a` no PC de R1 mostra o MAC do gateway, não o do PC de R2.

> O **primeiro ping** pode perder um pacote por causa da resolução ARP. Isso é normal.
> Se o ping falhar, verifique se o firewall do PC de destino não está bloqueando ICMP.

**Checklist de troubleshooting:**

| Sintoma | O que verificar |
|---------|-----------------|
| Não pinga nem o gateway | Cabo, LED da porta, IP/máscara, interface ativa |
| Pinga o gateway, mas não R2 | Gateway do host, rota no R1, link R1–R2 |
| Pinga R2, mas não o PC de R2 | Rota no R2, ARP, firewall do PC |
| Pinga por IP, mas não por nome | DNS |
| Wi-Fi não conecta | SSID, senha, canal, DHCP, associação |
| Tudo certo, mas sem Internet | NAT, rota padrão, DNS do provedor |

---

## 5. Requisitos de endereçamento

### 5.1 Todos os IPs dos computadores de R1

Para a rede R1 funcionar corretamente, todos os computadores devem:

1. **Estar na mesma rede lógica** — mesmo endereço de rede (ex.: `192.168.1.0`).
2. **Usar a mesma máscara de sub-rede** (ex.: `255.255.255.0` ou `/24`).
3. **Ter endereços IP únicos** — não pode haver IP duplicado.
4. **Usar endereços válidos de host** — em `/24`, de `192.168.1.1` a `192.168.1.254`; `.0` é rede e `.255` é broadcast.
5. **Ter o gateway dentro da mesma sub-rede** (ex.: `192.168.1.1`) para sair da rede.
6. **Não usar endereços reservados** para rede/broadcast nem faixas de outra rede.
7. Se houver DHCP, a **faixa do pool** deve estar dentro da sub-rede e sem conflito com IPs fixos.

**Exemplo correto (R1):**

| PC | IP | Máscara | Gateway |
|----|----|---------|---------|
| PC1 | 192.168.1.10 | 255.255.255.0 | 192.168.1.1 |
| PC2 | 192.168.1.11 | 255.255.255.0 | 192.168.1.1 |
| PC3 | 192.168.1.12 | 255.255.255.0 | 192.168.1.1 |

**Exemplo incorreto:** um PC com `192.168.1.10/24` e outro com `192.168.1.11/25`. Eles podem até se falar em alguns casos, mas a máscara inconsistente faz cada um considerar uma faixa local diferente, gerando falhas e envio indevido para o gateway.

### 5.2 Todos os IPs de R1 e R2

Para que computadores de R1 e R2 se comuniquem, é necessário:

1. **Redes diferentes e sem sobreposição** — R1 deve ser, por exemplo, `192.168.1.0/24` e R2 `192.168.2.0/24`. Não pode haver sobreposição (ex.: `192.168.1.0/24` e `192.168.1.128/25` se sobrepõem).
2. **Endereços únicos em toda a rede** — nenhum IP pode se repetir entre R1 e R2.
3. **Gateway correto em cada host** — o PC de R1 usa `192.168.1.1`; o de R2 usa `192.168.2.1`.
4. **Rotas nos roteadores** — R1 precisa saber chegar a `192.168.2.0/24` e R2 a `192.168.1.0/24` (rotas estáticas ou protocolo de roteamento).
5. **Rota de retorno** — o caminho de volta também precisa existir; não basta configurar só um lado.
6. **Sem NAT entre as LANs** — o NAT pode mascarar os endereços e atrapalhar a comunicação local.
7. **Firewall/ACL liberando o tráfego** — se houver filtro, permitir ICMP e os serviços desejados.

**Por que não podem estar na mesma sub-rede?**
Se um PC de R1 (`192.168.1.10/24`) e um PC de R2 (`192.168.1.20/24`) estivessem na mesma sub-rede, o PC de R1 tentaria resolver o MAC do destino diretamente por ARP. Como o destino está fisicamente em outra LAN, o ARP não chegaria lá (o roteador não repassa broadcast), e a comunicação falharia. **Cada rede IP separada por roteador precisa de uma sub-rede própria.**

**Resumo:**

| Cenário | Requisito |
|---------|-----------|
| Dentro de R1 | Mesma rede, mesma máscara, IPs únicos, gateway na mesma sub-rede |
| Entre R1 e R2 | Sub-redes **diferentes**, IPs únicos, gateways corretos, rotas nos dois roteadores |

---

## 6. Tabela MAC

**O que é?**
É a tabela de encaminhamento do **switch**, também chamada de **tabela CAM** (*Content Addressable Memory*) ou **MAC address table**. Ela associa um **endereço MAC a uma porta** do switch.

**Onde fica?**
Fica na **memória do switch** (em geral, uma memória CAM ou uma tabela mantida em RAM, dependendo do modelo). Não fica no PC.

**Como é preenchida?**
O switch aprende observando o **MAC de origem** dos quadros que chegam em cada porta. Se um MAC ainda não está na tabela, o switch **inunda** o quadro por todas as portas (exceto a de origem). Quando recebe a resposta, aprende em qual porta aquele MAC está. Entradas antigas expiram após um tempo (aging).

**Exemplo:**

| MAC | Porta | Dispositivo |
|-----|-------|-------------|
| `AA:AA:AA:00:01:01` | Fa0/1 | PC1 |
| `AA:AA:AA:00:01:FE` | Fa0/2 | AP1 |
| `CC:CC:CC:00:00:01` | Fa0/3 | R1 (LAN) |

**Para que serve / por que é necessária?**
- Permite ao switch encaminhar o quadro **somente para a porta correta**, em vez de repetir para todas.
- Aumenta o desempenho e reduz o tráfego desnecessário.
- Evita colisões (cada porta é um domínio de colisão separado).
- É a base do funcionamento da **comutação layer 2**.
- Sem a tabela MAC, o switch teria comportamento parecido com o de um hub (flooding constante).

**Comando para visualizar:**

```
show mac address-table
```

> **Atenção:** a tabela MAC **não** é a mesma coisa que o endereço MAC. O endereço MAC é o identificador gravado na placa de rede; a tabela MAC é a relação MAC → porta mantida pelo switch.

---

## 7. Tabela ARP

**O que é?**
É a **cache ARP** (*ARP cache*), que associa um **endereço IP a um endereço MAC** dentro da rede local. O protocolo **ARP** (*Address Resolution Protocol*) faz essa resolução.

**Onde fica?**
Fica na **memória do host ou do roteador**, no sistema operacional (pilha TCP/IP). Não fica no switch.

**Como funciona?**
1. O host quer enviar para `192.168.1.1`, mas só conhece o IP.
2. Ele consulta a tabela ARP. Se não encontra, envia um **ARP Request** em broadcast: *"Quem tem 192.168.1.1? Responda para 192.168.1.10."*
3. O dono do IP responde com um **ARP Reply** unicast, informando seu MAC.
4. O host grava a associação IP → MAC na tabela e monta o quadro Ethernet.
5. A entrada expira depois de um tempo (normalmente alguns minutos).

**Exemplo (PC1):**

| IP | MAC | Tipo |
|----|-----|------|
| `192.168.1.1` | `CC:CC:CC:00:00:01` | dinâmico (gateway) |
| `192.168.1.11` | `AA:AA:AA:00:01:02` | dinâmico (Notebook1) |
| `192.168.1.12` | `AA:AA:AA:00:01:03` | dinâmico (Smartphone1) |

**Para que serve / por que é necessária?**
- O pacote IP precisa ser encapsulado em um **quadro Ethernet**, e o quadro exige um **MAC de destino**.
- O host conhece o IP do destino, mas não o MAC. O ARP faz essa tradução.
- **Se o destino está em outra rede**, o ARP resolve o MAC do **gateway**, não o do destino final. O pacote IP continua com o IP do destino, mas o quadro é endereçado ao roteador.

**Comando para visualizar:**

```bash
arp -a          # Windows e Linux
ip neigh        # Linux
show arp        # Cisco
```

> O IPv6 não usa ARP; usa **NDP** (*Neighbor Discovery Protocol*), que faz função semelhante.

**Comparação rápida:**

| | Tabela MAC | Tabela ARP |
|---|-----------|------------|
| Onde fica | Switch | Host e roteador |
| O que mapeia | MAC → porta | IP → MAC |
| Camada | Enlace (L2) | Transição L2/L3 |
| Como aprende | MAC de origem dos quadros | Respostas ARP |
| Para que serve | Encaminhar quadros no switch | Montar o quadro com o MAC de destino |

---

## 8. Projeto: duas redes locais com acesso sem fio

### 8.1 Topologia

```
┌───────────────────── R1: 192.168.1.0/24 ─────────────────────┐
│                                                              │
│  Smartphone1 .12 )))                                         │
│  Notebook1   .11 )))──[ AP1 .2 ]──┐                          │
│                                   │                          │
│  PC1 .10 ──────────────────────[ SW1 ]──[ R1 LAN .1 ]        │
│                                                              │
└──────────────────────────────┬───────────────────────────────┘
                               │ 10.0.0.1/30
                        ═══════╪═══════ 10.0.0.0/30
                               │ 10.0.0.2/30
┌──────────────────────────────┴───────────────────────────────┐
│                                                              │
│  [ R2 LAN .1 ]──[ SW2 ]────────────────────── PC2 .10        │
│                     │                                        │
│                     └──[ AP2 .2 ]──))) Notebook2 .11         │
│                                   ))) Smartphone2 .12        │
│                                                              │
└───────────────────── R2: 192.168.2.0/24 ─────────────────────┘
```

**Legenda:**
- `)))` = enlace sem fio (Wi-Fi).
- `──` = cabo UTP.
- `═` = link ponto a ponto entre os roteadores.
- `[ ... ]` = equipamento de rede ou host.

### 8.2 Configuração dos dispositivos

#### Endereçamento IP

| Dispositivo | Rede | IP | Máscara | Gateway | DNS | MAC | Meio |
|-------------|------|----|----------|---------|-----|-----|------|
| **R1 — interface LAN** | R1 | `192.168.1.1` | `255.255.255.0` | — | — | `CC:CC:CC:00:00:01` | Cabo |
| **R1 — interface link** | Link | `10.0.0.1` | `255.255.255.252` | — | — | `CC:CC:CC:00:00:02` | Cabo |
| **SW1** | R1 | `192.168.1.3` | `255.255.255.0` | `192.168.1.1` | — | `CC:CC:CC:00:00:03` | Cabo |
| **AP1** | R1 | `192.168.1.2` | `255.255.255.0` | `192.168.1.1` | `8.8.8.8` | `AA:AA:AA:00:01:FE` | Cabo + Wi-Fi |
| **PC1** | R1 | `192.168.1.10` | `255.255.255.0` | `192.168.1.1` | `8.8.8.8` | `AA:AA:AA:00:01:01` | Cabo |
| **Notebook1** | R1 | `192.168.1.11` | `255.255.255.0` | `192.168.1.1` | `8.8.8.8` | `AA:AA:AA:00:01:02` | Wi-Fi |
| **Smartphone1** | R1 | `192.168.1.12` | `255.255.255.0` | `192.168.1.1` | `8.8.8.8` | `AA:AA:AA:00:01:03` | Wi-Fi |
| **R2 — interface LAN** | R2 | `192.168.2.1` | `255.255.255.0` | — | — | `DD:DD:DD:00:00:01` | Cabo |
| **R2 — interface link** | Link | `10.0.0.2` | `255.255.255.252` | — | — | `DD:DD:DD:00:00:02` | Cabo |
| **SW2** | R2 | `192.168.2.3` | `255.255.255.0` | `192.168.2.1` | — | `DD:DD:DD:00:00:03` | Cabo |
| **AP2** | R2 | `192.168.2.2` | `255.255.255.0` | `192.168.2.1` | `8.8.8.8` | `BB:BB:BB:00:02:FE` | Cabo + Wi-Fi |
| **PC2** | R2 | `192.168.2.10` | `255.255.255.0` | `192.168.2.1` | `8.8.8.8` | `BB:BB:BB:00:02:01` | Cabo |
| **Notebook2** | R2 | `192.168.2.11` | `255.255.255.0` | `192.168.2.1` | `8.8.8.8` | `BB:BB:BB:00:02:02` | Wi-Fi |
| **Smartphone2** | R2 | `192.168.2.12` | `255.255.255.0` | `192.168.2.1` | `8.8.8.8` | `BB:BB:BB:00:02:03` | Wi-Fi |

> **DHCP (opcional):** R1 pode distribuir `192.168.1.100` a `192.168.1.150` e R2 `192.168.2.100` a `192.168.2.150`, reservando os IPs fixos de APs, switches e servidores. Para o exercício, os IPs fixos acima deixam a configuração explícita.

#### Configuração Wi-Fi

| Item | R1 | R2 |
|------|----|----|
| SSID | `REDE-R1` | `REDE-R2` |
| Segurança | WPA2/WPA3-PSK | WPA2/WPA3-PSK |
| Senha | `senhaR1@2026` | `senhaR2@2026` |
| Banda | 2,4 GHz e 5 GHz | 2,4 GHz e 5 GHz |
| Canal 2,4 GHz | 6 | 11 |
| Canal 5 GHz | 36 | 44 |
| Modo do AP | AP/bridge (DHCP desligado) | AP/bridge (DHCP desligado) |
| IP de gerência | `192.168.1.2` | `192.168.2.2` |

> Os canais 1, 6 e 11 são os que não se sobrepõem em 2,4 GHz. Usar canais diferentes em R1 e R2 reduz a interferência.

#### Configuração dos roteadores

| Item | R1 | R2 |
|------|----|----|
| Interface LAN | `192.168.1.1/24` | `192.168.2.1/24` |
| Interface link | `10.0.0.1/30` | `10.0.0.2/30` |
| Rota para a outra LAN | `192.168.2.0/24 via 10.0.0.2` | `192.168.1.0/24 via 10.0.0.1` |
| NAT entre LANs | Desligado | Desligado |
| DHCP | Pool `192.168.1.100` a `192.168.1.150` | Pool `192.168.2.100` a `192.168.2.150` |

**Tabela de rotas de R1:**

| Destino | Máscara | Próximo salto | Interface |
|---------|---------|---------------|-----------|
| `192.168.1.0` | `255.255.255.0` | Conectado diretamente | LAN |
| `10.0.0.0` | `255.255.255.252` | Conectado diretamente | Link |
| `192.168.2.0` | `255.255.255.0` | `10.0.0.2` | Link |
| `0.0.0.0` | `0.0.0.0` | Provedor (opcional) | WAN |

**Tabela de rotas de R2:**

| Destino | Máscara | Próximo salto | Interface |
|---------|---------|---------------|-----------|
| `192.168.2.0` | `255.255.255.0` | Conectado diretamente | LAN |
| `10.0.0.0` | `255.255.255.252` | Conectado diretamente | Link |
| `192.168.1.0` | `255.255.255.0` | `10.0.0.1` | Link |
| `0.0.0.0` | `0.0.0.0` | Provedor (opcional) | WAN |

### 8.3 Tabela MAC

#### Switch SW1 (R1)

| MAC | Porta | Dispositivo |
|-----|-------|-------------|
| `AA:AA:AA:00:01:01` | Fa0/1 | PC1 |
| `AA:AA:AA:00:01:02` | Fa0/2 | Notebook1 (via AP1) |
| `AA:AA:AA:00:01:03` | Fa0/2 | Smartphone1 (via AP1) |
| `AA:AA:AA:00:01:FE` | Fa0/2 | AP1 |
| `CC:CC:CC:00:00:01` | Fa0/3 | R1 (interface LAN) |

> O MAC de broadcast `FF:FF:FF:FF:FF:FF` **não** entra como entrada na tabela; quadros de broadcast são inundados por todas as portas. O MAC de gerência do próprio switch também não é uma entrada aprendida em porta. Observe que os clientes Wi-Fi aparecem na porta do AP: para o switch, o AP é uma **bridge** transparente.

#### Switch SW2 (R2)

| MAC | Porta | Dispositivo |
|-----|-------|-------------|
| `BB:BB:BB:00:02:01` | Fa0/1 | PC2 |
| `BB:BB:BB:00:02:02` | Fa0/2 | Notebook2 (via AP2) |
| `BB:BB:BB:00:02:03` | Fa0/2 | Smartphone2 (via AP2) |
| `BB:BB:BB:00:02:FE` | Fa0/2 | AP2 |
| `DD:DD:DD:00:00:01` | Fa0/3 | R2 (interface LAN) |

#### Tabela de associação do AP1 (bridge)

| MAC | Cliente | Interface |
|-----|---------|-----------|
| `AA:AA:AA:00:01:02` | Notebook1 | Wireless |
| `AA:AA:AA:00:01:03` | Smartphone1 | Wireless |
| `CC:CC:CC:00:00:01` | R1 (interface LAN) | Ethernet (uplink) |

> O AP também aprende MACs e encaminha quadros. Ele é uma **bridge** entre o meio sem fio e o cabo. O MAC do próprio AP não é uma entrada da tabela.

### 8.4 Tabela ARP

#### PC1 (`192.168.1.10`)

| IP | MAC | Observação |
|----|-----|------------|
| `192.168.1.1` | `CC:CC:CC:00:00:01` | Gateway (R1) |
| `192.168.1.2` | `AA:AA:AA:00:01:FE` | AP1 |
| `192.168.1.11` | `AA:AA:AA:00:01:02` | Notebook1 |
| `192.168.1.12` | `AA:AA:AA:00:01:03` | Smartphone1 |

> **Não existe entrada para `192.168.2.10` no PC1.** Como o destino está em outra rede, o PC1 resolve o MAC do **gateway** e envia o quadro para ele. O IP de destino continua sendo `192.168.2.10`.

#### R1

| IP | MAC | Observação |
|----|-----|------------|
| `192.168.1.10` | `AA:AA:AA:00:01:01` | PC1 |
| `192.168.1.11` | `AA:AA:AA:00:01:02` | Notebook1 |
| `192.168.1.12` | `AA:AA:AA:00:01:03` | Smartphone1 |
| `192.168.1.2` | `AA:AA:AA:00:01:FE` | AP1 |
| `10.0.0.2` | `DD:DD:DD:00:00:02` | R2 (link) |

#### PC2 (`192.168.2.10`)

| IP | MAC | Observação |
|----|-----|------------|
| `192.168.2.1` | `DD:DD:DD:00:00:01` | Gateway (R2) |
| `192.168.2.2` | `BB:BB:BB:00:02:FE` | AP2 |
| `192.168.2.11` | `BB:BB:BB:00:02:02` | Notebook2 |
| `192.168.2.12` | `BB:BB:BB:00:02:03` | Smartphone2 |

#### R2

| IP | MAC | Observação |
|----|-----|------------|
| `192.168.2.10` | `BB:BB:BB:00:02:01` | PC2 |
| `192.168.2.11` | `BB:BB:BB:00:02:02` | Notebook2 |
| `192.168.2.12` | `BB:BB:BB:00:02:03` | Smartphone2 |
| `192.168.2.2` | `BB:BB:BB:00:02:FE` | AP2 |
| `10.0.0.1` | `CC:CC:CC:00:00:02` | R1 (link) |

### 8.5 Como o pacote de PC1 chega ao PC2

1. **PC1 monta o pacote IP:** origem `192.168.1.10`, destino `192.168.2.10`.
2. PC1 aplica a máscara `/24` e percebe que `192.168.2.10` está em **outra rede**.
3. PC1 consulta a tabela ARP e resolve o MAC do **gateway** `192.168.1.1` (`CC:CC:CC:00:00:01`).
4. PC1 monta o quadro Ethernet: MAC origem `AA:AA:AA:00:01:01`, MAC destino `CC:CC:CC:00:00:01`.
5. O quadro chega ao **SW1**, que consulta a tabela MAC e encaminha para a porta do R1.
6. **R1** recebe o quadro, remove o cabeçalho Ethernet, consulta a tabela de rotas e vê que `192.168.2.0/24` sai por `10.0.0.2`.
7. R1 faz ARP para `10.0.0.2`, obtém o MAC `DD:DD:DD:00:00:02` e envia o quadro para R2.
8. **R2** recebe, consulta a rota para `192.168.2.0/24`, faz ARP para `192.168.2.10` e entrega o quadro ao PC2.
9. O retorno de PC2 para PC1 segue o caminho inverso, com os gateways correspondentes.

### 8.6 Testes de validação

```bash
# No PC1
ping 192.168.1.1        # gateway
ping 192.168.1.11       # Notebook1 (mesma rede)
ping 192.168.2.10       # PC2 (outra rede)
tracert 192.168.2.10    # caminho: 192.168.1.1 -> 192.168.2.10
arp -a                  # tabela ARP

# No PC2
ping 192.168.1.10       # PC1
traceroute 192.168.1.10 # Linux
```

```text
# No R1 (Cisco)
show ip interface brief
show ip route
show arp
ping 192.168.2.10

# No SW1
show mac address-table
```

**O que deve acontecer:**
- O `ping` entre PC1 e PC2 deve responder.
- O `tracert` deve mostrar o gateway de R1 e o destino.
- A tabela ARP do PC1 deve conter o MAC do gateway.
- A tabela MAC do SW1 deve conter o MAC do PC1, do AP1 e do R1.

---

## 9. Resumo rápido para a prova

- **OSI:** Física, Enlace, Rede, Transporte, Sessão, Apresentação, Aplicação.
- **Switch** = camada 2, usa **MAC**; **roteador** = camada 3, usa **IP**.
- **IP + máscara + gateway + DNS** são a configuração lógica básica.
- **Mesma rede local:** mesmo endereço de rede, mesma máscara, IPs únicos, gateway na mesma sub-rede.
- **Redes diferentes:** sub-redes diferentes, gateways corretos e rotas nos dois roteadores.
- **Tabela MAC:** no switch, MAC → porta; aprende com o MAC de origem; evita flooding.
- **Tabela ARP:** no host/roteador, IP → MAC; necessária para montar o quadro Ethernet.
- **Destino em outra rede:** o ARP resolve o MAC do **gateway**, não o do destino final.
- **Verificação:** `ping`, `tracert`/`traceroute`, `arp -a`, `show ip route`, `show mac address-table`.
- **Wi-Fi:** SSID, WPA2/WPA3, canal, banda e DHCP (ou IP fixo).
