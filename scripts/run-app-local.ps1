$ErrorActionPreference = "Stop"

$env:AIXORA_STORE_BASE_URL = [Environment]::GetEnvironmentVariable("AIXORA_STORE_BASE_URL", "User")
$env:AIXORA_STORE_API_KEY = [Environment]::GetEnvironmentVariable("AIXORA_STORE_API_KEY", "User")
$env:SILICONFLOW_API_KEY = [Environment]::GetEnvironmentVariable("SILICONFLOW_API_KEY", "User")
$env:MODELSCOPE_API_KEY = [Environment]::GetEnvironmentVariable("MODELSCOPE_API_KEY", "User")
$env:EMBEDDING_BASE_URL = [Environment]::GetEnvironmentVariable("EMBEDDING_BASE_URL", "User")
$env:EMBEDDING_MODEL = [Environment]::GetEnvironmentVariable("EMBEDDING_MODEL", "User")

if (-not $env:AIXORA_STORE_BASE_URL) {
    $env:AIXORA_STORE_BASE_URL = "http://localhost:65293/v1"
}
if (-not $env:EMBEDDING_BASE_URL) {
    $env:EMBEDDING_BASE_URL = "https://api-inference.modelscope.cn"
}
if (-not $env:EMBEDDING_MODEL) {
    $env:EMBEDDING_MODEL = "Qwen/Qwen3-Embedding-8B"
}
if (-not $env:AIXORA_STORE_API_KEY) {
    throw "AIXORA_STORE_API_KEY is not set in user environment."
}
if (-not $env:MODELSCOPE_API_KEY -and -not $env:SILICONFLOW_API_KEY) {
    throw "MODELSCOPE_API_KEY or SILICONFLOW_API_KEY is not set in user environment."
}

.\mvnw.cmd spring-boot:run
