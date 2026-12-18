# GitVet — Sistema de Gestão para Clínicas Veterinárias

Sistema relacional e aplicação CLI em **Java 17 + Spring Boot 3** para gestão completa de **tutores, animais, veterinários, serviços, consultas, histórico clínico e relatórios gerenciais**, com modelagem completa em **Microsoft SQL Server (T-SQL)**, suporte alternativo a **PostgreSQL** e **H2**, e ambiente pronto em **Docker / Docker Compose**.

Projeto acadêmico desenvolvido em dupla na **Faculdade Católica Imaculada Conceição do Recife (FICR)** — disciplina de Banco de Dados Relacional (junho de 2026, Prof. Fred Lucena).

![Java 17](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20Server%202022-T--SQL-CC2927?logo=microsoftsqlserver&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL%2017-Suportado-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![License MIT](https://img.shields.io/badge/License-MIT-blue.svg)

---

## Principais Funcionalidades

- **CRUD completo via console interativo (tabelas ASCII)** para Tutores, Animais, Veterinários, Serviços e Consultas.
- **Edição inteligente:** pressione `[ENTER]` para manter o valor atual durante atualizações.
- **Exclusão segura:** confirmação textual explícita `(s/n)` antes de remover registros.
- **Regras de negócio e integridade:** CPF e CRMV únicos, sexo (`M`/`F`), peso positivo (`> 0`), animal obrigatoriamente vinculado a tutor e consulta vinculada a animal e veterinário.
- **Relacionamento N:N com cálculo automático:** múltiplos serviços por consulta com cálculo de `valor_total`.
- **Histórico clínico e relatórios gerenciais:** consulta por animal + indicadores agregados (`COUNT`, `SUM`, `AVG`, `MAX`, `MIN`).
- **Automação T-SQL no SQL Server:** índice `IDX_Consulta_Data`, função `fn_IdadeAnimal`, stored procedure `sp_HistoricoAnimal` e trigger de auditoria `tr_LogConsulta_Update`.
- **Docker Compose pronto:** sobe o SQL Server 2022 e aplica automaticamente DDL, DML e automações na primeira execução (sem perder dados ao reiniciar).
- **Testes unitários** com JUnit 5 e Mockito cobrindo regras de negócio críticas.

---

## Modelo Entidade-Relacionamento

```mermaid
erDiagram
    TUTOR ||--o{ ANIMAL : possui
    ANIMAL ||--o{ CONSULTA : realiza
    VETERINARIO ||--o{ CONSULTA : atende
    CONSULTA ||--o{ CONSULTA_SERVICO : contem
    SERVICO ||--o{ CONSULTA_SERVICO : compoe

    TUTOR {
        int id_tutor PK
        varchar nome
        varchar cpf UK
        varchar telefone
        varchar email UK
    }
    ANIMAL {
        int id_animal PK "IDENTITY(1000,10)"
        varchar nome
        varchar especie
        varchar raca
        char sexo "CHECK M/F"
        date data_nascimento
        decimal peso "CHECK > 0"
        int id_tutor FK
    }
    VETERINARIO {
        int id_veterinario PK
        varchar nome
        varchar crmv UK
        varchar especialidade
    }
    CONSULTA {
        int id_consulta PK
        datetime data_consulta
        varchar observacoes
        decimal valor_total "DEFAULT 0"
        int id_animal FK
        int id_veterinario FK
    }
    SERVICO {
        int id_servico PK
        varchar descricao
        decimal valor
    }
    CONSULTA_SERVICO {
        int id_consulta PK, FK
        int id_servico PK, FK
    }
    LOG_CONSULTA {
        int id_log PK
        datetime data_log
        varchar descricao
    }
```

A documentação completa está em [`docs/dicionario-de-dados.md`](docs/dicionario-de-dados.md) e [`docs/requisitos.md`](docs/requisitos.md).

---

## Estrutura do Projeto

```text
gitvet/
├── database/
│   ├── sql-server/
│   │   ├── 01_ddl_criar_banco_e_tabelas.sql
│   │   ├── 02_dml_dados_iniciais.sql
│   │   ├── 03_automacoes_e_indice.sql
│   │   ├── 04_consultas_e_relatorios.sql
│   │   └── 05_seguranca_e_extras.sql
│   └── postgresql/
│       └── 01_schema_postgres.sql
├── docker/
│   └── sqlserver/
│       └── init-db.sh
├── docs/
│   ├── dicionario-de-dados.md
│   ├── guia-github.md
│   └── requisitos.md
├── src/
│   ├── main/java/com/gitvet/
│   │   ├── GitVetApplication.java
│   │   ├── MenuConsole.java
│   │   ├── cli/ConsoleTable.java
│   │   ├── config/DataInitializer.java
│   │   ├── model/
│   │   ├── repository/
│   │   └── service/
│   ├── main/resources/
│   │   ├── application.properties
│   │   ├── application-h2.properties
│   │   ├── application-sqlserver.properties
│   │   └── application-postgres.properties
│   └── test/
│       ├── java/com/gitvet/service/GitVetServiceTest.java
│       └── resources/application-test.properties
├── .dockerignore
├── .env.example
├── .gitattributes
├── .gitignore
├── compose.yaml
├── Dockerfile
├── LICENSE
└── pom.xml
```

---

## Executar com Docker (Recomendado)

### Pré-requisitos
- **Docker Desktop** (ou Docker Engine + Compose v2)

### 1. Prepare o arquivo `.env`
No PowerShell, dentro da pasta `gitvet/`:

```powershell
Copy-Item .env.example .env
```

*(Opcional)* Edite `.env` e troque `MSSQL_SA_PASSWORD` (e `GITVET_SQLSERVER_PASSWORD`, se usar login dedicado) por uma senha forte de no mínimo 8 caracteres contendo maiúsculas, minúsculas, números e símbolos.

### 2. SQL Server 2022 + init automático + App CLI
```powershell
# Sobe o SQL Server e executa 01 -> 02 -> 03 automaticamente na 1a vez
docker compose up -d

# Acompanhe o log da inicializacao (opcional)
docker compose logs -f sqlserver-init

# Abre o menu interativo do GitVet conectado ao SQL Server
docker compose --profile sqlserver run --rm app-sqlserver
```

> Você também pode conectar no mesmo banco via **SSMS / Azure Data Studio / DBeaver** em `localhost,1433`, banco `gitvet.project`, usuário `sa` e a senha do seu `.env`.

### 3. PostgreSQL 17 + App CLI (opcional)
```powershell
docker compose --profile postgres up -d postgres
docker compose --profile postgres-app run --rm app-postgres
```

### 4. H2 standalone em container (zero banco externo)
```powershell
docker compose --profile h2 run --rm app-h2
```

### 5. Parar ou resetar os containers
```powershell
# Para os containers mantendo os dados nos volumes
docker compose down

# Para os containers e apaga os volumes (zera os bancos)
docker compose --profile postgres --profile h2 down -v
```

---

## Executar Sem Docker (Windows / PowerShell)

### Pré-requisitos
- **Java JDK 17+**
- **Apache Maven 3.9+** (ou IntelliJ IDEA / VS Code com extensão Java)

```powershell
# Testes unitarios (JUnit 5 + Mockito)
mvn test

# Perfil padrao H2 (sem instalar SGBD)
mvn spring-boot:run
```

Para apontar para um SQL Server local sem Docker, execute os scripts `01` → `03` no SSMS e rode:

```powershell
$env:SPRING_PROFILES_ACTIVE = "sqlserver"
$env:GITVET_SQLSERVER_URL = "jdbc:sqlserver://localhost:1433;databaseName=gitvet.project;encrypt=true;trustServerCertificate=true"
$env:GITVET_SQLSERVER_USER = "gitvet.project"
$env:GITVET_SQLSERVER_PASSWORD = "SUA_SENHA_AQUI"
mvn spring-boot:run
```

No perfil `sqlserver`, `spring.jpa.hibernate.ddl-auto=none` preserva integralmente `IDENTITY(1000,10)`, `CHAR(1)`, `DATETIME`, constraints `CHECK`, índice único filtrado e a trigger `tr_LogConsulta_Update` (a auditoria via aplicação é desativada automaticamente para não duplicar logs).

---

## Como Subir para o GitHub

Veja o passo a passo completo em [`docs/guia-github.md`](docs/guia-github.md).

---

## Autoria

- **Maria Luiza Roma França dos Santos (Malu Roma)** — Modelagem e implementação do banco de dados SQL Server  
  [LinkedIn](https://www.linkedin.com/in/maluroma) · `mlrfs.dev@gmail.com`
- **Julianna Matias Ribeiro Cabral** — Desenvolvimento Java e arquitetura em camadas

---

## Licença

Distribuído sob a licença [MIT](LICENSE).
