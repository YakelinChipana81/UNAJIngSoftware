# Levanta todos los microservicios en orden, cada uno en su propia ventana.
# Antes: PostgreSQL y MySQL encendidos, bases creadas (bd/crear_bases.sql)
#        y la carpeta config-data subida a GitHub (rama main).
# Uso: powershell -ExecutionPolicy Bypass -File .\iniciar-todo.ps1
$raiz = $PSScriptRoot

function Start-Servicio($nombre) {
    Write-Host "Levantando $nombre ..." -ForegroundColor Cyan
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='$nombre'; Set-Location '$raiz\$nombre'; .\mvnw.cmd spring-boot:run"
}

function Wait-Puerto($puerto) {
    for ($i = 0; $i -lt 90; $i++) {
        if (Test-NetConnection localhost -Port $puerto -InformationLevel Quiet -WarningAction SilentlyContinue) { return }
        Start-Sleep 2
    }
}

Start-Servicio "ms-config-server";   Wait-Puerto 7070
Start-Servicio "ms-eureka-server";   Wait-Puerto 8761
foreach ($s in "ms-catalogo-service", "ms-cliente-proveedor-service", "ms-caja-service",
               "ms-inventario-service", "ms-compras-service", "ms-ventas-service") {
    Start-Servicio $s
    Start-Sleep 5
}
Start-Servicio "ms-gateway-server";  Wait-Puerto 8080
Write-Host "Listo. Eureka: http://localhost:8761  -  Gateway: http://localhost:8080" -ForegroundColor Green
Write-Host "Espere ~30 s a que todos aparezcan en Eureka y luego:  cd ms-frontend ; ng serve -o" -ForegroundColor Green
