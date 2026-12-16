# Levanta la app Hotel Titicaca completa, cada servicio en su ventana.
# Antes: PostgreSQL y MySQL encendidos y config-data subido a GitHub.
# Uso (desde UNAJIngSoftware): powershell -ExecutionPolicy Bypass -File .\hotel\iniciar-hotel.ps1
$hotel = $PSScriptRoot
$raiz = Split-Path -Parent $hotel

function Test-Puerto($p) { [bool](Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue) }
function Wait-Puerto($p) { for ($i = 0; $i -lt 90; $i++) { if (Test-Puerto $p) { return }; Start-Sleep 2 } }

function Start-Servicio($carpeta, $nombre, $puerto) {
    if (Test-Puerto $puerto) { Write-Host "$nombre ya esta corriendo ($puerto)" -ForegroundColor DarkGray; return }
    Write-Host "Levantando $nombre ($puerto)..." -ForegroundColor Cyan
    $dir = Join-Path $carpeta $nombre
    $jar = Get-ChildItem "$dir\target\*.jar" -ErrorAction SilentlyContinue | Where-Object Name -notmatch 'original' | Select-Object -First 1
    $cmd = if ($jar) { "java -jar '$($jar.FullName)'" } else { ".\mvnw.cmd spring-boot:run" }
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='$nombre'; Set-Location '$dir'; $cmd"
}

Start-Servicio $raiz "ms-config-server" 7070;  Wait-Puerto 7070
Start-Servicio $raiz "ms-eureka-server" 8761;  Wait-Puerto 8761
$servicios = [ordered]@{ "ms-habitacion-service" = 8091; "ms-huesped-service" = 8092; "ms-reserva-service" = 8093;
                         "ms-consumo-service" = 8094; "ms-pago-service" = 8095;
                         "ms-inventario-hotel-service" = 8097 }
foreach ($s in $servicios.Keys) { Start-Servicio $hotel $s $servicios[$s] }
foreach ($s in $servicios.Keys) { Wait-Puerto $servicios[$s] }
Start-Servicio $raiz "ms-gateway-server" 8080; Wait-Puerto 8080

if (-not (Test-Puerto 4200)) {
    $front = Join-Path $hotel "hotel-frontend"
    $instalar = if (Test-Path "$front\node_modules") { "" } else { "npm install; " }
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='hotel-frontend'; Set-Location '$front'; ${instalar}ng serve -o"
}
Write-Host "Listo. Espere ~30 s a que todo aparezca en Eureka (http://localhost:8761)." -ForegroundColor Green
Write-Host "App: http://localhost:4200" -ForegroundColor Green
