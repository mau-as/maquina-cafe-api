package br.usp.each.maquinacafe.repository;
import br.usp.each.maquinacafe.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InventoryRepository extends JpaRepository<InventoryItem,Ingredient> {}
