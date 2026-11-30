package com.nexus.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nexus.backend.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long>{

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdNot(String nome, Long id);

    @Query(value = "select * from produto where excluido = true", nativeQuery = true)
    List<Produto> findDesativados();

    @Query(value = "select * from produto where id = :id and excluido = true", nativeQuery = true)
    Optional<Produto> findDesativadoById(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update produto set excluido = false where id = :id", nativeQuery = true)
    void reativar(@Param("id") Long id);
}
