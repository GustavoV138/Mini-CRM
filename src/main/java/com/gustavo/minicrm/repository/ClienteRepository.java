package com.gustavo.minicrm.repository;

import com.gustavo.minicrm.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findTop50ByOrderByIdDesc();
}
