<div align="center"> <br>
  <img align="center" alt="laudoapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Microsserviço do Zelo, projeto do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT). A LaudoAPI é a porta de entrada dos exames: recebe os laudos enviados pelos laboratórios, classifica cada resultado e avisa o restante do sistema quando um achado exige ação.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🌶️ Lombok

* 📜 Log4j2

* 📊 JaCoCo

* 🛫 Flyway

* ☕️ Java 21

* 🧪 JUnit 5

* 🔧 Gradle 9.8.0

* 🐘 PostgreSQL 18

* 🐳 Docker Compose

* 🟢 Spring Boot 4.1.1

* 📨 Apache Kafka 4.1.0

* 📘 Swagger (springdoc 3.1.0)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. Tudo começa aqui: a LaudoAPI recebe o resultado do exame, decide se ele exige ação e, se exigir, publica o achado para que uma jornada de cuidado seja aberta.

* **Recebe** laudos de DNA-HPV, citopatológico, mamografia e anatomopatológico das linhas de cuidado do colo do útero e da mama

* **Valida** os dados e a coerência entre o tipo de exame e o resultado

* **Classifica** cada resultado como rotina, atenção, crítico ou diagnóstico, por uma tabela de regras versionada

* **Publica** os achados que exigem ação no Kafka, sem perder nem duplicar nenhum

<br>

## 🔎 Como Funciona

O Zelo é formado por microsserviços que conversam por eventos no Apache Kafka. A LaudoAPI fica no início do fluxo:

```
Laboratório ──► GatewayAPI ──► LaudoAPI ──► Kafka (achados.classificados) ──► JornadaAPI
                (login JWT)    (valida, grava,                                (abre a jornada
                                classifica)                                    e conta os prazos)
```

| Comunicação | Com quem | Como |
|---|---|---|
| 📥 **Entrada** | Laboratórios, pela GatewayAPI | `POST /v1/laudos` com o token JWT do laboratório |
| 📤 **Saída** | JornadaAPI, que abre as jornadas de cuidado | Eventos `AchadoCritico`, `AchadoAtencao` e `DiagnosticoConfirmado` no tópico `achados.classificados` |

A LaudoAPI não conhece os outros serviços: ela só publica o evento. Quem precisar do achado consome o tópico. O formato dos laudos é um JSON próprio; a adoção do padrão FHIR da RNDS fica como evolução futura e mudaria só a entrada deste serviço.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. A API usa os mesmos valores como padrão, então roda sem configuração extra na máquina local.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pela API (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8750`) |
| `DATABASE_NAME` | Banco da API (`laudoapi`). O banco de testes, `laudoapi_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |

<br>

## ▶️ Como Executar

```bash
# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe PostgreSQL, Kafka e o Kafka UI
docker compose up -d

# Roda a API no perfil de desenvolvimento (porta 9101)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com a API rodando, o Swagger fica em http://localhost:9101/swagger-ui/index.html e o Kafka UI em http://localhost:8090.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `laudoapi_test`, e desfazem cada alteração no fim.

```bash
# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🐘 **postgres** | 8750 | Banco da LaudoAPI, no schema `laudos` |
| 📨 **kafka** | 9092 | Mensageria do Zelo, em modo KRaft |
| 🖥️ **kafka-ui** | 8090 | Tela para ver tópicos e mensagens durante o desenvolvimento |
| 🧾 **laudoapi** | 9101 | A API empacotada, só com o perfil `api` |

```bash
# Constrói a imagem e sobe a API junto com o PostgreSQL e o Kafka
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

| Método | Rota | O que faz |
|---|---|---|
| `POST` | `/v1/laudos` | Recebe um laudo de exame, valida e grava. Responde `202 Accepted` |

```bash
# Envia um laudo de mamografia BI-RADS 5 (dados fictícios)
curl -X POST http://localhost:9101/v1/laudos \
  -H "Content-Type: application/json" \
  -d '{
    "protocolo": "LAB-2026-000123",
    "laboratorioCnes": "0000002",
    "paciente": { "cns": "700000000000003", "municipioIbge": "3550308", "unidadeReferenciaCnes": "0000001" },
    "tipoExame": "MAMOGRAFIA_RASTREAMENTO",
    "resultado": "BI_RADS_5",
    "dataResultado": "2026-12-01"
  }'
```

| Situação | Status |
|---|---|
| Laudo recebido | `202 Accepted` com `laudoId` e `situacao` |
| Campo ausente ou fora do formato | `400 Bad Request` com a lista de campos |
| Resultado que não combina com o exame | `400 Bad Request` |
| Mesmo protocolo do mesmo laboratório | `409 Conflict` |

<br>

## 🏛️ Arquitetura

A API segue a Clean Architecture no mesmo padrão do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, e a `infra` guarda tudo o que depende de framework.

* **core/domain:** entidades de domínio com as validações de negócio (`Laudo`, `Paciente`, `RegraClassificacao`)

* **core/usecase:** um caso de uso por ação, com o método `executar` (`SalvarLaudoUseCase`)

* **core/gateway:** interfaces que o caso de uso usa para buscar e gravar dados (`LaudoGateway`)

* **core/controller:** fachada que reúne os casos de uso de um recurso (`LaudoController`)

* **infra/controller:** controller REST, request com Bean Validation e Swagger (`LaudoWebController`, `LaudoRequest`)

* **infra/adapter:** entidades JPA, repositórios, implementação do gateway e mappers (`LaudoJpaGateway`, `LaudoMapper`)

* **infra/config:** criação dos casos de uso como beans, banco e Swagger (`LaudoBean`)

🔹 **Passo a passo para um endpoint novo** (siga o `POST /v1/laudos` como exemplo)

1. Crie ou ajuste a classe de domínio em `core/domain`, com as validações no construtor.

2. Declare no gateway, em `core/gateway`, os métodos de que o caso de uso precisa.

3. Crie o caso de uso em `core/usecase/<recurso>/<acao>` com o método `executar`, sem anotações do Spring.

4. Exponha o caso de uso na fachada de `core/controller`.

5. Implemente o gateway em `infra/adapter/gateway`, com `@Transactional`, usando o repositório e o mapper.

6. Registre o caso de uso e a fachada como `@Bean` em `infra/config/bean`.

7. Crie o request em `infra/controller/dto` e o endpoint em `infra/controller/web`, nomeado pela ação (`salvarLaudo`, `listarLaudos`, `buscarLaudo`).

8. Trate os erros novos com uma exceção própria em `core/exceptions` e um método no `GlobalExceptionHandler`.

9. Escreva os testes: controller, caso de uso e repositório, com os dados de teste em `src/test/resources/db/test`.

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - LaudoAPI.pdf`](Plano%20de%20Trabalho%20-%20LaudoAPI.pdf) traz as três etapas da API, as cinco tarefas de cada etapa, quem faz cada uma e o critério para considerar a etapa concluída.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/laudoapi
├── LaudoAPIApplication.java     # Classe de inicialização
├── core
│   ├── controller               # Fachada dos casos de uso
│   ├── domain                   # Laudo, Paciente e RegraClassificacao
│   ├── dto                      # Respostas dos casos de uso
│   ├── enums                    # Tipo de exame, resultado e classificação
│   ├── exceptions               # Exceções de negócio
│   ├── gateway                  # Interfaces de acesso a dados
│   └── usecase                  # Casos de uso
└── infra
    ├── adapter                  # JPA, gateways e mappers
    ├── config                   # Beans, banco e Swagger
    ├── controller               # Controllers REST e requests
    └── handler                  # Tratamento global de erros
```