package br.com.fiap.laudoapi.infra.adapter.database.repository.regra;

import br.com.fiap.laudoapi.infra.adapter.database.entity.regra.RegraClassificacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RegraClassificacaoRepository extends JpaRepository<RegraClassificacaoEntity, UUID> {

}