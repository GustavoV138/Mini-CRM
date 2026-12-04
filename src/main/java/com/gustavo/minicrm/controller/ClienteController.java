package com.gustavo.minicrm.controller;

import com.gustavo.minicrm.demo.DemoLimitService;
import com.gustavo.minicrm.dto.ClienteRequest;
import com.gustavo.minicrm.dto.ContatoRequest;
import com.gustavo.minicrm.exception.ResourceNotFoundException;
import com.gustavo.minicrm.model.Cliente;
import com.gustavo.minicrm.model.Contato;
import com.gustavo.minicrm.repository.ClienteRepository;
import com.gustavo.minicrm.repository.ContatoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Gerenciamento de clientes e seus contatos")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final ContatoRepository contatoRepository;
    private final DemoLimitService demoLimitService;

    public ClienteController(ContatoRepository contatoRepository, ClienteRepository clienteRepository, DemoLimitService demoLimitService) {
        this.clienteRepository = clienteRepository;
        this.contatoRepository = contatoRepository;
        this.demoLimitService = demoLimitService;
    }

    @PostMapping
    @Operation(summary = "Cadastrar um novo cliente")
    public ResponseEntity<Cliente> criarCliente(@Valid @RequestBody ClienteRequest payload) {
        demoLimitService.checkClienteLimit();
        Cliente cliente = new Cliente();
        cliente.setNome(payload.nome());
        cliente.setEmail(payload.email());
        Cliente salvo = clienteRepository.save(cliente);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(location).body(salvo);
    }

    @GetMapping
    @Operation(summary = "Listar clientes (limitado aos 50 mais recentes)")
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.ok(clienteRepository.findTop50ByOrderByIdDesc());
    }

    @PostMapping("/{id}/contatos")
    @Operation(summary = "Cadastrar um contato para um cliente")
    public ResponseEntity<Contato> criarContato(@PathVariable Long id, @Valid @RequestBody ContatoRequest payload) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + id));

        demoLimitService.checkContatoLimit();

        Contato contato = new Contato(payload.tipo(), payload.valor(), cliente);
        Contato salvo = contatoRepository.save(contato);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{contatoId}")
                .buildAndExpand(salvo.getId())
                .toUri();

        return ResponseEntity.created(location).body(salvo);
    }

    @GetMapping("/{id}/contatos")
    @Operation(summary = "Listar contatos de um cliente")
    public ResponseEntity<List<Contato>> listarContatos(@PathVariable Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + id));

        return ResponseEntity.ok(cliente.getContatos());
    }
}
