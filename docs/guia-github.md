# Como subir o GitVet para o GitHub (PowerShell)

1. Crie um repositório vazio no GitHub chamado `gitvet` (sem marcar README/LICENSE, pois o projeto já inclui ambos).
2. Abra o PowerShell dentro da pasta `gitvet/` e execute um comando por linha:

```powershell
git init
git add .
git status
git commit -m "feat: estrutura inicial do GitVet (Spring Boot CLI + SQL Server + Docker)"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/gitvet.git
git push -u origin main
```

3. Antes do `git commit`, confira no `git status`:
   - Devem entrar: `Dockerfile`, `compose.yaml`, `.dockerignore`, `.gitattributes`, `.env.example`, `.gitignore`, `LICENSE`, `docker/sqlserver/init-db.sh`, `database/`, `docs/` e `src/`.
   - **Não** devem aparecer: `.env`, `data/` ou `target/` — o `.gitignore` já bloqueia esses arquivos.
