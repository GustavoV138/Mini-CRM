package com.gustavo.minicrm.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!demo")
public class NoOpDemoLimitService implements DemoLimitService {
    @Override
    public void checkClienteLimit() {
        // Sem restrição de limite no perfil padrão
    }

    @Override
    public void checkContatoLimit() {
        // Sem restrição de limite no perfil padrão
    }
}
