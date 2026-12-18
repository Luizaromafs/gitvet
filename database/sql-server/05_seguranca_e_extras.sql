-- ============================================================================
-- GitVet - Script 05 (Opcional): Seguranca [gitvet.project] e Trigger Extra
-- ATENCAO: Substitua o placeholder da senha antes de executar em seu ambiente.
-- ============================================================================

USE master;
GO

-- Exemplo de criacao de Login e User de aplicacao com menor privilegio
/*
IF SUSER_ID('gitvet.project') IS NULL
BEGIN
    CREATE LOGIN [gitvet.project] WITH PASSWORD = 'SUBSTITUA_POR_SENHA_FORTE_AQUI!';
END
GO

USE [gitvet.project];
GO

IF USER_ID('gitvet.project') IS NULL
BEGIN
    CREATE USER [gitvet.project] FOR LOGIN [gitvet.project];
END
GO

ALTER ROLE db_datareader ADD MEMBER [gitvet.project];
ALTER ROLE db_datawriter ADD MEMBER [gitvet.project];
GRANT EXECUTE ON dbo.sp_HistoricoAnimal TO [gitvet.project];
GRANT EXECUTE ON dbo.fn_IdadeAnimal TO [gitvet.project];
GO
*/

-- ----------------------------------------------------------------------------
-- Trigger opcional citada no historico: tr_ImpedirExclusaoTutorAtivo
-- OBSERVACAO: Mantenha comentada se quiser utilizar o comportamento padrao
-- ON DELETE CASCADE entre Tutor e Animal. Descomente apenas se desejar bloquear
-- exclusao de tutores que ainda possuem animais cadastrados.
-- ----------------------------------------------------------------------------
/*
USE [gitvet.project];
GO

CREATE OR ALTER TRIGGER dbo.tr_ImpedirExclusaoTutorAtivo
ON dbo.Tutor
INSTEAD OF DELETE
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (
        SELECT 1
        FROM deleted d
        INNER JOIN dbo.Animal a ON a.id_tutor = d.id_tutor
    )
    BEGIN
        RAISERROR('Nao e permitido excluir tutor com animais ativos vinculados.', 16, 1);
        ROLLBACK TRANSACTION;
        RETURN;
    END

    DELETE t
    FROM dbo.Tutor t
    INNER JOIN deleted d ON d.id_tutor = t.id_tutor;
END
GO
*/
