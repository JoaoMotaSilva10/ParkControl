# ParkControl — Gestão de Estacionamento

Sistema desktop em Java Swing para controlar clientes, veículos, vagas, entradas e saídas de um estacionamento.

![Dashboard](docs/dashboard.png)

## Funcionalidades

- **Login** de administrador, com mensagens para campos vazios ou credenciais incorretas.
- **Dashboard** com vagas, movimento, faturamento simulado, tickets perdidos e gráfico de entradas.
- **Planta interativa** com 20 vagas em dois corredores. Em cada vaga, **Ver movimentação** mostra todos os veículos que estacionaram nela, em ordem de chegada, com permanência e valor.
- **Cadastros** de clientes, veículos e colaboradores, com pesquisa, edição e exclusão.
- **Movimentações:** entrada com ticket, saída com cálculo do valor e ticket perdido.
- **Relatórios** por período, histórico de operações e exportação em CSV e TXT.
- **Configurações**, no menu lateral, de tarifa e estacionamento alternativo, além de ações de apoio à apresentação.

| Planta de vagas | Entrada de veículo |
|---|---|
| ![Planta de vagas](docs/vagas.png) | ![Entrada de veículo](docs/entrada.png) |
| **Clientes e veículos** | **Relatórios** |
| ![Clientes e veículos](docs/clientes.png) | ![Relatórios](docs/relatorios.png) |

![Movimentação da vaga](docs/movimentacao_vaga.png)

## Como executar

Requisitos: Java 8 ou superior e Eclipse. Não há bibliotecas externas.

1. No Eclipse, use **File > Import > General > Existing Projects into Workspace**.
2. Escolha a pasta do projeto, ou **Select archive file** para importar o ZIP, e conclua.
3. Abra `src/view/LoginWindow.java` e use **Run As > Java Application**.
4. Entre com as credenciais de demonstração:

| Usuário | Senha |
|---|---|
| `admin` | `admin` |

Na primeira execução, o sistema cria dados fictícios na pasta `dados/`.

## Organização do código

```text
ParkControl/
├── src/
│   ├── view/              Janelas (Application Window) e diálogos
│   │   └── componentes/   Botões, tabelas, menu e aparência
│   ├── service/           Regras de negócio e validações
│   ├── repository/        Leitura e gravação dos arquivos CSV
│   ├── model/             Classes de dados
│   ├── exception/         Exceções do sistema
│   └── util/              Formatação de valores
├── test/teste/            Roteiro de testes
├── docs/                  Imagens deste README
└── dados/                 Arquivos CSV, criados na primeira execução
```

As janelas chamam os services, que aplicam as regras e usam o repository para gravar. Cada operação trabalha em uma cópia dos dados, que só substitui a atual depois de salva.

### Janelas

| Classe | Função |
|---|---|
| `LoginWindow` | Autenticação |
| `MainWindow` | Dashboard |
| `ParkingWindow` | Planta de vagas |
| `MovimentacaoVagaDialog` | Movimentação de uma vaga |
| `ClientsWindow` | Clientes e veículos |
| `EmployeesWindow` | Colaboradores |
| `MovementWindow` | Entrada, saída e ticket perdido |
| `ReportsWindow` | Relatórios e histórico |

## Requisitos

| Código | Requisito |
|---|---|
| RF01 | Autenticação de administrador |
| RF02 | Gerenciamento de clientes, colaboradores e veículos |
| RF03 | Controle visual e gerenciamento das vagas |
| RF04 | Registro de entrada, saída e emissão de ticket |
| RF05 | Dashboard, histórico e relatórios |
| RNF01 | Java Swing, Eclipse e package `view` com Application Window |
| RNF02 | Usabilidade e apresentação visual consistentes |
| RNF03 | Confiabilidade, validações e código organizado |

## Regras de negócio

| Regra | Descrição | Onde está |
|---|---|---|
| RN01 | Vaga ocupada não recebe outro veículo | `EstacionamentoService.exigirVagaLivre` |
| RN02 | Dados validados antes da entrada | `EstacionamentoService.registrarEntrada` |
| RN03 | Placa não se duplica nem estaciona duas vezes | `ClienteService.gravarVeiculo` e `EstacionamentoService.verificarPlacaNaoEstacionada` |
| RN04 | Vaga liberada após a saída | `EstacionamentoService.concluirSaida` |
| RN05 | Aviso de lotação com estacionamento alternativo | `EstacionamentoService.montarMensagemLotacao` |
| RN06 | Validação de CPF | `ValidacaoService.validarCpf` |
| RN07 | Validação de placa (antiga e Mercosul) | `ValidacaoService.validarPlaca` |
| RN08 | Ticket perdido exige placa e CPF do cliente | `EstacionamentoService.registrarTicketPerdido` |
| RN09 | Registro em uso não é excluído | `ClienteService.excluirCliente` e `ClienteService.excluirVeiculo` |
| RN10 | Operações registradas no histórico | `BaseDados.registrarHistorico` |

## Exceções

Todas herdam de `ParkControlException`, que estende `Exception`.

| Exceção | Quando ocorre |
|---|---|
| `DadosInvalidosException` | CPF, placa ou campo obrigatório inválido |
| `VagaIndisponivelException` | Vaga ocupada ou inexistente |
| `EstacionamentoLotadoException` | Nenhuma vaga livre (estende `VagaIndisponivelException`) |
| `VeiculoJaEstacionadoException` | Placa com movimentação ativa |
| `MovimentacaoNaoEncontradaException` | Placa ou ticket sem movimentação ativa |
| `RegistroEmUsoException` | Alteração ou exclusão de registro com movimentação ativa |
| `ArquivoDadosException` | Falha ao ler ou gravar arquivos |

## Tarifa simulada

| Permanência | Valor padrão |
|---|---|
| Até 10 minutos | Grátis |
| Primeira hora | R$ 10,00 |
| Cada hora adicional iniciada | + R$ 5,00 |
| Ticket perdido | + R$ 30,00 |

Os valores podem ser alterados em **Configurações**, no menu lateral.

## Dados

Os registros ficam em arquivos CSV (UTF-8, separados por `;`) na pasta `dados/`: clientes, veículos, colaboradores, vagas, movimentações, histórico e configuração.

- Se um arquivo estiver corrompido, o sistema oferece guardar uma cópia e recriar os dados de demonstração.
- **Configurações > Restaurar dados** volta ao estado inicial, guardando uma cópia em `dados/backup_...`.
- **Configurações > Simular lotação** ocupa todas as vagas livres com veículos fictícios.
