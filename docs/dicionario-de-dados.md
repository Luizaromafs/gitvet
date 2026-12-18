# Dicionário de Dados — GitVet

## Tabela: `Tutor`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_tutor` | `INT` | 4 bytes | Sim | Não | Não | Identificador único do tutor (`IDENTITY(1,1)`) |
| `nome` | `VARCHAR` | 100 | Não | Não | Não | Nome completo do tutor |
| `cpf` | `VARCHAR` | 14 | Não | Não | Não | CPF do tutor (`UNIQUE`) |
| `telefone` | `VARCHAR` | 20 | Não | Não | Sim | Telefone de contato |
| `email` | `VARCHAR` | 100 | Não | Não | Sim | E-mail do tutor (único quando informado via índice filtrado) |

## Tabela: `Animal`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_animal` | `INT` | 4 bytes | Sim | Não | Não | Identificador único (`IDENTITY(1000,10)`) |
| `nome` | `VARCHAR` | 50 | Não | Não | Não | Nome do animal |
| `especie` | `VARCHAR` | 30 | Não | Não | Não | Espécie do animal |
| `raca` | `VARCHAR` | 50 | Não | Não | Sim | Raça do animal |
| `sexo` | `CHAR` | 1 | Não | Não | Não | Sexo do animal (`CHECK IN ('M', 'F')`) |
| `data_nascimento` | `DATE` | 8 bytes | Não | Não | Sim | Data de nascimento |
| `peso` | `DECIMAL` | 6,2 | Não | Não | Sim | Peso em kg (`CHECK > 0`, quando informado) |
| `id_tutor` | `INT` | 4 bytes | Não | Sim | Não | FK para `Tutor(id_tutor)` com `ON DELETE CASCADE` |

## Tabela: `Veterinario`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_veterinario` | `INT` | 4 bytes | Sim | Não | Não | Identificador do veterinário |
| `nome` | `VARCHAR` | 100 | Não | Não | Não | Nome do veterinário |
| `crmv` | `VARCHAR` | 20 | Não | Não | Não | Registro profissional (`UNIQUE`) |
| `especialidade` | `VARCHAR` | 100 | Não | Não | Sim | Área de especialização |

## Tabela: `Consulta`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_consulta` | `INT` | 4 bytes | Sim | Não | Não | Identificador da consulta |
| `data_consulta` | `DATETIME` | 8 bytes | Não | Não | Não | Data e hora (`DEFAULT GETDATE()`, índice `IDX_Consulta_Data`) |
| `observacoes` | `VARCHAR` | 500 | Não | Não | Sim | Observações médicas |
| `valor_total` | `DECIMAL` | 10,2 | Não | Não | Sim | Valor total (`DEFAULT 0.00`, `CHECK >= 0`) |
| `id_animal` | `INT` | 4 bytes | Não | Sim | Não | FK para `Animal(id_animal)` com `ON DELETE CASCADE` |
| `id_veterinario` | `INT` | 4 bytes | Não | Sim | Não | FK para `Veterinario(id_veterinario)` |

## Tabela: `Servico`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_servico` | `INT` | 4 bytes | Sim | Não | Não | Identificador do serviço |
| `descricao` | `VARCHAR` | 100 | Não | Não | Não | Nome do serviço prestado |
| `valor` | `DECIMAL` | 10,2 | Não | Não | Não | Valor do serviço (`CHECK >= 0`) |

## Tabela: `Consulta_Servico`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_consulta` | `INT` | 4 bytes | Sim | Sim | Não | FK para `Consulta(id_consulta)` com `ON DELETE CASCADE` |
| `id_servico` | `INT` | 4 bytes | Sim | Sim | Não | FK para `Servico(id_servico)` |

## Tabela: `LogConsulta`
| Campo | Tipo | Tamanho | PK | FK | Nulo | Restrições / Descrição |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| `id_log` | `INT` | 4 bytes | Sim | Não | Não | Identificador do log |
| `data_log` | `DATETIME` | 8 bytes | Não | Não | Não | Data e hora do registro (`DEFAULT GETDATE()`) |
| `descricao` | `VARCHAR` | 255 | Não | Não | Sim | Descrição da alteração realizada |
