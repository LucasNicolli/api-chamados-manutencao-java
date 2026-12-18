# API de Chamados de Manutenção Técnica

API REST para abertura e acompanhamento de chamados de manutenção técnica — pensada para uma empresa de serviços elétricos (como a LNS Engenharia) organizar clientes, prioridades, status e técnico responsável de cada atendimento.

Projeto de portfólio em **Java 17 + Spring Boot + PostgreSQL**, com validação, tratamento global de erros e testes de serviço com JUnit/Mockito.

## Tecnologias

- Java 17
- Spring Boot 3.3.5 (Web, Data JPA, Validation)
- PostgreSQL 16
- Maven
- Docker Compose (banco de dados)
- JUnit 5 + Mockito

## Como rodar

Pré-requisitos: Java 17, Maven e Docker.

```bash
# 1. Subir o PostgreSQL
docker compose up -d

# 2. Rodar a aplicação
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

As credenciais padrão do banco são `chamados` / `chamados` (banco `chamados`) e podem ser trocadas pelas variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.

## Modelo do chamado

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | Long | Identificador gerado pelo banco |
| `cliente` | String | Nome do cliente (obrigatório) |
| `descricao` | String | Descrição do problema/serviço (10 a 1000 caracteres) |
| `prioridade` | Enum | `BAIXA`, `MEDIA`, `ALTA` ou `URGENTE` |
| `status` | Enum | `ABERTO`, `EM_ANDAMENTO`, `CONCLUIDO` ou `CANCELADO` |
| `tecnicoResponsavel` | String | Técnico designado (opcional na abertura) |
| `criadoEm` / `atualizadoEm` | LocalDateTime | Controle automático de datas |
| `concluidoEm` | LocalDateTime | Preenchido ao concluir o chamado |

### Regras de negócio

- Todo chamado nasce com status `ABERTO`.
- Transições permitidas: `ABERTO → EM_ANDAMENTO/CANCELADO` e `EM_ANDAMENTO → CONCLUIDO/ABERTO/CANCELADO`.
- Chamado `CONCLUIDO` ou `CANCELADO` não pode ser editado nem mudar de status.
- Ao concluir, a data de conclusão é registrada automaticamente.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/chamados` | Abrir um chamado |
| `GET` | `/chamados` | Listar chamados (filtros opcionais `status` e `prioridade`) |
| `GET` | `/chamados/{id}` | Buscar chamado por id |
| `GET` | `/chamados/tecnico/{nome}` | Listar chamados de um técnico |
| `PUT` | `/chamados/{id}` | Atualizar dados do chamado |
| `PATCH` | `/chamados/{id}/status` | Alterar o status do chamado |
| `DELETE` | `/chamados/{id}` | Excluir um chamado |

### Exemplos

Abrir um chamado:

```bash
curl -X POST http://localhost:8080/chamados \
  -H "Content-Type: application/json" \
  -d '{
    "cliente": "Condomínio Atlântico",
    "descricao": "Quadro de distribuição com disjuntor desarmando",
    "prioridade": "ALTA",
    "tecnicoResponsavel": "Lucas"
  }'
```

Resposta (`201 Created`):

```json
{
  "id": 1,
  "cliente": "Condomínio Atlântico",
  "descricao": "Quadro de distribuição com disjuntor desarmando",
  "prioridade": "ALTA",
  "status": "ABERTO",
  "tecnicoResponsavel": "Lucas",
  "criadoEm": "2026-12-18T10:00:00",
  "atualizadoEm": "2026-12-18T10:00:00",
  "concluidoEm": null
}
```

Filtrar chamados abertos e urgentes:

```bash
curl "http://localhost:8080/chamados?status=ABERTO&prioridade=URGENTE"
```

Iniciar o atendimento e depois concluir:

```bash
curl -X PATCH http://localhost:8080/chamados/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "EM_ANDAMENTO"}'

curl -X PATCH http://localhost:8080/chamados/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "CONCLUIDO"}'
```

Atualizar dados do chamado:

```bash
curl -X PUT http://localhost:8080/chamados/1 \
  -H "Content-Type: application/json" \
  -d '{
    "cliente": "Condomínio Atlântico",
    "descricao": "Quadro de distribuição com disjuntor desarmando no bloco B",
    "prioridade": "URGENTE",
    "tecnicoResponsavel": "Lucas"
  }'
```

Excluir:

```bash
curl -X DELETE http://localhost:8080/chamados/1
```

## Tratamento de erros

Erros retornam JSON padronizado:

```json
{
  "timestamp": "2026-12-18T10:00:00",
  "status": 404,
  "erro": "Chamado não encontrado: 99"
}
```

- `400` — dados inválidos (com o detalhe de cada campo em `campos`)
- `404` — chamado não encontrado
- `409` — regra de negócio violada (ex.: transição de status não permitida)

## Testes

```bash
mvn test
```

Os testes de serviço (`ChamadoServiceTest`) cobrem criação com status inicial, filtro por status/prioridade, chamado inexistente, conclusão com registro de data e transições/edições não permitidas.

## Estrutura do projeto

```
src/main/java/br/com/lucasnicolli/chamados/
├── ChamadosApplication.java
├── controller/   # endpoints REST
├── dto/          # request/response com validação
├── exception/    # exceções e tratador global de erros
├── model/        # entidade Chamado e enums
├── repository/   # Spring Data JPA
└── service/      # regras de negócio
```

## Autor

Lucas Nicoli dos Santos — desenvolvedor Java em formação, engenheiro eletricista e de controle e automação (LNS Engenharia).
