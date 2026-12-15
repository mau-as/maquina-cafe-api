package br.usp.each.maquinacafe.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "machine_state")
public class MachineState {
    @Id
    private Long id = 1L;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal credit = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MachineStatus status = MachineStatus.PRONTA;

    @Column(nullable = false)
    private int completedSinceCleaning = 0;

    public MachineState() {
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public MachineStatus getStatus() {
        return status;
    }

    public int getCompletedSinceCleaning() {
        return completedSinceCleaning;
    }

    public void setCredit(BigDecimal value) {
        credit = value;
    }

    public void setStatus(MachineStatus value) {
        status = value;
    }

    public void addCompleted() {
        completedSinceCleaning++;
    }

    public void clean() {
        completedSinceCleaning = 0;
    }
}
