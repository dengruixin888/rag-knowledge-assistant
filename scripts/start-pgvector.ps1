$ErrorActionPreference = "Stop"

Write-Host "Starting PostgreSQL + pgvector with Docker Compose..."
docker compose up -d postgres

Write-Host "Waiting for PostgreSQL health check..."
$deadline = (Get-Date).AddSeconds(90)
do {
    $status = docker inspect --format "{{.State.Health.Status}}" rag-knowledge-assistant-pgvector 2>$null
    if ($status -eq "healthy") {
        Write-Host "PostgreSQL + pgvector is ready on localhost:5432"
        exit 0
    }
    Start-Sleep -Seconds 3
} while ((Get-Date) -lt $deadline)

throw "PostgreSQL container did not become healthy in time. Run 'docker logs rag-knowledge-assistant-pgvector' for details."
