package br.com.fiap.laudoapi.infra.controller.web;

public class ExemplosSwagger {

    public static final String LAUDO_RECEBIDO = """
            { "laudoId": "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77", "situacao": "CLASSIFICADO", "classificacao": "CRITICO", "reenvio": false }
            """;

    public static final String LAUDO_REENVIADO = """
            { "laudoId": "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77", "situacao": "CLASSIFICADO", "classificacao": "CRITICO", "reenvio": true }
            """;

    public static final String LAUDO = """
            {
              "laudoId": "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77",
              "protocolo": "LAB-2026-000123",
              "laboratorioCnes": "0000002",
              "paciente": { "cnsMascarado": "***0003", "municipioIbge": "3550308", "unidadeReferenciaCnes": "0000001" },
              "linhaCuidado": "MAMA",
              "tipoExame": "MAMOGRAFIA_RASTREAMENTO",
              "resultado": "BI_RADS_5",
              "dataResultado": "2026-12-01",
              "dataRecebimento": "2026-12-01T10:30:00",
              "situacao": "CLASSIFICADO",
              "classificacao": "CRITICO",
              "conduta": "Suspeita de câncer: solicitar biópsia.",
              "regraId": "f29ffe1f-b59f-4ea2-a328-761e131ca790",
              "dataClassificacao": "2026-12-01T10:30:00"
            }
            """;

    public static final String PAGINA_LAUDOS = """
            {
              "conteudo": [
                {
                  "laudoId": "c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77",
                  "protocolo": "LAB-2026-000123",
                  "laboratorioCnes": "0000002",
                  "paciente": { "cnsMascarado": "***0003", "municipioIbge": "3550308", "unidadeReferenciaCnes": "0000001" },
                  "linhaCuidado": "MAMA",
                  "tipoExame": "MAMOGRAFIA_RASTREAMENTO",
                  "resultado": "BI_RADS_5",
                  "dataResultado": "2026-12-01",
                  "dataRecebimento": "2026-12-01T10:30:00",
                  "situacao": "CLASSIFICADO",
                  "classificacao": "CRITICO",
                  "conduta": "Suspeita de câncer: solicitar biópsia.",
                  "regraId": "f29ffe1f-b59f-4ea2-a328-761e131ca790",
                  "dataClassificacao": "2026-12-01T10:30:00"
                }
              ],
              "pagina": 0,
              "tamanho": 20,
              "totalElementos": 1,
              "totalPaginas": 1
            }
            """;

    public static final String REGRAS = """
            [
              {
                "id": "f29ffe1f-b59f-4ea2-a328-761e131ca790",
                "versao": 1,
                "linhaCuidado": "MAMA",
                "tipoExame": "MAMOGRAFIA_RASTREAMENTO",
                "resultado": "BI_RADS_5",
                "classificacao": "CRITICO",
                "conduta": "Suspeita de câncer: solicitar biópsia.",
                "prazoMetaDias": 7,
                "vigenteDesde": "2026-01-01",
                "vigenteAte": null
              }
            ]
            """;

    public static final String VERSAO_REGRAS = """
            { "versao": 2, "vigenteDesde": "2027-01-01", "totalRegras": 26, "alteradas": 1 }
            """;

    public static final String DIAGNOSTIC_REPORT = """
            {
              "resourceType": "DiagnosticReport",
              "contained": [
                {
                  "resourceType": "Patient",
                  "id": "paciente",
                  "identifier": [ { "system": "http://rnds.saude.gov.br/fhir/r4/NamingSystem/cns", "value": "700000000000010" } ],
                  "address": [ { "city": "3550308" } ],
                  "generalPractitioner": [ { "identifier": { "system": "http://rnds.saude.gov.br/fhir/r4/NamingSystem/cnes", "value": "0000001" } } ]
                }
              ],
              "identifier": [ { "value": "LAB-2026-000125" } ],
              "status": "final",
              "code": { "coding": [ { "system": "urn:zelo:CodeSystem:tipo-exame", "code": "MAMOGRAFIA_DIAGNOSTICA" } ] },
              "subject": { "reference": "#paciente" },
              "issued": "2026-12-20T10:30:00-03:00",
              "performer": [ { "identifier": { "system": "http://rnds.saude.gov.br/fhir/r4/NamingSystem/cnes", "value": "0000002" } } ],
              "conclusionCode": [ { "coding": [ { "system": "urn:zelo:CodeSystem:resultado-exame", "code": "BI_RADS_4" } ] } ]
            }
            """;

    public static final String REPROCESSAMENTO_OUTBOX = """
            { "reprocessados": 3 }
            """;

    public static final String ERRO_400 = """
            { "status": 400, "title": "Erro de Validação!", "instance": "/v1/laudos", "type": "/LaudoAPI/problems/erro-de-validacao", "detail": "A requisição contém dados inválidos!", "errors": [ { "campo": "paciente.cns", "mensagem": "O CNS do paciente deve ter 15 dígitos!" } ], "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_400_FHIR = """
            { "status": 400, "title": "Requisição Inválida!", "instance": "/fhir/DiagnosticReport", "type": "/LaudoAPI/problems/argumento-invalido", "detail": "Só é possível receber DiagnosticReport com status final!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_401 = """
            { "status": 401, "title": "Não Autenticado!", "instance": "/v1/laudos", "type": "/LaudoAPI/problems/nao-autenticado", "detail": "Envie um token JWT válido no cabeçalho Authorization!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_403 = """
            { "status": 403, "title": "Acesso Negado!", "instance": "/v1/laudos/c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77", "type": "/LaudoAPI/problems/acesso-negado", "detail": "Este laudo está fora da unidade ou do município do seu acesso!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_404 = """
            { "status": 404, "title": "Laudo Não Encontrado!", "instance": "/v1/laudos/c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77", "type": "/LaudoAPI/problems/laudo-nao-encontrado", "detail": "Não existe laudo com o ID c41e9a0b-7d2f-4f5e-8a61-0b9e3c2d1f77!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_409_LAUDO = """
            { "status": 409, "title": "Laudo Já Recebido!", "instance": "/v1/laudos", "type": "/LaudoAPI/problems/laudo-ja-recebido", "detail": "O protocolo LAB-2026-000123 do laboratório 0000002 já foi recebido com dados diferentes!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    public static final String ERRO_409_VERSAO = """
            { "status": 409, "title": "Versão Futura Já Existe!", "instance": "/v1/regras/versoes", "type": "/LaudoAPI/problems/versao-futura-ja-existe", "detail": "Já existe uma versão da tabela de regras que ainda não entrou em vigor!", "timestamp": "01/12/2026 - 10:30:00" }
            """;

    private ExemplosSwagger() {}
}