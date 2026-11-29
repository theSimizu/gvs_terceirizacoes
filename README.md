<a id="topo"></a>

<div align="center">

<img src="desktop/src/main/resources/images/logo.png" alt="Logo Grupo GVS" width="240" />

<h1>GVS Terceirizações</h1>

<p>
  <strong>Sistema desktop em JavaFX integrado a uma API REST Spring Boot com persistência em MySQL</strong><br />
  Gestão acadêmica de clientes, prestadores, contratos, ordens de serviço e histórico operacional.
</p>

<p>
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25" />
  <img src="https://img.shields.io/badge/JavaFX-25.0.5-005B8F?style=for-the-badge&logo=openjdk&logoColor=white" alt="JavaFX 25.0.5" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.2" />
  <img src="https://img.shields.io/badge/OpenFeign-HTTP_Client-005B8F?style=for-the-badge&logo=spring&logoColor=white" alt="OpenFeign" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8" />
  <img src="https://img.shields.io/badge/Docker_Compose-v2-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker Compose" />
  <img src="https://img.shields.io/badge/Auth-JWT_HS256-2F2F2F?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT HS256" />
  <img src="https://img.shields.io/badge/Testes-194_aprovados-2EA44F?style=for-the-badge&logo=junit5&logoColor=white" alt="194 testes aprovados" />
</p>

<p>
  <a href="#sobre-o-projeto">Sobre</a> •
  <a href="#funcionalidades">Funcionalidades</a> •
  <a href="#arquitetura">Arquitetura</a> •
  <a href="#como-executar">Como Executar</a> •
  <a href="#perfis-de-acesso">Perfis de Acesso</a> •
  <a href="#acessibilidade">Acessibilidade</a> •
  <a href="#testes-e-validacao">Testes</a> •
  <a href="#documentacao">Documentação</a> •
  <a href="#equipe">Equipe</a>
</p>

</div>

---

## 📑 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Arquitetura e Fluxos](#arquitetura)
- [Organização do Repositório](#organizacao)
- [Requisitos](#requisitos)
- [Como Executar](#como-executar)
  - [1. Preparar o servidor (Docker Compose)](#1-preparar-o-servidor)
  - [2. Abrir o desktop no Windows](#2-abrir-o-desktop)
  - [3. Conectar três máquinas na rede local](#3-conectar-tres-maquinas)
  - [Alternativa sem Docker](#alternativa-sem-docker)
- [Perfis de Acesso](#perfis-de-acesso)
- [Aparência e Acessibilidade Visual](#acessibilidade)
- [Testes e Validação](#testes-e-validacao)
- [Documentação](#documentacao)
- [Estado da Implementação](#estado-da-implementacao)
- [Equipe — Grupo H](#equipe)

---

<a id="sobre-o-projeto"></a>

## 🎯 Sobre o Projeto

O **GVS Terceirizações** é uma aplicação acadêmica multi-módulo desenvolvida em **Java 25** para centralizar a operação de empresas de terceirização. A interface desktop em **JavaFX** comunica-se via **Spring Cloud OpenFeign** com uma **API REST em Spring Boot**, que aplica as regras de negócio, autentica sessões com **JWT** e persiste os dados em **MySQL 8**.

| Camada | Stack Principal | Papel |
| :--- | :--- | :--- |
| **Desktop** | Java 25, JavaFX 25.0.5, Spring Boot (non-web), OpenFeign | Interface gráfica, validação de formulários, indicadores, acessibilidade e sessão local |
| **Backend** | Java 25, Spring Boot 4.2, Spring Data JPA, JJWT, Springdoc OpenAPI | API REST, regras de domínio, autenticação JWT, autorização por perfil e persistência |
| **Banco & Infra** | MySQL 8, Docker Compose v2, Maven Wrapper, H2 (testes) | Armazenamento relacional persistente, conteinerização do servidor e builds reproduzíveis |

---

<a id="funcionalidades"></a>

## ✨ Funcionalidades

- **Autenticação e controle de acesso:** login, cadastro de contas e perfis `adm` / `user`, com permissões validadas diretamente no banco a cada requisição pela API.
- **Gestão completa de cadastros:** consulta e manutenção de **clientes**, **prestadores**, **contratos** e **ordens de serviço**, respeitando o perfil do usuário.
- **Clientes PF/PJ e contato rápido:** suporte a CPF e CNPJ com validação de duplicidade, visualização em **cartões** ou **tabela** e abertura direta de conversa no **WhatsApp** (`wa.me`) a partir do telefone cadastrado.
- **Painel de indicadores e auditoria:** dashboard com métricas operacionais, acompanhamento de status e registro auxiliar de histórico das operações.
- **Iniciador para Windows (`Iniciar-GVS.cmd`):** detecta o JDK 25, configura o endereço do servidor, testa a conexão com a API e abre o aplicativo JavaFX.
- **Personalização e acessibilidade visual:** alternância instantânea entre tema claro/escuro, ajuste de fonte de **80% a 200%**, alto contraste, paleta alternativa e redução de animações.

---

<a id="arquitetura"></a>

## 🏗️ Arquitetura e Fluxos

### Topologia Cliente-Servidor

Uma das máquinas executa a API e o MySQL (via Docker Compose) e também pode rodar o cliente desktop. Outras estações na mesma rede local apontam o desktop para o IPv4 do servidor — sem precisar instalar o banco nem compartilhar suas credenciais.

```mermaid
flowchart LR
    subgraph Rede["Rede Local (HTTP / JSON + Bearer JWT)"]
        PC1["🖥️ Desktop JavaFX · PC 1"]
        PC2["🖥️ Desktop JavaFX · PC 2"]
        PC3["🖥️ Desktop JavaFX · PC 3"]
    end

    subgraph Servidor["Servidor (Docker Compose)"]
        API["⚙️ API Spring Boot<br/>Porta 8080"]
        DB[("🗄️ MySQL 8<br/>Volume persistente")]
    end

    PC1 -->|OpenFeign| API
    PC2 -->|OpenFeign| API
    PC3 -->|OpenFeign| API
    API -->|Spring Data JPA / JDBC| DB
```

### Modelo de Domínio

```mermaid
classDiagram
    Client "1" <-- "0..*" Contract : client
    Provider "1" <-- "0..*" Contract : provider
    Contract "1" <-- "0..*" ServiceOrder : contract
    User --> UserRole : role

    class History {
        UUID id
        String action
        String entity
        String documentId
        Map details
        Instant date
    }
```

> [!NOTE]
> `History.documentId` é uma referência textual auxiliar, não uma chave estrangeira JPA para todas as entidades. Para detalhes de contratos JSON, rotas e tratamento de erros, consulte [docs/ARQUITETURA.md](docs/ARQUITETURA.md).

<details>
<summary><strong>🔐 Ver fluxo de autenticação JWT e autorização por perfil</strong></summary>

```mermaid
sequenceDiagram
    participant UI as Desktop (JavaFX)
    participant F as Filtro JWT
    participant DB as MySQL
    participant S as Controller / Service

    UI->>F: Requisição HTTP com Authorization: Bearer <token>
    F->>F: Validar assinatura HS256 e expiração
    F->>DB: Consultar conta e perfil atual
    DB-->>F: Perfil atual (ADM ou USER)
    alt Operação autorizada
        F->>S: Encaminhar requisição
        S-->>UI: Resposta HTTP 2xx
    else Perfil insuficiente
        F-->>UI: HTTP 403 Forbidden
    end
```

</details>

---

<a id="organizacao"></a>

## 📁 Organização do Repositório

```text
gvs-terceirizacoes/
├── backend/   # API REST Spring Boot, segurança JWT, JPA/MySQL e Docker Compose
├── desktop/   # Cliente JavaFX, clientes OpenFeign, sessão local e iniciador Windows
└── docs/      # Arquitetura, instalação em rede, testes, Javadoc e conceitos de POO
```

| Diretório | Responsabilidade |
| :--- | :--- |
| [`backend/`](backend/) | API REST, autenticação, autorização, regras de aplicação e persistência JPA/MySQL |
| [`desktop/`](desktop/) | Interface JavaFX, clientes Feign, sessão local, formulários, indicadores e acessibilidade |
| [`docs/`](docs/) | Arquitetura, instalação e rede, roteiro de testes, geração de Javadoc e conceitos de POO |

> [!TIP]
> Os módulos `backend/` e `desktop/` possuem `pom.xml` e **Maven Wrappers** próprios (`mvnw` / `mvnw.cmd`). Execute sempre os comandos Maven **dentro do módulo desejado**.

---

<a id="requisitos"></a>

## ⚙️ Requisitos

| Cenário | O que preparar |
| :--- | :--- |
| **Servidor com Docker** | Docker com containers Linux e Docker Compose v2 (API e MySQL 8 executam nos containers) |
| **Desktop no Windows** | **JDK 25 completo** (`java` e `javac`), ambiente gráfico e acesso de rede à API |
| **Desenvolvimento e testes** | JDK 25 completo; cada módulo utiliza seu próprio Maven Wrapper |
| **Geração de Javadoc** | JDK 25 com utilitário `javadoc` |

- Não é necessário instalar o Maven separadamente.
- A primeira execução precisa de internet para baixar o Maven Wrapper e as dependências (o projeto usa dependências Spring `SNAPSHOT`).
- O build do servidor via Docker usa seu próprio Java 25; o JDK 25 local é necessário para rodar o desktop ou desenvolver fora dos containers.
- O desktop ainda não é um instalador independente: mantenha a pasta `desktop/` completa e extraia o ZIP antes de executar.

---

<a id="como-executar"></a>

## 🚀 Como Executar

<a id="1-preparar-o-servidor"></a>

### 1. Preparar o servidor (Docker Compose)

Siga o [guia completo do servidor](backend/README_SERVIDOR.md). Na primeira instalação, copie `backend/.env.example` para `backend/.env` e preencha as senhas do banco, o segredo JWT e, se necessário, os dados do primeiro administrador.

> [!IMPORTANT]
> **Preserve um `.env` já existente.** Não há senha administrativa padrão no código. As senhas do banco e o segredo JWT devem permanecer somente no servidor, fora do Git.

Com o `.env` configurado, execute a partir da raiz do projeto:

```powershell
cd backend
docker compose config --quiet
docker compose up --build -d
docker compose ps
```

Aguarde a API inicializar. Na porta padrão, [http://localhost:8080/](http://localhost:8080/) deve responder com:

```text
GVS Terceirizacoes API is running
```

> [!CAUTION]
> O MySQL armazena os dados em um volume persistente. **Não execute `docker compose down -v`** em uma instalação com dados, pois isso remove o volume do banco.

<a id="2-abrir-o-desktop"></a>

### 2. Abrir o desktop no Windows

Com a API em execução, abra a pasta `desktop/` e dê dois cliques em **[Iniciar-GVS.cmd](desktop/Iniciar-GVS.cmd)**. Quando solicitado, informe o endereço do servidor:

| Onde o desktop está rodando | Endereço no iniciador |
| :--- | :--- |
| Mesmo computador da API | `localhost` |
| Outro computador na mesma rede | IPv4 do servidor (ex.: `192.168.1.20`) |
| API em porta diferente de 8080 | IP e porta (ex.: `192.168.1.20:9090`) |

- Se o iniciador pedir o Java, informe a pasta do **JDK 25 sem o `bin`** (ex.: `C:\Program Files\Java\jdk-25`).
- O iniciador testa a conexão com a API, prepara as dependências via Maven Wrapper e inicia o JavaFX.
- Mantenha a janela de acompanhamento aberta durante o uso. A primeira abertura pode demorar devido aos downloads iniciais.
- O iniciador usa caminho relativo para as classes, contornando a falha de carregamento observada com `javafx:run` no Windows. Consulte [desktop/COMO_ABRIR.md](desktop/COMO_ABRIR.md) para detalhes e diagnóstico.

<a id="3-conectar-tres-maquinas"></a>

### 3. Conectar três máquinas na rede local

| Máquina | Função |
| :--- | :--- |
| **PC 1 — Servidor** | Executa MySQL, API e, opcionalmente, uma instância do desktop |
| **PC 2 — Estação** | Executa o desktop conectado ao IPv4 do PC 1 |
| **PC 3 — Estação** | Executa o desktop conectado ao mesmo IPv4, com conta própria |

Os computadores devem estar na mesma rede local com a porta da API liberada no firewall, e o servidor precisa permanecer ligado. Nas estações clientes, use sempre o IPv4 do servidor (nunca `localhost`).

Consulte o [roteiro de instalação e rede](docs/INSTALACAO_E_REDE.md) para os passos detalhados. **O ensaio físico nas três máquinas continua pendente.**

<a id="alternativa-sem-docker"></a>

<details>
<summary><strong>🛠️ Alternativa de desenvolvimento sem Docker</strong></summary>

Também é possível preparar uma instância local do MySQL e executar o backend diretamente com Maven dentro da pasta `backend/`:

```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
./mvnw spring-boot:run
```

Nesse modo, configure previamente as variáveis de ambiente `PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` conforme o [guia de instalação](docs/INSTALACAO_E_REDE.md), pois o comando Maven não carrega o arquivo `.env` automaticamente.

</details>

---

<a id="perfis-de-acesso"></a>

## 🔐 Perfis de Acesso

O cadastro público cria contas com perfil `user`. O primeiro administrador é configurado pelo servidor, conforme descrito em [backend/PERFIS_DE_ACESSO.md](backend/PERFIS_DE_ACESSO.md).

| Ação | `user` | `adm` |
| :--- | :---: | :---: |
| Consultar painel, cadastros, ordens e histórico | ✅ | ✅ |
| Criar/editar ordens de serviço e atualizar status | ✅ | ✅ |
| Criar/editar clientes, prestadores e contratos | ❌ | ✅ |
| Excluir registros operacionais | ❌ | ✅ |

O backend verifica o perfil **atual no banco** a cada requisição protegida; a interface gráfica adapta seus controles de acordo com o perfil retornado pela API.

---

<a id="acessibilidade"></a>

## ♿ Aparência e Acessibilidade Visual

Os controles ficam disponíveis no topo da janela — inclusive nas telas de login e cadastro — e são aplicados instantaneamente sem recarregar formulários em edição:

| Controle / Atalho | Comportamento |
| :--- | :--- |
| **Tema** | Alterna entre tema claro e tema escuro |
| **A− / A+** (`Ctrl+-` / `Ctrl++`) | Ajusta o tamanho do texto de **80% a 200%** em passos de 10% |
| **Restaurar fonte** (`Ctrl+0`) | Volta somente o tamanho do texto para 100% |
| **Acessibilidade** (`Ctrl+,`) | Abre opções de **alto contraste**, **paleta alternativa** e **redução de animações** |
| **Navegação por teclado** | `Tab` / `Shift+Tab`, foco visível e informações dos gráficos também exibidas em texto |

As preferências são salvas localmente por computador (`%USERPROFILE%\.gvs-terceirizacoes\appearance.properties`), separadas da conta e da sessão. Fechar o desktop encerra apenas o cliente local, mantendo API e MySQL em execução.

> [!NOTE]
> Consulte [desktop/ACESSIBILIDADE.md](desktop/ACESSIBILIDADE.md) para detalhes de implementação, atalhos e limites de validação. Esses recursos orientam a experiência visual, mas **não representam certificação WCAG** nem substituem testes com usuários reais e tecnologias assistivas.

---

<a id="testes-e-validacao"></a>

## 🧪 Testes e Validação

Com o **JDK 25** configurado, execute os testes dentro de cada módulo:

```powershell
# Na pasta backend/ (usa H2 em memória; veja pré-requisitos no guia de testes)
.\mvnw.cmd test

# Na pasta desktop/ (inclui testes JavaFX; requer ambiente gráfico)
.\mvnw.cmd test
```

| Evidência registrada | Resultado |
| :--- | :--- |
| **Desktop** — 29/11/2026 | **155 testes aprovados** (sem falhas, erros ou ignorados) |
| **Backend** — 29/11/2026 | **39 testes aprovados** (incluindo CPF/CNPJ, duplicidade e compatibilidade com clientes existentes) |
| **Revisão visual** | Login, cadastro de conta e modal de cliente conferidos; entrada e painel de acessibilidade verificados em escuro/alto contraste/fonte 200% em prévia isolada |

Os relatórios automatizados são gerados em `target/surefire-reports/` de cada módulo. As execuções registradas possuem datas e escopos distintos e não substituem uma revisão visual completa, o ensaio físico em três computadores ou a validação de backup/restauração. Consulte [docs/TESTES_E_JAVADOC.md](docs/TESTES_E_JAVADOC.md).

---

<a id="documentacao"></a>

## 📚 Documentação

| Documento | Descrição |
| :--- | :--- |
| [Arquitetura, domínio e fluxos](docs/ARQUITETURA.md) | Camadas, entidades, contratos JSON, JWT e tratamento de erros |
| [Instalação e rede (3 máquinas)](docs/INSTALACAO_E_REDE.md) | Preparação do ambiente, conexão em rede local e roteiro de ensaio |
| [Testes e Javadoc](docs/TESTES_E_JAVADOC.md) | Execução das suítes de testes e geração da documentação Javadoc |
| [Conceitos de POO](docs/CONCEITOS_POO.md) | Conceitos de orientação a objetos aplicados no projeto |
| [Servidor com Docker Compose](backend/README_SERVIDOR.md) | Configuração do `.env`, subida e operação de API + MySQL |
| [Perfis de acesso e primeiro ADM](backend/PERFIS_DE_ACESSO.md) | Matriz de permissões, bootstrap do primeiro administrador e migração |
| [Como abrir o desktop no Windows](desktop/COMO_ABRIR.md) | Uso do `Iniciar-GVS.cmd`, detecção de JDK e diagnóstico |
| [Clientes, CPF/CNPJ e WhatsApp](desktop/CLIENTES_E_CONTATOS.md) | Cadastro PF/PJ, cartões de contato e integração com links `wa.me` |
| [Aparência e acessibilidade visual](desktop/ACESSIBILIDADE.md) | Temas, ampliação de fonte, atalhos, paleta alternativa e limites |

---

<a id="estado-da-implementacao"></a>

## 🧭 Estado da Implementação

O domínio atual opera centrado em **contratos**. Recursos do escopo revisado — como projetos coordenados por administrador, catálogo de tipos de serviço, prestações, equipes, pagamentos e avaliações — ainda demandam alinhamento com a implementação (veja [docs/ARQUITETURA.md](docs/ARQUITETURA.md)).

### Pendências conhecidas

- [ ] Revisão visual completa de todos os formulários, temas e escalas de fonte, além de testes com usuários e tecnologias assistivas.
- [ ] Teste completo de cadastro e persistência pela interface real e ensaio físico com três computadores na rede local.
- [ ] Procedimento formal de backup/restauração do MySQL e empacotamento do desktop como distribuidor independente.

---

<a id="equipe"></a>

## 👥 Equipe — Grupo H

Projeto Interdisciplinar do **3º semestre** do Curso Superior de Tecnologia em **Análise e Desenvolvimento de Sistemas (ADS)** — **FATEC Indaiatuba – Dr. Archimedes Lammoglia** (Centro Paula Souza, 2026).

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/danibianchi">
        <img src="https://github.com/danibianchi.png?size=100" width="90" alt="Daniela Vanessa Bianchi" /><br />
        <sub><b>Daniela Bianchi</b></sub>
      </a><br />
      <sub><code>@danibianchi</code></sub>
    </td>
    <td align="center">
      <a href="https://github.com/FilipePuerta">
        <img src="https://github.com/FilipePuerta.png?size=100" width="90" alt="Filipe Pinheiro Puerta" /><br />
        <sub><b>Filipe Puerta</b></sub>
      </a><br />
      <sub><code>@FilipePuerta</code></sub>
    </td>
    <td align="center">
      <a href="https://github.com/lbpb293">
        <img src="https://github.com/lbpb293.png?size=100" width="90" alt="Luis Bernardo Pessanha Batista" /><br />
        <sub><b>Luis Bernardo</b></sub>
      </a><br />
      <sub><code>@lbpb293</code></sub>
    </td>
    <td align="center">
      <a href="https://github.com/mcroceg">
        <img src="https://github.com/mcroceg.png?size=100" width="90" alt="Matheus Croce Garcia" /><br />
        <sub><b>Matheus Croce</b></sub>
      </a><br />
      <sub><code>@mcroceg</code></sub>
    </td>
    <td align="center">
      <a href="https://github.com/theSimizu">
        <img src="https://github.com/theSimizu.png?size=100" width="90" alt="Vitor Simizu" /><br />
        <sub><b>Vitor Simizu</b></sub>
      </a><br />
      <sub><code>@theSimizu</code></sub>
    </td>
  </tr>
</table>

---

<div align="center">
  <a href="#topo">⬆️ Voltar ao topo</a>
</div>
