package br.usp.each.maquinacafe.controller;

import br.usp.each.maquinacafe.dto.Requests.CreditRequest;
import br.usp.each.maquinacafe.dto.Requests.LoginRequest;
import br.usp.each.maquinacafe.dto.Requests.MaintenanceRequest;
import br.usp.each.maquinacafe.dto.Requests.OrderRequest;
import br.usp.each.maquinacafe.dto.Requests.PriceRequest;
import br.usp.each.maquinacafe.dto.Requests.RefillRequest;
import br.usp.each.maquinacafe.service.MachineService;
import br.usp.each.maquinacafe.exception.ApiException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class MachineController {
    private final MachineService service;
    private final String operatorToken;

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP2",
            justification = "The injected service is a Spring-managed dependency used by this controller.")
    public MachineController(MachineService service,
            @Value("${operator.token}") String operatorToken) {
        this.service = service;
        this.operatorToken = operatorToken;
    }

    @GetMapping("/produtos")
    public Object menu() { return service.menu(); }

    @GetMapping("/status")
    public Object status() { return service.status(); }

    @PostMapping("/credito")
    public Object credit(@Valid @RequestBody CreditRequest request) {
        return service.addCredit(request.valor());
    }

    @PostMapping("/troco")
    public Object refund() { return service.refund(); }

    @PostMapping("/pedidos")
    public Object order(@Valid @RequestBody OrderRequest request) {
        return service.change(request.produtoId(), request.acucar());
    }

    @GetMapping("/pedidos/{id}")
    public Object getOrder(@PathVariable Long id) { return service.getOrder(id); }

    @PostMapping("/pedidos/{id}/cancelar")
    public Object cancel(@PathVariable Long id) { return service.cancel(id); }

    @PostMapping("/operador/login")
    public Object login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.usuario(), request.senha());
    }

    @GetMapping("/operador/estoque")
    public Object stock(@RequestHeader(value = "Authorization", required = false) String token) {
        authenticate(token);
        return service.stock();
    }

    @PostMapping("/operador/estoque/reabastecer")
    public Object refill(@RequestHeader(value = "Authorization", required = false) String token,
            @Valid @RequestBody RefillRequest request) {
        authenticate(token);
        service.refill(request.ingrediente(), request.quantidade());
        return Map.of("mensagem", "Estoque reabastecido.");
    }

    @PutMapping("/operador/produtos/{id}/preco")
    public Object price(@RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable Long id, @Valid @RequestBody PriceRequest request) {
        authenticate(token);
        service.price(id, request.preco());
        return Map.of("mensagem", "Preço atualizado.");
    }

    @PostMapping("/operador/manutencao")
    public Object maintenance(@RequestHeader(value = "Authorization", required = false) String token,
            @Valid @RequestBody MaintenanceRequest request) {
        authenticate(token);
        return service.maintenance(request.entrar());
    }

    @PostMapping("/operador/limpeza")
    public Object clean(@RequestHeader(value = "Authorization", required = false) String token) {
        authenticate(token);
        service.clean();
        return Map.of("mensagem", "Limpeza registrada.");
    }

    @GetMapping("/operador/relatorio")
    public Object report(@RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam LocalDateTime inicio, @RequestParam LocalDateTime fim) {
        authenticate(token);
        return service.report(inicio, fim);
    }

    private void authenticate(String authorization) {
        String expected = "Bearer " + operatorToken;
        if (authorization == null || !java.security.MessageDigest.isEqual(
                expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                authorization.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "NAO_AUTORIZADO", "Token ausente ou inválido.");
        }
    }
}
