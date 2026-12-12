# RotaVerde · Sistema de Gerenciamento de Aluguel de Veículos

**Projeto unificado das disciplinas:**
- **Linguagem de programação 2** · IFBA, Campus Vitória da Conquista
- **Estruturas de Dados** · IFBA, Campus Vitória da Conquista

Aplicativo desktop em **Java + JavaFX** para o tópico **C.2 (Reservas e Aluguéis)** da disciplina
de **Estruturas de Dados** — Grupo C.2, Bacharelado em Sistemas de Informação,
IFBA Campus Vitória da Conquista.

---

## 1. O que o app faz

| Perfil | Telas | Principais operações |
|---|---|---|
| **Cliente** | C1 login · C2 início · C3 disponíveis · C4 detalhe · C5 nova reserva · C6 confirmada · C7 fila de espera · C8 reservas históricas · C9 histórico | buscar por período, reservar por veículo ou por categoria, entrar/acompanhar a fila FIFO, cancelar antes da retirada, consultar histórico |
| **Atendente** | A1 operação do dia · A2 retirada com checklist · A3 devolução com vistoria · A4 cancelamentos | registrar retirada (veículo vira "alugado"), registrar devolução (calcula valor, avaria manda para manutenção), cancelar no balcão com promoção da fila |
| **Gestão** | G1 painel · G2 relatórios · G3 frota · G4 cadastro | utilização da frota, receita do mês, locações por categoria, ranking de veículos e de clientes, cadastro de veículo e categoria |

### Estruturas de dados (o núcleo da disciplina)

| Estrutura | Onde está | Para quê |
|---|---|---|
| `ArrayList` (lista dinâmica) | `LocadoraService`: `clientes`, `veiculos`, `reservasAtivas`, `historico` | cadastros, buscas e o histórico completo de contratos |
| `ArrayDeque` (fila FIFO) | `LocadoraService.filasPorCategoria`, `filaDeRetiradas` | ordem de chegada na espera e ordem das retiradas do balcão |
| `PriorityQueue` | `LocadoraService.buscarDisponiveisPorCategoria` + `Veiculo.compareTo` | associação automática: menor diária, desempate pela **placa** |

Métodos do relatório presentes com o mesmo nome e comportamento:
`cadastrarCliente`, `buscarClientePorDocumento`, `solicitarReservaPorVeiculo`,
`solicitarReservaPorCategoria`, `verificarDisponibilidade`, `existeConflitoDePeriodo`,
`associarVeiculoAutomaticamente`, `adicionarNaFilaDeEspera`, `consultarPosicaoNaFila`,
`cancelarReserva`, `promoverProximaReserva`, `registrarRetirada`, `registrarDevolucao`,
`calcularValorTotal`, `identificarVeiculosMaisUtilizados`, `identificarClientesComMaisLocacoes`.

---

## 2. Como rodar

### 2.1 Só quero ver funcionando (modo demonstração, armazenamento local JSON)

```bash
java -jar target/rotaverde-1.0.0.jar
```

Sem nenhuma configuração, o app sobe com **armazenamento local em arquivos JSON** (`rotaverde-data/data/` dentro da pasta do projeto) já preenchido com dados de demonstração. Funciona offline, inclusive na apresentação. Os dados persistem entre execuções.

### 2.2 Do código (VS Code)

O projeto traz o **Maven Wrapper**: você **não precisa instalar o Maven**.

```bash
mvnw.cmd javafx:run     # Windows
./mvnw javafx:run       # Linux / macOS
```

Para gerar o executável:

```bash
mvnw.cmd clean package -DskipTests      # Windows
./mvnw clean package -DskipTests        # Linux / macOS
```

O JAR gerado (`target/rotaverde-1.0.0.jar`) é um **fat JAR** com todas as dependências (JavaFX + Jackson) incluídas — roda em Windows, Linux e macOS.

Requisitos: **JDK 21** (e VS Code, se quiser editar). Guia do VS Code + explicação do Maven: **[`GUIA-VSCODE.md`](GUIA-VSCODE.md)**.

---

## 3. Contas de demonstração (senha `123456`)

| Perfil | Login |
|---|---|
| Cliente | `marina.duarte@email.com` (ou CPF `482.101.733-10`) |
| Atendente | `atendente@rotaverse.com` |
| Gestão | `gestao@rotaverse.com` |

O seletor de perfil na tela de login precisa bater com o usuário: um cliente não entra na aba "Gestão".

---

## 4. Roteiro rápido de apresentação (5 minutos)

1. **Cliente · C2** — datas de retirada e devolução → *Ver disponibilidade*.
2. **C3** — a lista já vem na ordem da fila de prioridade (menor diária primeiro).
3. **C4** — calendário do período, conflito verificado e total estimado.
4. **C5** — escolha *Por categoria* e confirme: o sistema associa automaticamente o veículo de menor diária (empate pela placa).
5. **C7** — se não houver veículo, a reserva entra na fila FIFO e mostra "2º de 4".
6. **Atendente · A3** — devolução com vistoria: marque o risco e veja a franquia entrar no total; o veículo vai para manutenção e **não** promove a fila.
7. **Gestão · G1/G2** — utilização da frota, receita do mês, ranking de veículos e de clientes.

Atalho para demonstrar a promoção da fila: **Atendente · A4**, cancele a reserva de um SUV e veja o primeiro da fila ser promovido; depois **Cliente · C8** mostra a reserva já confirmada.

---

## 5. Estrutura do projeto

```
rotaverse/
├── pom.xml                          Maven (JavaFX, Jackson, shade)
├── .vscode/                         tarefas, depuração e extensões do VS Code
├── mvnw / mvnw.cmd                  Maven Wrapper (baixa o Maven sozinho)
├── compilar.bat / compilar.sh       compilação sem Maven (javac)
├── gerar-jar.bat                    gera o .jar pelo Maven Wrapper (acha o JAVA_HOME sozinho)
├── .gitignore                       ignora target/, configs de IDE, etc.
├── README.md                        visão geral, estruturas de dados e roteiro de apresentação
├── rotaverde-data/                  dados locais JSON (criado em tempo de execução, não versionado)
├── out/                             saída de compilação manual (não versionado)
├── target/                          build do Maven (não versionado)
└── src/main/
    ├── java/br/edu/ifba/rotaverse/
    │   ├── App.java                 janela, navegação, sessão
    │   ├── Launcher.java            main do JAR
    │   ├── model/                   Cliente, Veiculo, Reserva, Contrato, CategoriaVeiculo, enums
    │   ├── dao/                     LocalStorage, LocalUsuarioDAO, LocalVeiculoDAO, LocalReservaDAO, LocalContratoDAO
    │   ├── service/LocadoraService  núcleo: listas, filas, prioridade, regras
    │   ├── ui/                      Layout, Ui, Icone, Contexto, componentes e telas
    │   └── dev/                     Captura.java (telas), FluxoTeste.java (teste do núcleo)
    │                                e Diagnostico.java (diagnóstico do armazenamento local)
    └── resources/
        ├── application.properties   configuração do armazenamento local (vazio)
        └── br/edu/ifba/rotaverse/   estilo.css e imagens dos veículos
```

---

## 6. Verificações já executadas

```bash
# teste do núcleo (não abre janela): fila FIFO, prioridade, conflito, retirada,
# devolução com e sem avaria, valor do contrato e rankings
java -cp target/rotaverde-1.0.0.jar br.edu.ifba.rotaverse.dev.FluxoTeste

# diagnóstico do armazenamento local
java -cp target/rotaverde-1.0.0.jar br.edu.ifba.rotaverse.dev.Diagnostico
```

Resultado esperado: `=== Todos os fluxos passaram ===` — validado com armazenamento local JSON.

---

## 7. Convenção dos comentários no código

- `/** Título curto */` logo acima de cada classe ou enum, indicando o que o arquivo é.
- `// Título de seção` dividindo os blocos internos (uma linha, sem parágrafo).
- Nada de bloco explicativo longo: a leitura do código é direta.

---

## 8. Observações de escopo

- Pagamento, multa por atraso e app exclusivo do motorista ficam fora do recorte C.2, como no relatório — aparecem apenas como trabalho futuro.
- O valor exibido nas telas de reserva é **estimativa** (diárias × tarifa + proteção básica). O valor definitivo é o **do contrato**, calculado na devolução.
- A senha é comparada em texto puro nesta versão acadêmica. Para produção, use hash (BCrypt).