package br.com.comercioagil.api.repository;

import br.com.comercioagil.api.model.entity.Categoria;
import br.com.comercioagil.api.model.enums.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CategoriaRepository extends JpaRepository<Categoria, Long>, JpaSpecificationExecutor<Categoria> {

    boolean existsByNomeIgnoreCaseAndTipo(String nome, CategoryType tipo);

    boolean existsByNomeIgnoreCaseAndTipoAndIdNot(String nome, CategoryType tipo, Long id);
}
