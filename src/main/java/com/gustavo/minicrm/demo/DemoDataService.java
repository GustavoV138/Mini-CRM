package com.gustavo.minicrm.demo;

import com.gustavo.minicrm.model.Cliente;
import com.gustavo.minicrm.model.Contato;
import com.gustavo.minicrm.repository.ClienteRepository;
import com.gustavo.minicrm.repository.ContatoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Profile("demo")
public class DemoDataService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataService.class);

    private final ClienteRepository clienteRepository;
    private final ContatoRepository contatoRepository;
    private final Object lock = new Object();

    public DemoDataService(ClienteRepository clienteRepository, ContatoRepository contatoRepository) {
        this.clienteRepository = clienteRepository;
        this.contatoRepository = contatoRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Perfil 'demo' ativo. Executando seed inicial dos dados da demo...");
        resetAndSeed();
    }

    @Scheduled(fixedDelayString = "${demo.reset.interval-ms:7200000}", initialDelayString = "${demo.reset.interval-ms:7200000}")
    public void scheduledReset() {
        log.info("Executando reset agendado do banco de dados da demo...");
        resetAndSeed();
        log.info("Reset agendado concluído com sucesso.");
    }

    @Transactional
    public void resetAndSeed() {
        synchronized (lock) {
            contatoRepository.deleteAll();
            clienteRepository.deleteAll();

            // Cliente 1 (2 contatos)
            Cliente c1 = new Cliente();
            c1.setNome("Ana Silva");
            c1.setEmail("ana.silva@exemplo.com");
            Contato c1k1 = new Contato("E-mail", "ana.silva@exemplo.com", c1);
            Contato c1k2 = new Contato("Telefone", "+55 (11) 98765-4321", c1);
            c1.setContatos(List.of(c1k1, c1k2));
            clienteRepository.save(c1);

            // Cliente 2 (1 contato)
            Cliente c2 = new Cliente();
            c2.setNome("Carlos Eduardo Santos");
            c2.setEmail("carlos.santos@exemplo.com");
            Contato c2k1 = new Contato("WhatsApp", "+55 (21) 99876-5432", c2);
            c2.setContatos(List.of(c2k1));
            clienteRepository.save(c2);

            // Cliente 3 (2 contatos)
            Cliente c3 = new Cliente();
            c3.setNome("Mariana Costa");
            c3.setEmail("mariana.costa@exemplo.com");
            Contato c3k1 = new Contato("Telefone", "+55 (31) 97654-3210", c3);
            Contato c3k2 = new Contato("LinkedIn", "https://linkedin.com/in/mariana-costa-demo", c3);
            c3.setContatos(List.of(c3k1, c3k2));
            clienteRepository.save(c3);

            log.info("Seed da demo concluído: 3 clientes criados com 1 a 2 contatos cada.");
        }
    }
}
