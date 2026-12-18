-- ============================================================================
-- GitVet - Script 03: Automacoes e Desempenho (T-SQL)
-- Contem: Indice IDX_Consulta_Data, Function fn_IdadeAnimal,
--         Stored Procedure sp_HistoricoAnimal e Trigger tr_LogConsulta_Update
-- Execute apos 01_ddl_criar_banco_e_tabelas.sql
-- ============================================================================

USE [gitvet.project];
GO

-- 1. Indice para otimizar consultas por data_consulta
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'IDX_Consulta_Data' AND object_id = OBJECT_ID('dbo.Consulta')
)
BEGIN
    CREATE NONCLUSTERED INDEX IDX_Consulta_Data
        ON dbo.Consulta (data_consulta);
END
GO

-- 2. Function: calcula dinamicamente a idade em anos usando DATEDIFF
CREATE OR ALTER FUNCTION dbo.fn_IdadeAnimal (@data_nascimento DATE)
RETURNS INT
AS
BEGIN
    IF @data_nascimento IS NULL OR @data_nascimento > CAST(GETDATE() AS DATE)
        RETURN NULL;

    DECLARE @idade INT = DATEDIFF(YEAR, @data_nascimento, GETDATE());

    IF (MONTH(@data_nascimento) > MONTH(GETDATE()))
       OR (MONTH(@data_nascimento) = MONTH(GETDATE()) AND DAY(@data_nascimento) > DAY(GETDATE()))
    BEGIN
        SET @idade = @idade - 1;
    END

    RETURN @idade;
END
GO

-- 3. Stored Procedure: historico completo de atendimentos de um animal
CREATE OR ALTER PROCEDURE dbo.sp_HistoricoAnimal
    @id_animal INT
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        a.id_animal,
        a.nome AS animal,
        dbo.fn_IdadeAnimal(a.data_nascimento) AS idade_anos,
        t.nome AS tutor,
        c.id_consulta,
        c.data_consulta,
        v.nome AS veterinario,
        v.crmv,
        STRING_AGG(s.descricao, ', ') AS servicos,
        c.valor_total,
        c.observacoes
    FROM dbo.Consulta c
    INNER JOIN dbo.Animal a      ON a.id_animal = c.id_animal
    INNER JOIN dbo.Tutor t       ON t.id_tutor = a.id_tutor
    INNER JOIN dbo.Veterinario v ON v.id_veterinario = c.id_veterinario
    LEFT JOIN dbo.Consulta_Servico cs ON cs.id_consulta = c.id_consulta
    LEFT JOIN dbo.Servico s      ON s.id_servico = cs.id_servico
    WHERE a.id_animal = @id_animal
    GROUP BY
        a.id_animal, a.nome, a.data_nascimento, t.nome,
        c.id_consulta, c.data_consulta, v.nome, v.crmv,
        c.valor_total, c.observacoes
    ORDER BY c.data_consulta DESC;
END
GO

-- 4. Trigger: registra log automatico em LogConsulta apos UPDATE na tabela Consulta
-- Suporta atualizacoes de uma ou varias linhas simultaneamente (set-based).
CREATE OR ALTER TRIGGER dbo.tr_LogConsulta_Update
ON dbo.Consulta
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.LogConsulta (data_log, descricao)
    SELECT
        GETDATE(),
        LEFT(
            'Consulta ID ' + CAST(i.id_consulta AS VARCHAR(12))
            + ' atualizada. Valor: R$ '
            + ISNULL(CONVERT(VARCHAR(20), d.valor_total), '0.00')
            + ' -> R$ '
            + ISNULL(CONVERT(VARCHAR(20), i.valor_total), '0.00'),
            255
        )
    FROM inserted i
    INNER JOIN deleted d ON d.id_consulta = i.id_consulta;
END
GO
