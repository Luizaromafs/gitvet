-- ============================================================================
-- GitVet - Script 04: Consultas SQL, Agregacoes e Validacoes
-- Execute apos os scripts 01, 02 e 03
-- ============================================================================

USE [gitvet.project];
GO

-- 1. Consulta complexa com aliases e multiplos JOINs
SELECT
    c.id_consulta,
    c.data_consulta,
    t.nome AS tutor,
    a.nome AS animal,
    a.especie,
    dbo.fn_IdadeAnimal(a.data_nascimento) AS idade_anos,
    v.nome AS veterinario,
    v.especialidade,
    s.descricao AS servico,
    s.valor AS valor_servico,
    c.valor_total
FROM dbo.Consulta c
INNER JOIN dbo.Animal a           ON a.id_animal = c.id_animal
INNER JOIN dbo.Tutor t            ON t.id_tutor = a.id_tutor
INNER JOIN dbo.Veterinario v      ON v.id_veterinario = c.id_veterinario
LEFT JOIN dbo.Consulta_Servico cs ON cs.id_consulta = c.id_consulta
LEFT JOIN dbo.Servico s           ON s.id_servico = cs.id_servico
ORDER BY c.data_consulta DESC, c.id_consulta;
GO

-- 2. Funcoes de agregacao: COUNT, SUM, AVG, MAX, MIN
SELECT COUNT(*) AS total_animais FROM dbo.Animal;

SELECT
    COUNT(*)                     AS total_consultas,
    SUM(valor_total)             AS faturamento_total,
    AVG(valor_total)             AS media_consultas,
    MAX(valor_total)             AS maior_consulta,
    MIN(valor_total)             AS menor_consulta
FROM dbo.Consulta;
GO

-- 3. Teste da Stored Procedure sp_HistoricoAnimal (ID inicial do Animal = 1000)
EXEC dbo.sp_HistoricoAnimal @id_animal = 1000;
GO

-- 4. Teste da Trigger tr_LogConsulta_Update
UPDATE dbo.Consulta
SET observacoes = ISNULL(observacoes, '') + ' [Revisado]'
WHERE id_consulta = 1;

SELECT * FROM dbo.LogConsulta ORDER BY data_log DESC;
GO

-- 5. Validacao segura de restricao CHECK (peso <= 0 deve falhar)
BEGIN TRY
    INSERT INTO dbo.Animal (nome, especie, sexo, peso, id_tutor)
    VALUES ('TesteCheck', 'Cao', 'M', -3.00, 1);
END TRY
BEGIN CATCH
    PRINT 'CHECK validado com sucesso: ' + ERROR_MESSAGE();
END CATCH
GO
