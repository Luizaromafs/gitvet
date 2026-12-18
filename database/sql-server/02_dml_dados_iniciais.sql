-- ============================================================================
-- GitVet - Script 02: DML - Alimentacao das Tabelas (dados ficticios de teste)
-- Minimo de 3 registros por tabela conforme especificacao academica.
-- Execute apos 01_ddl_criar_banco_e_tabelas.sql
-- ============================================================================

USE [gitvet.project];
GO

-- Tutores (4 registros)
INSERT INTO dbo.Tutor (nome, cpf, telefone, email) VALUES
('Ana Clara Mendes',    '111.222.333-44', '(81) 99100-1001', 'ana.mendes@exemplo.com'),
('Lucas Oliveira',      '222.333.444-55', '(81) 99200-2002', 'lucas.oliveira@exemplo.com'),
('Camila Ferreira',     '333.444.555-66', '(81) 99300-3003', 'camila.ferreira@exemplo.com'),
('Rafael Albuquerque',  '444.555.666-77', '(81) 99400-4004', 'rafael.albuquerque@exemplo.com');
GO

-- Animais (4 registros — IDs gerados como 1000, 1010, 1020, 1030)
INSERT INTO dbo.Animal (nome, especie, raca, sexo, data_nascimento, peso, id_tutor)
SELECT 'Thor', 'Cao', 'Golden Retriever', 'M', '2022-04-15', 29.50, id_tutor FROM dbo.Tutor WHERE cpf = '111.222.333-44'
UNION ALL
SELECT 'Luna', 'Gato', 'Siames', 'F', '2023-08-10', 4.20, id_tutor FROM dbo.Tutor WHERE cpf = '222.333.444-55'
UNION ALL
SELECT 'Pipoca', 'Cao', 'SRD', 'F', '2021-01-20', 11.80, id_tutor FROM dbo.Tutor WHERE cpf = '333.444.555-66'
UNION ALL
SELECT 'Fred', 'Gato', 'Persa', 'M', '2020-11-05', 5.10, id_tutor FROM dbo.Tutor WHERE cpf = '444.555.666-77';
GO

-- Veterinarios (3 registros)
INSERT INTO dbo.Veterinario (nome, crmv, especialidade) VALUES
('Dra. Beatriz Silva',  'CRMV-PE 1024', 'Clinica Geral'),
('Dr. Rafael Costa',    'CRMV-PE 2048', 'Dermatologia'),
('Dra. Fernanda Lima',  'CRMV-PE 3072', 'Cirurgia');
GO

-- Servicos (4 registros)
INSERT INTO dbo.Servico (descricao, valor) VALUES
('Consulta Clinica', 120.00),
('Vacina V10',        95.00),
('Exame de Sangue',  150.00),
('Limpeza Dentaria', 220.00);
GO

-- Consultas (4 registros)
DECLARE @idThor INT = (SELECT id_animal FROM dbo.Animal WHERE nome = 'Thor');
DECLARE @idLuna INT = (SELECT id_animal FROM dbo.Animal WHERE nome = 'Luna');
DECLARE @idPipoca INT = (SELECT id_animal FROM dbo.Animal WHERE nome = 'Pipoca');
DECLARE @idFred INT = (SELECT id_animal FROM dbo.Animal WHERE nome = 'Fred');

DECLARE @vBeatriz INT = (SELECT id_veterinario FROM dbo.Veterinario WHERE crmv = 'CRMV-PE 1024');
DECLARE @vRafael  INT = (SELECT id_veterinario FROM dbo.Veterinario WHERE crmv = 'CRMV-PE 2048');
DECLARE @vFernanda INT = (SELECT id_veterinario FROM dbo.Veterinario WHERE crmv = 'CRMV-PE 3072');

INSERT INTO dbo.Consulta (data_consulta, observacoes, valor_total, id_animal, id_veterinario) VALUES
('2026-06-10 09:30:00', 'Check-up anual e reforco vacinal.',     215.00, @idThor,   @vBeatriz),
('2026-06-12 14:00:00', 'Avaliacao dermatologica leve.',         270.00, @idLuna,   @vRafael),
('2026-06-15 16:15:00', 'Retorno clinico apos exames.',          120.00, @idPipoca, @vFernanda),
('2026-06-17 10:00:00', 'Profilaxia odontologica preventiva.',   340.00, @idFred,   @vFernanda);

-- Relacionamento N:N Consulta_Servico (usando IDs inseridos acima)
DECLARE @c1 INT = (SELECT id_consulta FROM dbo.Consulta WHERE id_animal = @idThor   AND data_consulta = '2026-06-10 09:30:00');
DECLARE @c2 INT = (SELECT id_consulta FROM dbo.Consulta WHERE id_animal = @idLuna   AND data_consulta = '2026-06-12 14:00:00');
DECLARE @c3 INT = (SELECT id_consulta FROM dbo.Consulta WHERE id_animal = @idPipoca AND data_consulta = '2026-06-15 16:15:00');
DECLARE @c4 INT = (SELECT id_consulta FROM dbo.Consulta WHERE id_animal = @idFred   AND data_consulta = '2026-06-17 10:00:00');

DECLARE @sConsulta INT = (SELECT id_servico FROM dbo.Servico WHERE descricao = 'Consulta Clinica');
DECLARE @sVacina   INT = (SELECT id_servico FROM dbo.Servico WHERE descricao = 'Vacina V10');
DECLARE @sExame    INT = (SELECT id_servico FROM dbo.Servico WHERE descricao = 'Exame de Sangue');
DECLARE @sDental   INT = (SELECT id_servico FROM dbo.Servico WHERE descricao = 'Limpeza Dentaria');

INSERT INTO dbo.Consulta_Servico (id_consulta, id_servico) VALUES
(@c1, @sConsulta),
(@c1, @sVacina),
(@c2, @sConsulta),
(@c2, @sExame),
(@c3, @sConsulta),
(@c4, @sConsulta),
(@c4, @sDental);

-- Logs iniciais (3 registros)
INSERT INTO dbo.LogConsulta (data_log, descricao) VALUES
(GETDATE(), 'Carga inicial: consulta ID ' + CAST(@c1 AS VARCHAR(10)) + ' cadastrada.'),
(GETDATE(), 'Carga inicial: consulta ID ' + CAST(@c2 AS VARCHAR(10)) + ' cadastrada.'),
(GETDATE(), 'Carga inicial: consulta ID ' + CAST(@c3 AS VARCHAR(10)) + ' cadastrada.');
GO
