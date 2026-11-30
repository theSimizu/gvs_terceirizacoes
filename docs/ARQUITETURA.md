# Arquitetura e comportamento atual

## Componentes

```mermaid
flowchart LR
    A[Desktop JavaFX · PC 1] -->|HTTP / JSON| API[API Spring Boot]
    B[Desktop JavaFX · PC 2] -->|HTTP / JSON| API
    C[Desktop JavaFX · PC 3] -->|HTTP / JSON| API
    API -->|JPA / Hibernate / JDBC| DB[(MySQL central)]
```

Uma das máquinas pode executar a API, o MySQL e um desktop. As outras executam o desktop apontando para a mesma API. As credenciais do banco são utilizadas pela API; o desktop utiliza sua conta e o token de sessão.

O transporte configurado atualmente é HTTP na intranet. HTTPS não está configurado pelo projeto.

## Camadas

| Módulo/pacote | Responsabilidade |
|---|---|
| Backend `controller` | Receber requisições, validar DTOs e encaminhar operações |
| Backend `service` | Aplicar as regras existentes, coordenar transações e construir respostas |
| Backend `repository` | Consultas e persistência por interfaces Spring Data JPA |
| Backend `entity` | Representar tabelas e relacionamentos |
| Backend `config` | Filtro JWT, autorização, configuração HTTP e OpenAPI |
| Backend `dto` / `exception` | Contratos JSON e tradução de falhas em respostas HTTP |
| Desktop `ui` | Navegação, controles, tabelas e formulários JavaFX |
| Desktop `validation` | Conferir dados antes de enviar o formulário |
| Desktop `service` | Coordenar chamadas, preservar/traduzir erros e calcular indicadores |
| Desktop `api` | Clientes Feign, token e decoder de erros |
| Desktop `session` / `config` | Estado da sessão, arquivo local, URL e prazos de comunicação |

O desktop inicia um contexto Spring sem servidor web. `DesktopFxApplication` integra esse contexto ao ciclo JavaFX. `FxAsync` executa rede/processamento fora da thread dos controles e entrega os callbacks ao ciclo JavaFX.

## Modelo persistido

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

`History.documentId` é uma referência textual auxiliar, não uma associação JPA com chave estrangeira para todas as entidades. A figura não cria vínculos de autoria que não existem no código.

| Entidade | Características atuais |
|---|---|
| `User` | UUID, nome, e-mail único, senha BCrypt, perfil e timestamps |
| `Client` | Pessoa física/jurídica, CPF/CNPJ único com normalização, um e-mail/telefone/endereço e situação |
| `Provider` | Documento, especialidade, contato e disponível/ocupado; sem subtipos |
| `Contract` | Exatamente um cliente e um prestador, período, valor e situação |
| `ServiceOrder` | Exatamente um contrato, descrição, data de execução, situação e timestamps |
| `History` | Ação, entidade, referência textual, detalhes JSON e data |

Datas operacionais usam `LocalDate`; timestamps usam `Instant`. Valores monetários usam `BigDecimal`. Os IDs públicos são UUIDs no campo `id`.

Estados JSON:

- Cliente: `active`, `inactive`.
- Contrato: `active`, `closed`.
- Ordem: `pending`, `in_progress`, `completed`, `canceled`.
- Conta: `adm`, `user`. O banco persiste os nomes `ADM` e `USER`.

## Autenticação e autorização

1. `UserService` normaliza o e-mail e compara a senha com o hash BCrypt.
2. `JwtService` emite JWT HS256 com identidade, nome, e-mail, perfil e expiração configurada. O prazo padrão é oito horas.
3. `AuthTokenInterceptor` acrescenta `Authorization: Bearer ...` às chamadas Feign com sessão.
4. `JwtAuthenticationFilter` valida assinatura/expiração, busca a conta e consulta `AccessPolicy` com o perfil **atual no banco**.
5. A operação prossegue ou retorna 401/403.

```mermaid
sequenceDiagram
    participant UI as Desktop
    participant F as Filtro JWT
    participant DB as Banco
    participant S as Controller/Service
    UI->>F: Requisição com token
    F->>F: Conferir assinatura e validade
    F->>DB: Buscar usuário
    DB-->>F: Perfil atual
    alt Operação autorizada
        F->>S: Encaminhar
        S-->>UI: Resultado
    else Perfil insuficiente
        F-->>UI: HTTP 403
    end
```

O campo de perfil no JWT e o arquivo local não substituem a consulta do banco. Uma alteração de perfil pode bloquear imediatamente um token antigo. Conta excluída não continua acessando a API com seu token anterior.

O arquivo de sessão tem caminho configurável. `JwtExpiry` apenas lê a expiração do payload; não verifica assinatura. Ao restaurar, `AuthService` consulta `GET /api/auth/me` para obter a identidade e o perfil do servidor. A leitura local orienta a experiência; a API aplica a segurança.

O logout limpa a sessão local. Ainda não existe revogação central de todos os tokens, inativação de contas ou gestão de perfis por tela. Consulte o [procedimento do primeiro ADM](../backend/PERFIS_DE_ACESSO.md).

## Operações e API

| Recurso | Base | Métodos existentes |
|---|---|---|
| Contas | `/api/auth` | POST `/register`, POST `/login`, GET `/me` |
| Clientes | `/api/clientes` | GET lista/id, POST, PUT id, DELETE id |
| Prestadores | `/api/prestadores` | GET lista/id, POST, PUT id, DELETE id |
| Contratos | `/api/contratos` | GET lista/id, POST, PUT id, DELETE id |
| Ordens | `/api/ordens-servico` | GET lista/id, POST, PUT id, DELETE id |
| Histórico | `/api/historico` | GET e POST |

As rotas de dados e `/api/auth/me` exigem token. Cadastro, login, raiz e documentação da API são públicos. O grupo de operação e o perfil determinam a autorização, conforme [a matriz de acesso](../backend/PERFIS_DE_ACESSO.md).

`PUT` aceita atualização com campos opcionais: os serviços preservam os valores dos campos não enviados/nulos. Isso não oferece uma operação genérica para apagar qualquer campo com `null`. Em contratos, `clearEndDate: true` remove explicitamente o término; a API rejeita enviar esse comando junto de uma data final. Atualizar apenas o status preserva a vigência.

As escritas de aplicação usam `@Transactional`; as leituras usam transações de leitura. `EntityGraph` nos repositórios de contrato e ordem carrega os relacionamentos usados nos DTOs. Transação não substitui teste de concorrência, backup e recuperação.

## Caminho das mensagens de erro

```json
{
  "status": "error",
  "error": "Validation failed",
  "details": [
    { "field": "email", "message": "must be a well-formed email address" }
  ]
}
```

O decoder lê `error`/`details`, mantém alternativas de formatos anteriores, traduz validações comuns e reúne mensagens sem duplicação. `ApiException.hasValidationDetails()` indica que o serviço deve preservar a lista.

Exemplo apresentado: `E-mail: Informe um e-mail válido.` Conflitos de documento e recursos/vínculos inexistentes mantêm seu motivo para tradução no serviço. Mensagens desconhecidas e traduções novas precisam ser avaliadas conforme o contrato da API.

| Status | Interpretação no desktop |
|---|---|
| 400 | Conferir os dados; detalhes por campo quando disponíveis |
| 401 no login | Credencial inválida |
| 401 em consulta protegida | Sessão inválida/expirada; novo login |
| 403 | Perfil insuficiente |
| 404 | Registro ou vínculo não encontrado |
| 409 | Conflito de documento ou integridade |
| 500 e superiores | Mensagem genérica de falha do servidor |

Corpo vazio, HTML ou JSON ilegível recebe mensagem alternativa. Detalhes internos de falha 500 não são apresentados ao usuário.

## Indicadores e histórico

`DashboardService` obtém listas inteiras de clientes, prestadores, contratos e ordens, e calcula as contagens no desktop. A paginação visual das telas também acontece após carregar as listas; não é paginação da consulta SQL.

Clientes têm cartões como apresentação inicial e uma tabela opcional. As duas visões compartilham busca, ordenação e paginação. O telefone abre um link de conversa do WhatsApp; não há envio de mensagens pelo sistema. O [guia de clientes e contatos](../desktop/CLIENTES_E_CONTATOS.md) descreve os formatos e limites.

Para compatibilidade, a API e o banco mantêm o nome histórico `cnpj` também quando o documento é CPF. Novos valores são gravados somente com dígitos; a consulta de duplicidade compara também os documentos antigos com pontuação. Não há renomeação ou limpeza automática de registros existentes. O backend valida formato de CPF numérico com 11 dígitos ou CNPJ numérico com 14, com ou sem máscara, sem calcular os dígitos verificadores nesta etapa.

`AuditLog` solicita um evento após a operação principal do desktop. Se essa solicitação falha, o fluxo principal continua. Chamadas diretas à API não produzem automaticamente os mesmos eventos. O histórico é auxiliar, sem garantia de completude, autoria ou imutabilidade.

## Limites e alinhamento de escopo

O código ainda usa contratos, não o modelo completo de projetos, tipos, prestações, equipes, pagamentos e avaliações dos documentos revisados. Alterar o nome de uma entidade não reconcilia esses vínculos.

Também permanecem pendentes: validação dos dígitos verificadores de CPF/CNPJ e normalização dos documentos de prestadores no servidor; política uniforme de inativação; regras de transição de estado; contato/endereço múltiplos; paginação de banco; controle de alterações concorrentes; comprovação de desempenho, backup/restauração e execução em três máquinas.

A documentação descreve o comportamento implementado e serve de base para a evolução. A presença de um pacote, tela ou teste não comprova o atendimento integral aos requisitos do PI.

## Contratos numerados e gerenciamento de perfis — 29/11/2026

Contratos preservam UUID como chave e passam a expor também number, como 00001/2026. A sequência é global crescente, sem reinício anual; o sufixo identifica o ano de emissão no servidor. Não representa número de contratos ativos nem garante ausência de lacunas. A tabela contract_counter mantém a próxima sequência; bloqueio pessimista e transação serializam a emissão entre estações. Exclusões não permitem reutilizar números já confirmados.

Na inicialização, contratos legados sem número recebem uma identificação, sem trocar UUIDs, clientes, prestadores ou ordens vinculadas. A atribuição inicial é ordenada pelo UUID para estabilidade e não pretende reconstruir a ordem histórica de assinatura. Novas inicializações preservam números existentes. O mapeamento mantém a coluna nova anulável para compatibilidade com a atualização de schema existente, e o serviço preenche os registros antes da operação normal. Faça backup antes de atualizar uma instalação.

O desktop apresenta e pesquisa number em contratos e o inclui nos novos eventos de auditoria. Para eventos antigos, a página consulta o número pelo UUID do contrato ainda existente; eventos antigos de contratos já excluídos mantêm a referência original quando não há número recuperável. O filtro de período opera sobre a lista carregada, por datas inclusivas no fuso local do desktop; não é paginação ou filtragem no servidor.

GET /api/usuarios e PUT /api/usuarios/{id}/perfil seguem controller → service → repository, protegidos por JWT e perfil ADM. O serviço revalida o ator dentro do bloqueio de gravação e impede remover o próprio acesso administrativo. DTOs públicos de contas omitem senha/hash. A interface oculta ações pelo perfil local; a autorização definitiva permanece na API.

O dashboard calcula avisos de contratos ativos com término entre hoje e os próximos 30 dias (inclusive), sem enviar notificações externas nem encerrar contratos automaticamente. Dados são atualizados ao entrar no painel ou clicar em Atualizar.

## Refinamentos da auditoria final

O servidor confere término anterior ao início tanto ao criar quanto após mesclar os campos de uma edição parcial; uma falha aborta a transação. Endereços de clientes têm limite de 255 caracteres na entrada, retornando validação antes de chegar ao banco. O gerenciamento de perfis revalida o ator sob bloqueio: ausência retorna 401, rebaixamento retorna 403 e o destino não é alterado.

No desktop, datas escritas no editor são confirmadas antes da validação/gravação; datas impossíveis não são convertidas silenciosamente. Auditoria oferece Aplicar período e mantém erro de data inválida ao usar outros filtros. FxAsync associa resultados à solicitação mais recente de cada página, com remoção atômica do marcador: uma resposta antiga não substitui a nova. Navegar ou sair invalida os callbacks da página anterior. Isso não cancela requisições de gravação já enviadas; a operação no servidor pode terminar, e a próxima visita recarrega os dados. A lista de perfis restaura os controles ao retornar, inclusive se a operação anterior terminou fora da tela.

A apresentação compacta traduz status/ações somente nas colunas semânticas; nomes e descrições livres são preservados. Erros gerais levam a rolagem da página ao aviso. A carga SQL acadêmica inclui number único e o contador interno; permanece separada da configuração operacional.
