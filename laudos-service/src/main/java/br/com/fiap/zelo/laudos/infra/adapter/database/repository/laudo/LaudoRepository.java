package br.com.fiap.zelo.laudos.infra.adapter.database.repository.laudo;

import br.com.fiap.zelo.laudos.infra.adapter.database.entity.laudo.LaudoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LaudoRepository extends JpaRepository<LaudoEntity, UUID> {

    boolean existsByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);
}