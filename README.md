# ParkControl — Gestão de Estacionamento

Sistema desktop em Java Swing para controlar clientes, veículos, vagas, entradas e saídas de um estacionamento.

![Painel](docs/dashboard.png)

## Funcionalidades

- **Login** de administrador, com mensagens para campos vazios ou credenciais incorretas.
- **Painel** com vagas, movimento, faturamento simulado, tickets perdidos e gráfico de entradas.
- **Planta interativa** com 20 vagas em dois corredores. Em cada vaga, **Ver movimentação** mostra todos os veículos que estacionaram nela, em ordem de chegada, com permanência e valor.
- **Cadastros** de clientes e veículos, com pesquisa, edição e exclusão.
- **Movimentações:** entrada com ticket, saída com cálculo do valor e ticket perdido.
- **Relatórios** por período e histórico de operações.
- **Configurações**, no menu lateral, de tarifa, além de ações de apoio à apresentação.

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
3. Abra `src/view/TelaLogin.java` e use **Run As > Java Application**.
4. Entre com as credenciais de demonstração:

| Usuário | Senha |
|---|---|
| `admin` | `admin` |

Ao abrir, o sistema carrega dados fictícios de demonstração. Os dados ficam só em memória enquanto o programa está aberto; cada nova execução começa de novo com a demonstração.

## Organização do código

```text
ParkControl/
├── src/
│   ├── view/              Janelas (Application Window) e diálogos
│   │   └── componentes/   Botões, tabelas, menu e aparência
│   ├── servico/           Regras de negócio e validações
│   ├── repositorio/       Dados em memória (Maps e Lists) e dados de demonstração
│   ├── modelo/            Classes de dados
│   ├── excecao/           Exceções do sistema
│   └── util/              Formatação de valores
├── test/teste/            Roteiro de testes
└── docs/                  Imagens deste README
```

As janelas chamam os serviços, que aplicam as regras e alteram os dados guardados na `BaseDados` (em memória).

### Janelas

| Classe | Função |
|---|---|
| `TelaLogin` | Autenticação |
| `TelaPrincipal` | Painel com os indicadores do dia |
| `TelaVagas` | Planta de vagas |
| `DialogoMovimentacaoVaga` | Movimentação de uma vaga |
| `TelaClientes` | Clientes e veículos |
| `TelaMovimentacoes` | Entrada, saída e ticket perdido |
| `TelaRelatorios` | Relatórios e histórico |
| `DialogoComprovante` | Ticket de entrada e recibo de saída |
| `DialogoConfiguracoes` | Tarifas e ações de apoio à apresentação |

## Requisitos

| Código | Requisito |
|---|---|
| RF01 | Autenticação de administrador |
| RF02 | Gerenciamento de clientes e veículos |
| RF03 | Controle visual e gerenciamento das vagas |
| RF04 | Registro de entrada, saída e emissão de ticket |
| RF05 | Painel, histórico e relatórios |
| RNF01 | Java Swing, Eclipse e package `view` com Application Window |
| RNF02 | Usabilidade e apresentação visual consistentes |
| RNF03 | Confiabilidade, validações e código organizado |

## Regras de negócio

| Regra | Descrição | Onde está |
|---|---|---|
| RN01 | Vaga ocupada não recebe outro veículo | `ServicoEstacionamento.exigirVagaLivre` |
| RN02 | Dados validados antes da entrada | `ServicoEstacionamento.registrarEntrada` |
| RN03 | Placa não se duplica nem estaciona duas vezes | `ServicoCliente.gravarVeiculo` e `ServicoEstacionamento.verificarPlacaNaoEstacionada` |
| RN04 | Vaga liberada após a saída | `ServicoEstacionamento.concluirSaida` |
| RN05 | Estacionamento lotado bloqueia novas entradas | `ServicoEstacionamento.buscarVagaDisponivel` |
| RN06 | Validação de CPF | `ServicoValidacao.validarCpf` |
| RN07 | Validação de placa (antiga e Mercosul) | `ServicoValidacao.validarPlaca` |
| RN08 | Ticket perdido exige placa e CPF do cliente | `ServicoEstacionamento.registrarTicketPerdido` |
| RN09 | Registro em uso não é excluído | `ServicoCliente.excluirCliente` e `ServicoCliente.excluirVeiculo` |
| RN10 | Operações registradas no histórico | `BaseDados.registrarHistorico` |

## Exceções

Todas herdam de `ExcecaoParkControl`, que estende `Exception`.

| Exceção | Quando ocorre |
|---|---|
| `ExcecaoDadosInvalidos` | CPF, placa ou campo obrigatório inválido |
| `ExcecaoVagaIndisponivel` | Vaga ocupada ou inexistente |
| `ExcecaoEstacionamentoLotado` | Nenhuma vaga livre (estende `ExcecaoVagaIndisponivel`) |
| `ExcecaoVeiculoJaEstacionado` | Placa com movimentação ativa |
| `ExcecaoMovimentacaoNaoEncontrada` | Placa ou ticket sem movimentação ativa |
| `ExcecaoRegistroEmUso` | Alteração ou exclusão de registro com movimentação ativa |

## Tarifa simulada

| Permanência | Valor padrão |
|---|---|
| Até 10 minutos | Grátis |
| Primeira hora | R$ 10,00 |
| Cada hora adicional iniciada | + R$ 5,00 |
| Ticket perdido | + R$ 30,00 |

Os valores podem ser alterados em **Configurações**, no menu lateral.

## Dados

Os registros ficam em memória, em `Map`s e `List`s da classe `BaseDados`: clientes, veículos, vagas, movimentações, histórico e configuração. Ao abrir o programa, `DadosDemonstracao` preenche a base com 8 clientes, 6 veículos, 20 vagas e movimentações de exemplo. Nada é gravado em disco.

- **Configurações > Restaurar dados** descarta as alterações e volta aos dados de demonstração.
- **Configurações > Simular lotação** ocupa todas as vagas livres com veículos fictícios.
