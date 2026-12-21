package br.com.fiap.laudoapi.infra.adapter.database.repository.laudo;

import br.com.fiap.laudoapi.infra.adapter.database.entity.laudo.LaudoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LaudoRepository extends JpaRepository<LaudoEntity, UUID>, JpaSpecificationExecutor<LaudoEntity> {

    Optional<LaudoEntity> findByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);
}