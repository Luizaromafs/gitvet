-- ============================================================================
-- GitVet - Sistema de Gestao de Clinica Veterinaria
-- Script 01: DDL - Criacao do Banco [gitvet.project] e Tabelas
-- SGBD: Microsoft SQL Server
-- Equipe: Maria Luiza Roma Franca dos Santos & Julianna Matias Ribeiro Cabral
-- ============================================================================

IF DB_ID('gitvet.project') IS NULL
BEGIN
    CREATE DATABASE [gitvet.project];
END
GO

USE [gitvet.project];
GO

-- Remove tabelas na ordem inversa de dependencia (apenas para recriacao limpa em ambiente de estudo)
IF OBJECT_ID('dbo.Consulta_Servico', 'U') IS NOT NULL DROP TABLE dbo.Consulta_Servico;
IF OBJECT_ID('dbo.LogConsulta', 'U') IS NOT NULL DROP TABLE dbo.LogConsulta;
IF OBJECT_ID('dbo.Consulta', 'U') IS NOT NULL DROP TABLE dbo.Consulta;
IF OBJECT_ID('dbo.Servico', 'U') IS NOT NULL DROP TABLE dbo.Servico;
IF OBJECT_ID('dbo.Animal', 'U') IS NOT NULL DROP TABLE dbo.Animal;
IF OBJECT_ID('dbo.Veterinario', 'U') IS NOT NULL DROP TABLE dbo.Veterinario;
IF OBJECT_ID('dbo.Tutor', 'U') IS NOT NULL DROP TABLE dbo.Tutor;
GO

-- 1. Tutor
CREATE TABLE dbo.Tutor (
    id_tutor INT IDENTITY(1, 1) NOT NULL,
    nome     VARCHAR(100) NOT NULL,
    cpf      VARCHAR(14)  NOT NULL,
    telefone VARCHAR(20)  NULL,
    email    VARCHAR(100) NULL,
    CONSTRAINT PK_Tutor PRIMARY KEY (id_tutor),
    CONSTRAINT UQ_Tutor_CPF UNIQUE (cpf)
);
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

-- Indice unico filtrado: garante e-mail unico quando preenchido, permitindo multiplos NULL
CREATE UNIQUE NONCLUSTERED INDEX UQ_Tutor_Email
    ON dbo.Tutor (email)
    WHERE email IS NOT NULL;
GO

-- 2. Animal (ID inicial 1000, incremento de 10; ON DELETE CASCADE com Tutor)
CREATE TABLE dbo.Animal (
    id_animal       INT IDENTITY(1000, 10) NOT NULL,
    nome            VARCHAR(50)  NOT NULL,
    especie         VARCHAR(30)  NOT NULL,
    raca            VARCHAR(50)  NULL,
    sexo            CHAR(1)      NOT NULL,
    data_nascimento DATE         NULL,
    peso            DECIMAL(6,2) NULL,
    id_tutor        INT          NOT NULL,
    CONSTRAINT PK_Animal PRIMARY KEY (id_animal),
    CONSTRAINT CK_Animal_Sexo CHECK (sexo IN ('M', 'F')),
    CONSTRAINT CK_Animal_Peso CHECK (peso IS NULL OR peso > 0),
    CONSTRAINT FK_Animal_Tutor FOREIGN KEY (id_tutor)
        REFERENCES dbo.Tutor (id_tutor)
        ON DELETE CASCADE
);
GO

-- 3. Veterinario
CREATE TABLE dbo.Veterinario (
    id_veterinario INT IDENTITY(1, 1) NOT NULL,
    nome           VARCHAR(100) NOT NULL,
    crmv           VARCHAR(20)  NOT NULL,
    especialidade  VARCHAR(100) NULL,
    CONSTRAINT PK_Veterinario PRIMARY KEY (id_veterinario),
    CONSTRAINT UQ_Veterinario_CRMV UNIQUE (crmv)
);
GO

-- 4. Consulta
CREATE TABLE dbo.Consulta (
    id_consulta    INT IDENTITY(1, 1) NOT NULL,
    data_consulta  DATETIME      NOT NULL CONSTRAINT DF_Consulta_Data DEFAULT GETDATE(),
    observacoes    VARCHAR(500)  NULL,
    valor_total    DECIMAL(10,2) NULL CONSTRAINT DF_Consulta_ValorTotal DEFAULT 0.00,
    id_animal      INT           NOT NULL,
    id_veterinario INT           NOT NULL,
    CONSTRAINT PK_Consulta PRIMARY KEY (id_consulta),
    CONSTRAINT CK_Consulta_ValorTotal CHECK (valor_total IS NULL OR valor_total >= 0),
    CONSTRAINT FK_Consulta_Animal FOREIGN KEY (id_animal)
        REFERENCES dbo.Animal (id_animal)
        ON DELETE CASCADE,
    CONSTRAINT FK_Consulta_Veterinario FOREIGN KEY (id_veterinario)
        REFERENCES dbo.Veterinario (id_veterinario)
);
GO

-- 5. Servico
CREATE TABLE dbo.Servico (
    id_servico INT IDENTITY(1, 1) NOT NULL,
    descricao  VARCHAR(100)  NOT NULL,
    valor      DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_Servico PRIMARY KEY (id_servico),
    CONSTRAINT CK_Servico_Valor CHECK (valor >= 0)
);
GO

-- 6. Consulta_Servico (Tabela associativa N:N entre Consulta e Servico)
CREATE TABLE dbo.Consulta_Servico (
    id_consulta INT NOT NULL,
    id_servico  INT NOT NULL,
    CONSTRAINT PK_Consulta_Servico PRIMARY KEY (id_consulta, id_servico),
    CONSTRAINT FK_CS_Consulta FOREIGN KEY (id_consulta)
        REFERENCES dbo.Consulta (id_consulta)
        ON DELETE CASCADE,
    CONSTRAINT FK_CS_Servico FOREIGN KEY (id_servico)
        REFERENCES dbo.Servico (id_servico)
);
GO

-- 7. LogConsulta (Auditoria de alteracoes na tabela Consulta)
CREATE TABLE dbo.LogConsulta (
    id_log    INT IDENTITY(1, 1) NOT NULL,
    data_log  DATETIME     NOT NULL CONSTRAINT DF_LogConsulta_Data DEFAULT GETDATE(),
    descricao VARCHAR(255) NULL,
    CONSTRAINT PK_LogConsulta PRIMARY KEY (id_log)
);
GO
