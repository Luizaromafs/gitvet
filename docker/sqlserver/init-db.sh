#!/bin/sh
set -eu

SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
HOST="${SQLSERVER_HOST:-sqlserver}"
PORT="${SQLSERVER_PORT:-1433}"

if [ -z "${MSSQL_SA_PASSWORD:-}" ]; then
  echo "[gitvet-init] ERRO: MSSQL_SA_PASSWORD nao definida. Copie .env.example para .env e defina uma senha forte." >&2
  exit 1
fi

echo "[gitvet-init] Aguardando SQL Server em ${HOST}:${PORT}..."
i=1
while [ "$i" -le 60 ]; do
  if "$SQLCMD" -C -S "${HOST},${PORT}" -U sa -P "$MSSQL_SA_PASSWORD" -Q "SELECT 1" -b -o /dev/null 2>/dev/null; then
    echo "[gitvet-init] SQL Server pronto."
    break
  fi
  if [ "$i" -eq 60 ]; then
    echo "[gitvet-init] ERRO: tempo esgotado aguardando o SQL Server." >&2
    exit 1
  fi
  i=$((i + 1))
  sleep 2
done

EXISTS=$("$SQLCMD" -C -S "${HOST},${PORT}" -U sa -P "$MSSQL_SA_PASSWORD" -h -1 -W -Q "SET NOCOUNT ON; IF DB_ID('gitvet.project') IS NOT NULL AND OBJECT_ID('[gitvet.project].dbo.Tutor', 'U') IS NOT NULL SELECT 1 ELSE SELECT 0" | tr -d '[:space:]')

if [ "$EXISTS" = "1" ]; then
  echo "[gitvet-init] Banco [gitvet.project] ja inicializado. Nenhum script sera reexecutado."
  exit 0
fi

echo "[gitvet-init] Executando 01_ddl_criar_banco_e_tabelas.sql..."
"$SQLCMD" -C -I -b -S "${HOST},${PORT}" -U sa -P "$MSSQL_SA_PASSWORD" -i /scripts/01_ddl_criar_banco_e_tabelas.sql

echo "[gitvet-init] Executando 02_dml_dados_iniciais.sql..."
"$SQLCMD" -C -I -b -S "${HOST},${PORT}" -U sa -P "$MSSQL_SA_PASSWORD" -i /scripts/02_dml_dados_iniciais.sql

echo "[gitvet-init] Executando 03_automacoes_e_indice.sql..."
"$SQLCMD" -C -I -b -S "${HOST},${PORT}" -U sa -P "$MSSQL_SA_PASSWORD" -i /scripts/03_automacoes_e_indice.sql

echo "[gitvet-init] Inicializacao do banco [gitvet.project] concluida com sucesso."
