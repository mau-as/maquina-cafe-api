package br.usp.each.maquinacafe.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MachineStateTest {
    @Test
    void storesCreditAndMachineStatus() {
        MachineState state = new MachineState();
        state.setCredit(new BigDecimal("12.50"));
        state.setStatus(MachineStatus.MANUTENCAO);
        assertEquals(new BigDecimal("12.50"), state.getCredit());
        assertEquals(MachineStatus.MANUTENCAO, state.getStatus());
    }

    @Test
    void countsPreparationsAndResetsAfterCleaning() {
        MachineState state = new MachineState();
        state.addCompleted();
        state.addCompleted();
        assertEquals(2, state.getCompletedSinceCleaning());
        state.clean();
        assertEquals(0, state.getCompletedSinceCleaning());
    }
}
