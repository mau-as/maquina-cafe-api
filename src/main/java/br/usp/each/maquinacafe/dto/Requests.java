package br.usp.each.maquinacafe.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public final class Requests {
 private Requests() {}
 public record CreditRequest(@NotNull @DecimalMin("0.01") BigDecimal valor) {}
 public record OrderRequest(@NotNull Long produtoId,@Min(0) @Max(3) int acucar) {}
 public record RefillRequest(@NotNull br.usp.each.maquinacafe.model.Ingredient ingrediente,@Min(1) int quantidade) {}
 public record PriceRequest(@NotNull @DecimalMin(value="0.01") BigDecimal preco) {}
 public record LoginRequest(@NotBlank String usuario,@NotBlank String senha) {}
 public record MaintenanceRequest(boolean entrar) {}
 public record ReportRequest(@NotNull java.time.LocalDateTime inicio,@NotNull java.time.LocalDateTime fim) {}
}
