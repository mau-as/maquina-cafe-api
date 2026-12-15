package br.usp.each.maquinacafe.repository;
import br.usp.each.maquinacafe.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product,Long> {}
