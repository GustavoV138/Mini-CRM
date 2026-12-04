package com.gustavo.minicrm.demo;

import com.gustavo.minicrm.exception.DemoLimitExceededException;
import com.gustavo.minicrm.repository.ClienteRepository;
import com.gustavo.minicrm.repository.ContatoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("demo")
public class DefaultDemoLimitService implements DemoLimitService {

    private final ClienteRepository clienteRepository;
    private final ContatoRepository contatoRepository;
    private final int maxRecords;

    public DefaultDemoLimitService(
            ClienteRepository clienteRepository,
            ContatoRepository contatoRepository,
            @Value("${demo.max-records-per-table:500}") int maxRecords
    ) {
        this.clienteRepository = clienteRepository;
        this.contatoRepository = contatoRepository;
        this.maxRecords = maxRecords;
    }

    @Override
    public void checkClienteLimit() {
        if (clienteRepository.count() >= maxRecords) {
            throw new DemoLimitExceededException("Limite da demo atingido para clientes (" + maxRecords + " registros). O banco de dados é resetado periodicamente.");
        }
    }

    @Override
    public void checkContatoLimit() {
        if (contatoRepository.count() >= maxRecords) {
            throw new DemoLimitExceededException("Limite da demo atingido para contatos (" + maxRecords + " registros). O banco de dados é resetado periodicamente.");
        }
    }
}
