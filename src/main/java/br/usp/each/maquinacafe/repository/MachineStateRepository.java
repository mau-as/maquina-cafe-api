package br.usp.each.maquinacafe.repository;
import br.usp.each.maquinacafe.model.MachineState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
public interface MachineStateRepository extends JpaRepository<MachineState,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select m from MachineState m where m.id=1") Optional<MachineState> lockState();
}
