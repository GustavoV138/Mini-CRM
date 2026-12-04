# Mini CRM API

Uma API REST simples para gerenciamento de clientes e seus respectivos contatos, desenvolvida com Spring Boot e persistência de dados em banco de dados em memória (H2).

---

## 🛠️ Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Framework:** Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Validation)
* **Documentação Interativa:** OpenAPI 3 / Swagger UI (`springdoc-openapi`)
* **Banco de Dados:** H2 Database (modo PostgreSQL em memória no perfil demo)
* **Gerenciador de Dependências:** Maven

---

## 📁 Estrutura do Projeto

* `src/main/java/.../controller/ClienteController.java`: Endpoints da API para gerenciar clientes e contatos.
* `src/main/java/.../controller/HealthController.java`: Endpoint de monitoramento leve (`/health`).
* `src/main/java/.../model/Cliente.java`: Entidade Cliente contendo nome, e-mail e relacionamento com contatos.
* `src/main/java/.../model/Contato.java`: Entidade Contato contendo tipo, valor e vínculo com o cliente.
* `src/main/java/.../repository`: Interfaces Spring Data JPA (`ClienteRepository` e `ContatoRepository`).
* `src/main/java/.../filter`: Filtro de controle de taxa (rate limit) e proteção de payload.
* `src/main/java/.../demo`: Serviços de carga inicial (seed) e controle de teto de registros.

---

## ⚙️ Pré-requisitos

Para rodar este projeto, você precisará de:
* **Java JDK 21** ou superior
* **Maven** (opcional, o wrapper `./mvnw` está incluso)

---

## 🚀 Como Executar

### 1. Iniciar a Aplicação (Perfil Padrão)
Abra o terminal no diretório raiz do projeto e execute:

**No Windows (PowerShell/CMD):**
```bash
.\mvnw.cmd spring-boot:run
```

**No Linux/macOS:**
```bash
chmod +x ./mvnw
./mvnw spring-boot:run
```

A aplicação iniciará na porta **8080** por padrão.

---

## 🌐 Demo Pública

Esta aplicação possui configurações dedicadas para execução como demonstração pública no free tier do Render.

> ⚠️ **Aviso de Dados Temporários:** Todos os dados da demonstração residem em banco de dados em memória. As informações são reiniciadas automaticamente a cada 2 horas e sempre que a instância for reiniciada. Há também um teto máximo de 500 registros por tabela.

### 1. Executando Localmente com o Perfil `demo`

**No Windows (PowerShell):**
```powershell
$env:SPRING_PROFILES_ACTIVE="demo"
$env:CORS_ALLOWED_ORIGINS="http://localhost:4200"
.\mvnw.cmd spring-boot:run
```

**No Linux/macOS:**
```bash
SPRING_PROFILES_ACTIVE=demo CORS_ALLOWED_ORIGINS=http://localhost:4200 ./mvnw spring-boot:run
```

### 2. Variáveis de Ambiente Suportadas

| Variável | Padrão | Descrição |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `default` | Ativa configurações da demo quando definido como `demo`. |
| `PORT` | `8080` | Porta HTTP utilizada pelo servidor embutido. |
| `CORS_ALLOWED_ORIGINS` | *(vazio)* | Lista separada por vírgulas de origens frontend autorizadas. |
| `DEMO_RESET_INTERVAL_MS` | `7200000` (2h) | Intervalo de reinicialização dos dados em milissegundos. |
| `DEMO_MAX_RECORDS` | `500` | Teto de registros por tabela antes de emitir HTTP 429. |
| `DEMO_RATE_LIMIT_RPM` | `60` | Máximo de requisições por minuto por endereço IP. |
| `DEMO_MAX_BODY_BYTES` | `10240` (10 KB) | Tamanho máximo permitido no corpo das requisições. |

### 3. Deploy no Render via Blueprint

1. Faça o fork ou envie este repositório para o seu GitHub / GitLab.
2. Acesse o painel do [Render](https://render.com) e crie um novo **Blueprint**.
3. Selecione o repositório. O Render detectará automaticamente o arquivo `render.yaml`.
4. Configure a variável `CORS_ALLOWED_ORIGINS` com a URL do seu frontend (ex: seu portfólio Angular).
5. Conclua o deploy. O Render gerenciará o container Docker utilizando a compilação multi-stage com JDK/JRE 21.

---

## 🔌 API Endpoints e Documentação

O Swagger UI interativo está disponível em:
* `http://localhost:8080/swagger-ui/index.html`

Principais rotas:

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/health` | Verificação de disponibilidade sem consulta ao banco (isento de rate limit) |
| `POST` | `/clientes` | Cadastra um novo cliente (retorna `201 Created` e validação com `400 ProblemDetail`) |
| `GET` | `/clientes` | Lista os últimos 50 clientes cadastrados |
| `POST` | `/clientes/{id}/contatos` | Adiciona um contato ao cliente informado (`201 Created` ou `404 ProblemDetail`) |
| `GET` | `/clientes/{id}/contatos` | Lista contatos vinculados ao cliente informado (`200 OK` ou `404 ProblemDetail`) |

---

## 📝 Exemplos de Requisições (JSON)

### 1. Cadastrar Cliente (`POST /clientes`)
```json
{
  "nome": "João Silva",
  "email": "joao.silva@email.com"
}
```

### 2. Cadastrar Contato (`POST /clientes/{id}/contatos`)
```json
{
  "tipo": "Telefone",
  "valor": "+55 (11) 99999-9999"
}
```
