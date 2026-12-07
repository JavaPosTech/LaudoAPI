INSERT INTO laudos.laudo (id, protocolo, laboratorio_cnes, paciente_cns, municipio_ibge, unidade_referencia_cnes, tipo_exame, resultado, data_resultado, data_recebimento, situacao)
VALUES
    (gen_random_uuid(), 'LAB-2026-000001', '0000002', '700000000000001', '3550308', '0000001', 'MAMOGRAFIA_RASTREAMENTO', 'BI_RADS_5', CURRENT_DATE - 3, CURRENT_TIMESTAMP - INTERVAL '2 days', 'RECEBIDO'),
    (gen_random_uuid(), 'LAB-2026-000002', '0000002', '700000000000002', '3550308', '0000001', 'DNA_HPV', 'HPV_NAO_DETECTADO', CURRENT_DATE - 5, CURRENT_TIMESTAMP - INTERVAL '4 days', 'RECEBIDO');
