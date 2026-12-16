# Crea el proyecto Angular (Guia 4) y copia el codigo de la app.
# Requisitos: Node.js 22.12+ y Angular CLI 22  ->  npm install -g @angular/cli@22
# Uso (desde la carpeta UNAJIngSoftware):  powershell -ExecutionPolicy Bypass -File .\frontend-src\crear-frontend.ps1
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz
if (-not (Test-Path "$raiz\ms-frontend")) {
    ng new ms-frontend --style=css --routing --ssr=false --skip-git --defaults
    Set-Location "$raiz\ms-frontend"
    ng generate environments
    Set-Location $raiz
}
Copy-Item -Recurse -Force "$PSScriptRoot\src\*" "$raiz\ms-frontend\src\"
Write-Host "Listo. Ejecute:  cd ms-frontend ; ng serve -o" -ForegroundColor Green
