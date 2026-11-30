package com.baozistore.controller;

import com.baozistore.model.Produto;
import com.baozistore.repository.ProdutoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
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
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoRepository produtos;

    public ProdutoController(ProdutoRepository produtos) {
        this.produtos = produtos;
    }

    @PostMapping
    public ResponseEntity<Resposta> criar(@Valid @RequestBody Cadastro dados) {
        Produto produto = produtos.save(new Produto(dados.nome(), dados.preco(), dados.estoque()));
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(produto.getId()).toUri();
        return ResponseEntity.created(local).body(Resposta.de(produto));
    }

    @GetMapping
    public List<Resposta> listar() {
        return produtos.findAll().stream().map(Resposta::de).toList();
    }

    @GetMapping("/{id}")
    public Resposta consultar(@PathVariable Long id) {
        return Resposta.de(buscar(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        Produto produto = buscar(id);
        try {
            produtos.delete(produto);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto vinculado a um pedido", e);
        }
    }

    private Produto buscar(Long id) {
        return produtos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    public record Cadastro(@NotBlank @Size(max = 255) String nome,
                           @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal preco,
                           @NotNull Boolean estoque) {
    }

    public record Resposta(Long id, String nome, BigDecimal preco, Boolean estoque) {
        static Resposta de(Produto produto) {
            return new Resposta(produto.getId(),
                    produto.getNome(), produto.getPreco(), produto.getEstoque());
        }
    }
}
