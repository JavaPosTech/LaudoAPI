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

* 📈 Prometheus

* 🔧 Gradle 9.8.0

* 🔭 OpenTelemetry

* 🐘 PostgreSQL 18

* 🐳 Docker Compose

* 🔒 ShedLock 7.13.0

* 🔥 HAPI FHIR 9.0.1

* 🛡️ Spring Security

* 🟢 Spring Boot 4.1.1

* 📨 Apache Kafka 4.1.0

* 📘 Swagger (springdoc 3.1.0)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. Tudo começa aqui: a LaudoAPI recebe o resultado do exame, decide se ele exige ação e, se exigir, publica o achado para que uma jornada de cuidado seja aberta.

* **Recebe** laudos de DNA-HPV, citopatológico, mamografia e anatomopatológico das linhas de cuidado do colo do útero e da mama

* **Valida** os dados e a coerência entre o tipo de exame e o resultado

* **Classifica** cada resultado como rotina, atenção, crítico ou diagnóstico, pela tabela de regras vigente na data do resultado

* **Publica** os achados que exigem ação no Kafka, sem perder nem duplicar nenhum

* **Protege** o CNS da paciente: cifrado no banco e mascarado (`***0003`) em toda resposta e log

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
| 📥 **Entrada** | Laboratórios, pela GatewayAPI | `POST /v1/laudos` em JSON, ou `POST /fhir/DiagnosticReport` no padrão FHIR R4, com o token JWT do laboratório |
| 📤 **Saída** | JornadaAPI, que abre as jornadas de cuidado | Eventos `AchadoCritico`, `AchadoAtencao` e `DiagnosticoConfirmado` no tópico `achados.classificados` |

| Classificação | Resultados (tabela de regras, versão 1) | O que acontece |
|---|---|---|
| `ROTINA` | HPV não detectado, citologia negativa, BI-RADS 1 e 2, anatomopatológico benigno | Grava. Nenhum evento |
| `ATENCAO` | HPV de outros tipos, ASC-US, LSIL, BI-RADS 0 e 3 | Publica `AchadoAtencao` |
| `CRITICO` | HPV 16/18, ASC-H, AGC, HSIL, carcinoma, BI-RADS 4 e 5 | Publica `AchadoCritico`: a JornadaAPI abre a jornada |
| `DIAGNOSTICO` | Anatomopatológico maligno (colo ou mama) | Publica `DiagnosticoConfirmado`: começa a Lei dos 60 dias |

A LaudoAPI não conhece os outros serviços: ela só publica o evento. Quem precisar do achado consome o tópico. O formato dos laudos é um JSON próprio; a adoção do padrão FHIR da RNDS fica como evolução futura e mudaria só a entrada deste serviço.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

* A rede Docker `zelo`, compartilhada pelos cinco serviços (criada uma única vez)

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. No perfil `dev`, a API usa os mesmos valores como padrão, então roda sem configuração extra na máquina local. No perfil `prod`, `CNS_CHAVE` e `CNS_CHAVE_HASH` são obrigatórias.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pela API (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8750`) |
| `DATABASE_NAME` | Banco da API (`laudoapi`). O banco de testes, `laudoapi_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |
| `CNS_CHAVE` | Chave AES-256 que cifra o CNS e o payload do outbox (Base64 de 32 bytes, gere com `openssl rand -base64 32`) |
| `CNS_CHAVE_HASH` | Chave do HMAC-SHA256 que gera o hash de busca do CNS (Base64 de 32 bytes) |
| `KAFKA_SERVIDORES` | Kafka do Zelo (`localhost:9092` na máquina, `kafka:19092` na rede `zelo`) |
| `ZELO_JWKS_URI` | Chaves públicas da GatewayAPI para conferir o JWT (`http://localhost:9100/.well-known/jwks.json`) |
| `OTLP_ENDPOINT` | Envio dos rastros ao Jaeger (`http://localhost:4318/v1/traces`) |
| `ZELO_PERFIS` | Perfis do Spring no contêiner (`prod`; na demonstração, `prod,demo`) |

<br>

## ▶️ Como Executar

```bash
# Cria a rede compartilhada pelos cinco serviços do Zelo (uma única vez)
docker network create zelo

# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe PostgreSQL, Kafka e o Kafka UI
docker compose up -d

# Roda a API no perfil de desenvolvimento (porta 9101)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com a API rodando, o Swagger fica em http://localhost:9101/swagger-ui/index.html (botão **Authorize** para colar o token) e o Kafka UI em http://localhost:8090.

As rotas de negócio pedem o token JWT emitido pela GatewayAPI. Com ela no ar (porta 9100), peça o token e chame a API (o `jq` lê o campo `token` da resposta; ajuste se a GatewayAPI devolver outro nome):

```bash
# Faz o login do laboratório na GatewayAPI e guarda o token
TOKEN=$(curl -s -X POST http://localhost:9100/v1/auth/login -H "Content-Type: application/json" -d '{"usuario":"lab.central","senha":"zelo@2026"}' | jq -r '.token')

# Envia o laudo BI-RADS 5 da Maria pelo gateway
curl -i -X POST http://localhost:9100/v1/laudos -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d @exemplos/laudo-birads5-maria.json
```

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `laudoapi_test`, e desfazem cada alteração no fim. O Kafka é embutido (`@EmbeddedKafka`) e o token é simulado com `jwt()` do Spring Security, então nem o Kafka do Compose nem a GatewayAPI precisam estar no ar. Os testes de domínio (`src/test/java/.../domain`) são JUnit puro, sem Spring, e rodam em milissegundos.

```bash
# Sobe só o PostgreSQL
docker compose up -d postgres

# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Rede | Para que serve |
|---|---|---|---|
| 🐘 **postgres** | 8750 | padrão | Banco da LaudoAPI, no schema `laudos` |
| 📨 **kafka** | 9092 | padrão e `zelo` | Kafka do Zelo (`zelo-kafka`), em modo KRaft, usado pelos cinco serviços |
| 🖥️ **kafka-ui** | 8090 | padrão e `zelo` | Tela para ver tópicos e mensagens |
| 🧾 **laudoapi** | 9101 | padrão e `zelo` | A API empacotada, só com o perfil `api` |

O PostgreSQL fica só na rede padrão, porque os bancos dos quatro serviços se chamam `postgres` e colidiriam na rede compartilhada. Dentro da rede `zelo`, a API é `laudoapi:9101` e o Kafka é `kafka:19092`.

```bash
# Constrói a imagem e sobe a API junto com o PostgreSQL e o Kafka
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down

# Apaga também os dados do banco (necessário se houver laudos gravados antes da cifra do CNS)
docker compose --profile api down -v
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` (com o Kafka embutido) e falha se algum teste quebrar |

<br>

## 🔌 API

| Método | Rota | Quem pode | O que faz |
|---|---|---|---|
| `POST` | `/v1/laudos` | `LABORATORIO` (o `laboratorioCnes` do corpo tem de ser o `cnes` do token) | Recebe, valida, classifica e grava; reenvio idêntico devolve o mesmo laudo |
| `GET` | `/v1/laudos` | `LABORATORIO` (os que enviou), `PROFISSIONAL_UBS` (sua unidade), `NAVEGADOR` (seu município) | Lista paginada com filtros |
| `GET` | `/v1/laudos/{id}` | Os mesmos da listagem | Um laudo com classificação e conduta, CNS mascarado |
| `GET` | `/v1/regras?data=yyyy-MM-dd` | Qualquer papel | Regras vigentes na data (padrão hoje) |
| `POST` | `/fhir/DiagnosticReport` | `LABORATORIO` (o CNES do `performer` tem de ser o `cnes` do token) | O mesmo recebimento do `POST /v1/laudos`, com o laudo no padrão HL7 FHIR R4 |
| `POST` | `/v1/regras/versoes` | `GESTOR` | Nova versão da tabela de regras a partir de uma data |
| `POST` | `/v1/admin/outbox/reprocessar` | `GESTOR` | Devolve para `PENDENTE` os eventos em `FALHA`, com as tentativas zeradas |
| `GET` | `/actuator/health` e `/actuator/prometheus` | Qualquer um, sem token | Saúde e métricas |

🔹 **Filtros de `GET /v1/laudos`**

`unidade`, `municipio`, `laboratorio`, `situacao` (`RECEBIDO`, `CLASSIFICADO`), `classificacao`, `dataInicio` e `dataFim` (filtram a data do resultado, com as duas pontas incluídas), `page` (a partir de 0) e `size` (de 1 a 100, padrão 20). O resultado vem do recebimento mais recente para o mais antigo. O filtro do token sempre vence o do parâmetro: uma UBS que pede outra unidade recebe uma página vazia.

🔹 **Códigos de resposta**

| Situação | Status |
|---|---|
| Laudo novo recebido | `202 Accepted` com `laudoId`, `situacao`, `classificacao` e `reenvio: false` |
| Reenvio idêntico do mesmo laudo, inclusive dois envios que chegam ao mesmo tempo | `200 OK` com o mesmo `laudoId` e `reenvio: true`, sem gravar de novo |
| Eventos em `FALHA` reprocessados | `200 OK` com `reprocessados` |
| Versão de regras criada | `201 Created` com `versao`, `vigenteDesde`, `totalRegras` e `alteradas` |
| Campo ausente, fora do formato ou resultado que não combina com o exame | `400 Bad Request` (com `errors` por campo quando vem do Bean Validation) |
| Paginação fora dos limites, período invertido, versão no passado | `400 Bad Request` |
| Corpo que não é um `DiagnosticReport` FHIR R4 ou traz elemento desconhecido | `400 Bad Request` (`/LaudoAPI/problems/recurso-fhir-invalido`) |
| Sem token, token inválido ou vencido | `401 Unauthorized` (`/LaudoAPI/problems/nao-autenticado`) |
| Papel sem permissão ou laudo fora do escopo do token | `403 Forbidden` (`/LaudoAPI/problems/acesso-negado`) |
| Laudo inexistente | `404 Not Found` (`/LaudoAPI/problems/laudo-nao-encontrado`) |
| Mesmo protocolo e laboratório com dados diferentes | `409 Conflict` (`/LaudoAPI/problems/laudo-ja-recebido`) |
| Já existe uma versão de regras futura | `409 Conflict` (`/LaudoAPI/problems/versao-futura-ja-existe`) |

Todo erro sai no mesmo formato, sem stack trace:

```json
{
  "status": 409,
  "title": "Laudo Já Recebido!",
  "instance": "/v1/laudos",
  "type": "/LaudoAPI/problems/laudo-ja-recebido",
  "detail": "O protocolo LAB-2026-000123 do laboratório 0000002 já foi recebido com dados diferentes!",
  "timestamp": "21/12/2026 - 10:30:00"
}
```

🔹 **Rota FHIR**

O `POST /fhir/DiagnosticReport` aceita `application/fhir+json`, converte o recurso com a HAPI FHIR para o mesmo `LaudoRequest` do `POST /v1/laudos` e passa pelas mesmas validações, classificação, outbox e escopo. Elementos desconhecidos são recusados, como no JSON comum. Só o `status` `final` é aceito.

| Campo do laudo | Onde fica no DiagnosticReport |
|---|---|
| `protocolo` | `identifier[0].value` |
| `laboratorioCnes` | `performer[].identifier` com o sistema `http://rnds.saude.gov.br/fhir/r4/NamingSystem/cnes` |
| `paciente.cns` | `Patient` em `contained`, referenciado em `subject`, no `identifier` com o sistema `http://rnds.saude.gov.br/fhir/r4/NamingSystem/cns` |
| `paciente.municipioIbge` | `Patient.address[0].city`, com o código IBGE de 7 dígitos |
| `paciente.unidadeReferenciaCnes` | `Patient.generalPractitioner[].identifier` com o sistema de CNES |
| `tipoExame` | `code.coding` com o sistema `urn:zelo:CodeSystem:tipo-exame` e o nome do tipo (`MAMOGRAFIA_DIAGNOSTICA`) |
| `resultado` | `conclusionCode[].coding` com o sistema `urn:zelo:CodeSystem:resultado-exame` (`BI_RADS_4`) |
| `dataResultado` | `issued`, convertido para a data em `America/Sao_Paulo` |

O exemplo completo está em `exemplos/diagnostic-report-birads4.json`.

> A tabela de rotas da GatewayAPI encaminha para a LaudoAPI só `/v1/laudos/**` e `/v1/regras/**`. Para usar o `POST /fhir/DiagnosticReport` e o `POST /v1/admin/outbox/reprocessar` pela porta 9100, as duas rotas precisam ser cadastradas lá; até isso acontecer, chame a porta 9101 direto.

🔹 **Postman e exemplos**

* **`postman/LaudoAPI.postman_collection.json`:** todas as rotas, com teste de status em cada requisição. A pasta "Autenticação (GatewayAPI)" faz o login dos cinco usuários de demonstração e guarda os tokens

* **`postman/local.postman_environment.json`:** `baseUrl` (`http://localhost:9101`) e `gatewayUrl` (`http://localhost:9100`)

* **`exemplos/`:** os laudos das conferências (os dois da Maria, HSIL, BI-RADS 3, HPV não detectado e anatomopatológico benigno), o `diagnostic-report-birads4.json` da rota FHIR e `achado-critico-maria.txt`, para publicar o evento à mão com o `kafka-console-producer`

<br>

## 🛡️ Segurança e LGPD

* **Token:** a API é um OAuth2 Resource Server; confere a assinatura do JWT pelo JWKS da GatewayAPI e o `iss` `http://gatewayapi:9100`. O claim `papel` vira `ROLE_<papel>`, e a sessão é sem estado

* **Escopo:** papel, unidade e município vêm sempre do token, nunca de um parâmetro. Um laudo fora do escopo responde 403

* **CNS cifrado:** a coluna `paciente_cns` é gravada com AES-256-GCM, com IV aleatório por valor. A busca usa `paciente_cns_hash`, um HMAC-SHA256 com chave própria

* **CNS mascarado:** respostas, logs e mensagens de erro mostram só `***` mais os 4 últimos dígitos

* **Outbox cifrado:** o payload do evento, que leva o CNS completo, também fica cifrado em repouso. Depois da confirmação do Kafka, o `cns` do payload guardado é trocado pelo mascarado, então o banco só mantém o CNS completo enquanto o evento não sai

| Usuário de demonstração | Papel | cnes | municipioIbge |
|---|---|---|---|
| `lab.central` | `LABORATORIO` | 0000002 | 3550308 |
| `ana.enfermeira` | `PROFISSIONAL_UBS` | 0000001 | 3550308 |
| `bruno.enfermeiro` | `PROFISSIONAL_UBS` | 0000009 | 3550308 |
| `carlos.navegador` | `NAVEGADOR` | — | 3550308 |
| `lucia.gestora` | `GESTOR` | — | 3550308 |

A senha de todos é `zelo@2026`, conferida pela GatewayAPI.

<br>

## 📈 Observabilidade

* **Métricas:** `/actuator/prometheus`, com o contador de negócio `zelo_laudos_recebidos_total` por `tipo_exame` e `classificacao` (`SEM_REGRA` quando não há regra vigente). Reenvios não contam

* **Rastros:** OpenTelemetry com amostragem de 100%, exportados por OTLP para `OTLP_ENDPOINT`. A observação do `KafkaTemplate` está ligada, então o rastro do `POST /v1/laudos` continua na publicação do evento

* **Outbox:** o gauge `zelo_outbox_pendentes` mostra quantos eventos ainda não saíram para o Kafka. Fica perto de zero; se cresce, o Kafka está fora do ar ou recusando mensagens

* **Alerta:** `observabilidade/grafana/alertas-laudoapi.yml` é uma regra de alerta provisionada do Grafana que dispara quando `zelo_outbox_pendentes` passa de 50 por 5 minutos. Copie para `docker/grafana/provisioning/alerting/` da IndicadorAPI; a fonte de dados do Prometheus precisa ter `uid: prometheus`

* **Jaeger, Prometheus e Grafana:** sobem no Compose da IndicadorAPI; a LaudoAPI só expõe as métricas e envia os rastros

<br>

## 📨 Contrato dos Eventos

A LaudoAPI publica no tópico `achados.classificados` (nome na propriedade `zelo.kafka.topicos.achados`) um evento por laudo classificado como `CRITICO`, `ATENCAO` ou `DIAGNOSTICO`. `ROTINA`, laudo sem regra vigente e reenvio idêntico não geram evento. O consumidor é a JornadaAPI (grupo `jornadaapi`).

| Classificação | Tipo do evento |
|---|---|
| `CRITICO` | `AchadoCritico` |
| `ATENCAO` | `AchadoAtencao` |
| `DIAGNOSTICO` | `DiagnosticoConfirmado` |

* **Chave:** o `laudoId`, em texto, para os eventos do mesmo laudo caírem na mesma partição

* **Valor:** JSON em texto UTF-8 (`StringSerializer`), sem cabeçalho de tipo do Spring

* **Cabeçalho `tipo`:** o mesmo valor do campo `tipo` do corpo

* **Datas:** `ocorridoEm` em ISO-8601 com fuso (`-03:00`); datas sem hora em `yyyy-MM-dd`

* **CNS:** `paciente.cns` vai completo de propósito, porque a JornadaAPI precisa reconhecer a paciente. É o único tópico do Zelo com o CNS completo

```json
// chave: "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77" · cabeçalho tipo: AchadoCritico
{
  "eventoId": "3b0f6c1e-2d4a-4f7b-9c8e-1a2b3c4d5e6f",
  "tipo": "AchadoCritico",
  "versao": 1,
  "ocorridoEm": "2026-11-02T10:30:00-03:00",
  "laudoId": "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77",
  "protocolo": "LAB-2026-000123",
  "laboratorioCnes": "0000002",
  "paciente": { "cns": "700000000000003", "municipioIbge": "3550308", "unidadeReferenciaCnes": "0000001" },
  "linhaCuidado": "MAMA",
  "tipoExame": "MAMOGRAFIA_RASTREAMENTO",
  "resultado": "BI_RADS_5",
  "classificacao": "CRITICO",
  "conduta": "Suspeita de câncer: solicitar biópsia.",
  "prazoMetaDias": 7,
  "dataResultado": "2026-11-02",
  "regraVersao": 1
}
```

🔹 **Como o evento sai sem se perder**

1. O laudo e a linha do evento em `evento_outbox` são gravados na mesma transação. O payload fica cifrado com AES-GCM no banco.

2. A cada 2 segundos (`zelo.outbox.intervalo`), o agendador publica até 50 eventos pendentes, em ordem de criação, e só marca `PUBLICADO` depois da confirmação do Kafka. O ShedLock garante uma única instância publicando por vez.

3. Se o Kafka estiver fora do ar, o `POST /v1/laudos` continua respondendo 202. O evento fica `PENDENTE`, com o erro em `ultimo_erro` e uma nova tentativa agendada em `proxima_tentativa`, com espera de 2, 4, 8... segundos, até no máximo 5 minutos.

4. Na 10ª falha, o evento vai para `FALHA` e sai um log de erro com o `eventoId`. Ele só volta a `PENDENTE` por ação da gestão, que devolve todos os eventos em `FALHA` de uma vez, com as tentativas zeradas e o último erro guardado:

```bash
# Devolve os eventos em FALHA para PENDENTE (token do GESTOR)
curl -X POST http://localhost:9101/v1/admin/outbox/reprocessar -H "Authorization: Bearer $TOKEN_GESTOR"
```

5. Depois de publicado, o `cns` do payload guardado vira `***` mais os 4 últimos dígitos. A mensagem no Kafka segue com o CNS completo, como pede o contrato da JornadaAPI.

A LaudoAPI não consome tópicos, então não tem tópico de erros próprio. O `achados.classificados.dlt` é criado e usado pela JornadaAPI.

<br>

## 🎬 Demonstração

O trecho da LaudoAPI no vídeo do MVP corresponde aos dias 0 e 33 da jornada da Maria. As chamadas passam pelo gateway (porta 9100) com o token de `lab.central`.

🔹 **Antes de gravar**

1. Suba a rede `zelo`, o Compose da LaudoAPI e os dos outros serviços, com o banco limpo (`docker compose --profile api down -v` e `up -d --build`).

2. Abra o Kafka UI em http://localhost:8090, no tópico `achados.classificados`.

3. Faça o login de `lab.central` (Postman, pasta "Autenticação (GatewayAPI)").

🔹 **Dia 0: o laudo da Maria chega**

1. Envie `exemplos/laudo-birads5-maria.json` em `POST /v1/laudos`. A resposta é `202` com `situacao: CLASSIFICADO` e `classificacao: CRITICO`.

2. Mostre o laudo em `GET /v1/laudos/{laudoId}` (com o token de `ana.enfermeira`): conduta "Suspeita de câncer: solicitar biópsia." e CNS `***0003`.

3. No Kafka UI, a mensagem `AchadoCritico` aparece em segundos, com a chave igual ao `laudoId`.

4. Reenvie o mesmo JSON: a resposta é `200` com `reenvio: true`, e nenhuma mensagem nova aparece.

🔹 **Dia 33: o diagnóstico**

1. Envie `exemplos/laudo-anatomopatologico-maligno-maria.json`. A resposta é `202` com `classificacao: DIAGNOSTICO`.

2. No Kafka UI aparece `DiagnosticoConfirmado`, que inicia a Lei dos 60 dias na JornadaAPI.

🔹 **Para fechar**

* Mostre no `psql` que o banco não guarda o CNS legível:

```bash
# Mostra o CNS cifrado e o hash dos laudos
docker exec laudoapi-postgres psql -U postgres -d laudoapi -c "select protocolo, paciente_cns, paciente_cns_hash from laudos.laudo"
```

* Mostre o rastro do `POST /v1/laudos` no Jaeger, do controller até a publicação no Kafka.

<br>

## 🏛️ Arquitetura

A API segue a Clean Architecture no mesmo padrão do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, sem Spring, JPA, Jackson ou Kafka, e a `infra` guarda tudo o que depende de framework.

* **core/domain:** entidades e regras de negócio (`Laudo` com `classificar` e os eventos pendentes, `Paciente`, `RegraClassificacao`, `NovaVersaoRegras`, `EscopoLaudo`, `PoliticaNovaTentativa`, `AchadoClassificadoEvento`)

* **core/usecase:** um caso de uso por ação, com o método `executar` (`SalvarLaudoUseCase`, `BuscarLaudoUseCase`, `ListarLaudosUseCase`, `ListarRegrasUseCase`, `CriarVersaoRegrasUseCase`, `PublicarEventosPendentesUseCase`)

* **core/gateway:** interfaces que o caso de uso usa para buscar, gravar, publicar e medir (`LaudoGateway`, `RegraClassificacaoGateway`, `EventoOutboxGateway`, `PublicadorEventos`, `MetricasLaudo`)

* **core/controller:** fachada que reúne os casos de uso de um recurso (`LaudoController`, `RegraController`)

* **infra/controller:** controllers REST, requests com Bean Validation e Swagger (`LaudoWebController`, `RegraWebController`)

* **infra/adapter:** entidades JPA, converters de cifra, repositórios, implementação dos gateways e mappers (`LaudoJpaGateway`, `CnsCriptografadoConverter`, `LaudoSpecification`)

* **infra/mensageria e infra/agendador:** o publicador no Kafka (`KafkaPublicadorEventos`) e o agendador do outbox com ShedLock (`PublicadorOutboxAgendador`)

* **infra/config:** casos de uso como beans, segurança, Kafka, agendamentos, banco e Swagger (`SecurityConfig`, `KafkaConfig`, `AgendamentoConfig`)

🔹 **Passo a passo para um endpoint novo** (siga o `POST /v1/laudos` como exemplo)

1. Crie ou ajuste a classe de domínio em `core/domain`, com as validações no construtor.

2. Declare no gateway, em `core/gateway`, os métodos de que o caso de uso precisa.

3. Crie o caso de uso em `core/usecase/<recurso>/<acao>` com o método `executar`, sem anotações do Spring.

4. Exponha o caso de uso na fachada de `core/controller`.

5. Implemente o gateway em `infra/adapter/gateway`, com `@Transactional`, usando o repositório e o mapper.

6. Registre o caso de uso e a fachada como `@Bean` em `infra/config/bean`.

7. Crie o request em `infra/controller/dto` e o endpoint em `infra/controller/web`, nomeado pela ação (`salvarLaudo`, `listarLaudos`, `buscarLaudo`), e libere a rota para os papéis certos no `SecurityConfig`.

8. Trate os erros novos com uma exceção própria em `core/exceptions` e um método no `GlobalExceptionHandler`.

9. Escreva os testes: controller (com o token do papel), caso de uso e repositório, com os dados de teste em `src/test/resources/db/test`.

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - LaudoAPI.pdf`](Plano%20de%20Trabalho%20-%20LaudoAPI.pdf) traz as tarefas ZEL-1 a ZEL-15, na ordem em que foram construídas, os contratos dos eventos, do token e do ambiente compartilhados pelos cinco serviços e a lista de verificação usada na revisão.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/laudoapi
├── LaudoAPIApplication.java     # Classe de inicialização
├── core
│   ├── controller               # Fachada dos casos de uso
│   ├── domain                   # Laudo, regras, eventos, escopo de acesso e outbox
│   ├── dto                      # Respostas dos casos de uso, página e usuário autenticado
│   ├── enums                    # Tipo de exame, resultado, classificação e papel
│   ├── exceptions               # Exceções de negócio
│   ├── gateway                  # Interfaces de dados, publicação e métricas
│   └── usecase                  # Casos de uso
└── infra
    ├── adapter                  # JPA, converters de cifra, gateways e mappers
    ├── agendador                # Publicação agendada do outbox
    ├── config                   # Beans, segurança, Kafka, banco e Swagger
    ├── controller               # Controllers REST e requests
    ├── handler                  # Tratamento global de erros, 401 e 403
    ├── mensageria               # Publicador no Kafka
    └── metrica                  # Métricas de negócio e do outbox no Micrometer
```
