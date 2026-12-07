<div align="center"> <br>
  <img align="center" alt="zelo-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Zelo: Navegação do Cuidado Oncológico. Back-end do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT), que acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer. Este repositório reúne todos os microsserviços do projeto, cada um em um módulo Gradle.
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

## 📌 Status do Projeto

| Serviço | Porta | Situação |
|---|---|---|
| 🧾 **laudos-service** | 9101 | Base pronta: banco, entidades e `POST /v1/laudos` |
| 🧭 **jornada-service** | 9102 | Não iniciado |
| ✉️ **notificacao-service** | 9103 | Não iniciado |
| 📊 **indicadores-service** | 9104 | Não iniciado |
| 🚪 **api-gateway** | 9100 | Não iniciado |

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. Os serviços usam os mesmos valores como padrão, então rodam sem configuração extra na máquina local.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pelos serviços (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8750`) |
| `DATABASE_NAME` | Banco dos serviços (`zelo`). O banco de testes, `zelo_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |

<br>

## ▶️ Como Executar

```bash
# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe PostgreSQL, Kafka e o Kafka UI
docker compose up -d

# Roda o laudos-service no perfil de desenvolvimento (porta 9101)
./gradlew :laudos-service:bootRun --args="--spring.profiles.active=dev"
```

Com o serviço rodando, o Swagger fica em http://localhost:9101/swagger-ui/index.html e o Kafka UI em http://localhost:8090.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `zelo_test`, e desfazem cada alteração no fim.

```bash
# Roda os testes e gera o relatório do JaCoCo de todos os serviços
./gradlew test

# Roda os testes só do laudos-service
./gradlew :laudos-service:test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🐘 **postgres** | 8750 | Um banco para todos os serviços, com um schema por serviço |
| 📨 **kafka** | 9092 | Mensageria entre os serviços, em modo KRaft |
| 🖥️ **kafka-ui** | 8090 | Tela para ver tópicos e mensagens durante o desenvolvimento |
| 🧾 **laudos-service** | 9101 | O serviço empacotado, só com o perfil `servicos` |

```bash
# Constrói a imagem e sobe todos os serviços, inclusive os microsserviços
docker compose --profile servicos up -d --build

# Para tudo
docker compose --profile servicos down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

| Serviço | Método | Rota | O que faz |
|---|---|---|---|
| 🧾 **laudos-service** | `POST` | `/v1/laudos` | Recebe um laudo de exame, valida e grava. Responde `202 Accepted` |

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

Cada serviço segue a Clean Architecture no mesmo padrão do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, e a `infra` guarda tudo o que depende de framework.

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

## 📁 Estrutura

```
Zelo
├── .github/workflows                        # Build e testes a cada Pull Request
├── docker/postgres                          # Script que cria o banco de testes
├── docker-compose.yml                       # PostgreSQL, Kafka, Kafka UI e serviços
├── settings.gradle.kts                      # Módulos do monorepo
└── laudos-service
    ├── Dockerfile                           # Imagem do serviço
    └── src/main/java/br/com/fiap/zelo/laudos
        ├── core
        │   ├── controller                   # Fachada dos casos de uso
        │   ├── domain                       # Laudo, Paciente e RegraClassificacao
        │   ├── dto                          # Respostas dos casos de uso
        │   ├── enums                        # Tipo de exame, resultado e classificação
        │   ├── exceptions                   # Exceções de negócio
        │   ├── gateway                      # Interfaces de acesso a dados
        │   └── usecase                      # Casos de uso
        └── infra
            ├── adapter                      # JPA, gateways e mappers
            ├── config                       # Beans, banco e Swagger
            ├── controller                   # Controllers REST e requests
            └── handler                      # Tratamento global de erros
```

<br>

## 🖥️ Desenvolvedor

### 🔵 LinkedIn: [Gustavo Correa](https://www.linkedin.com/in/gustavo-chauar-correa-946168269/)