# Archivo: run-with-env.ps1
# Uso:     .\run-with-env.ps1

$envFile = ".env.local"

if (-Not (Test-Path $envFile)) {
    Write-Host "ERROR: No se encontró el archivo $envFile"
    exit 1
}

Write-Host "Cargando variables desde $envFile ..."

Get-Content $envFile | ForEach-Object {
    if ($_ -match "^\s*([^=]+?)\s*=\s*(.*)$") {
        $name = $matches[1]
        $value = $matches[2]

        # Asignar variable de entorno (forma compatible con Windows)
        [System.Environment]::SetEnvironmentVariable($name, $value, "Process")

        Write-Host "Variable cargada: $name"
    }
}

Write-Host "Iniciando aplicación con mvn spring-boot:run ..."
mvn spring-boot:run