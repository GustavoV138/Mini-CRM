package com.gustavo.minicrm.dto;

import jakarta.validation.constraints.NotBlank;

public record ContatoRequest(

        @NotBlank(message = "O tipo do contato é obrigatório")
        String tipo,

        @NotBlank(message = "O valor do contato é obrigatório")
        String valor

) {}
