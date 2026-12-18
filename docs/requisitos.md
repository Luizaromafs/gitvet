# Requisitos e Regras de Negócio — GitVet

## Requisitos Funcionais
- **RF01** — Cadastrar tutores.
- **RF02** — Consultar tutores cadastrados.
- **RF03** — Atualizar dados dos tutores.
- **RF04** — Excluir tutores.
- **RF05** — Cadastrar animais vinculados a um tutor.
- **RF06** — Consultar animais cadastrados.
- **RF07** — Atualizar informações dos animais.
- **RF08** — Excluir animais.
- **RF09** — Cadastrar veterinários.
- **RF10** — Agendar consultas.
- **RF11** — Registrar observações médicas.
- **RF12** — Registrar serviços realizados durante os atendimentos.
- **RF13** — Consultar histórico de consultas.
- **RF14** — Gerar relatórios de informações da clínica.

## Relacionamentos do Domínio
- **Tutor (1) — (N) Animal** (`ON DELETE CASCADE`)
- **Animal (1) — (N) Consulta** (`ON DELETE CASCADE`)
- **Veterinario (1) — (N) Consulta**
- **Consulta (N) — (N) Servico** (resolvido por `Consulta_Servico`)
- **LogConsulta** (auditoria automática de alterações na tabela `Consulta`)

## Regras de Integridade Aplicadas
- Chaves primárias em todas as tabelas e chaves estrangeiras para manter integridade referencial.
- `Animal.id_animal` inicia em `1000` com incremento de `10` no SQL Server.
- `UNIQUE` em `Tutor.cpf` e `Veterinario.crmv` (e índice único filtrado em `Tutor.email`).
- `CHECK` em `Animal.sexo` (`'M'` / `'F'`), `Animal.peso` (`> 0`), `Consulta.valor_total` (`>= 0`) e `Servico.valor` (`>= 0`).
- `DEFAULT` em `Consulta.valor_total` (`0.00`), `Consulta.data_consulta` (`GETDATE()`) e `LogConsulta.data_log` (`GETDATE()`).
