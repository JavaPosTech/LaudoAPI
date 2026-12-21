package br.com.fiap.laudoapi.infra.adapter.database.repository.regra;

import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.infra.adapter.database.entity.regra.RegraClassificacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegraClassificacaoRepository extends JpaRepository<RegraClassificacaoEntity, UUID> {

    @Query("""
            select r from RegraClassificacaoEntity r
            where r.vigenteDesde <= :data
              and (r.vigenteAte is null or r.vigenteAte >= :data)
            order by r.tipoExame, r.resultado
            """)
    List<RegraClassificacaoEntity> findVigentesEm(@Param("data") LocalDate data);

    @Query("""
            select r from RegraClassificacaoEntity r
            where r.tipoExame = :tipoExame
              and r.resultado = :resultado
              and r.vigenteDesde <= :data
              and (r.vigenteAte is null or r.vigenteAte >= :data)
            """)
    Optional<RegraClassificacaoEntity> findVigente(@Param("tipoExame") TipoExame tipoExame, @Param("resultado") ResultadoExame resultado, @Param("data") LocalDate data);

    @Query("select coalesce(max(r.versao), 0) from RegraClassificacaoEntity r")
    int buscarMaiorVersao();

    boolean existsByVigenteDesdeAfter(LocalDate data);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update RegraClassificacaoEntity r set r.vigenteAte = :fim where r.versao = :versao and (r.vigenteAte is null or r.vigenteAte > :fim)")
    int encerrarVersao(@Param("versao") int versao, @Param("fim") LocalDate fim);
}