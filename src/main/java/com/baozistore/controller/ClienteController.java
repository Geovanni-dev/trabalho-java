package com.baozistore.controller;

import com.baozistore.model.Cliente;
import com.baozistore.repository.ClienteRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteRepository clientes;

    public ClienteController(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    @PostMapping
    public ResponseEntity<Resposta> criar(@Valid @RequestBody Cadastro dados) {
        Cliente cliente = clientes.save(new Cliente(dados.nome(), dados.clienteDesde()));
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(cliente.getId()).toUri();
        return ResponseEntity.created(local).body(Resposta.de(cliente));
    }

    @GetMapping
    public List<Resposta> listar() {
        return clientes.findAll().stream().map(Resposta::de).toList();
    }

    @GetMapping("/{id}")
    public Resposta consultar(@PathVariable Long id) {
        return Resposta.de(buscar(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        Cliente cliente = buscar(id);
        try {
            clientes.delete(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cliente vinculado a um pedido", e);
        }
    }

    private Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));
    }

    public record Cadastro(@NotBlank @Size(max = 255) String nome,
                           @NotNull LocalDate clienteDesde) {
    }

    public record Resposta(Long id, String nome, LocalDate clienteDesde) {
        static Resposta de(Cliente cliente) {
            return new Resposta(cliente.getId(),
                    cliente.getNome(), cliente.getClienteDesde());
        }
    }
}
