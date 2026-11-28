<#
  Copia la base local de SIG-SAMA (PostgreSQL + PostGIS) a Supabase.

  Uso (PowerShell, desde la carpeta del back-end):
    .\scripts\migrar-a-supabase.ps1 -SupabaseHost aws-0-sa-east-1.pooler.supabase.com -SupabaseUser postgres.abcdefghijkl

  Datos de Supabase: Project > Connect > "Session pooler" (funciona con IPv4).
  Ejecutarlo ANTES de desplegar el back-end en Render (la base de Supabase debe
  estar vacía; si Hibernate ya creó tablas, el script se detiene).

  Opcional: -LimpiarVertices borra de puntos_ruta los vértices antiguos del
  recorrido (sin nombre o "Vértice GPS N"); la forma de cada ruta sigue en ruta.ruta_linea.
#>
param(
  [Parameter(Mandatory = $true)][string]$SupabaseHost,
  [Parameter(Mandatory = $true)][string]$SupabaseUser,
  [int]$SupabasePort = 5432,
  [string]$SupabaseDb = 'postgres',
  # Supabase exige SSL; 'disable' solo para probar contra un PostgreSQL local.
  [string]$SslMode = 'require',
  [string]$LocalHost = 'localhost',
  [int]$LocalPort = 5432,
  [string]$LocalUser = 'postgres',
  [string]$LocalDb = 'BD1',
  [switch]$LimpiarVertices
)

$ErrorActionPreference = 'Stop'

function Leer-Clave([string]$mensaje) {
  $segura = Read-Host -AsSecureString $mensaje
  $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura)
  try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
  finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}

function Invocar-Psql([string]$clave, [string[]]$argumentos) {
  $env:PGPASSWORD = $clave
  $env:PGSSLMODE = $SslMode
  try {
    $salida = & psql -h $SupabaseHost -p $SupabasePort -U $SupabaseUser -d $SupabaseDb -v ON_ERROR_STOP=1 @argumentos
    if ($LASTEXITCODE -ne 0) { throw "psql terminó con código $LASTEXITCODE" }
    return $salida
  } finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:PGSSLMODE -ErrorAction SilentlyContinue
  }
}

foreach ($herramienta in 'pg_dump', 'psql') {
  if (-not (Get-Command $herramienta -ErrorAction SilentlyContinue)) {
    throw "No se encontró $herramienta. Agregue la carpeta bin de PostgreSQL al PATH."
  }
}

# Si existen SIG_CLAVE_LOCAL / SIG_CLAVE_SUPABASE (ejecución automática) se usan;
# si no, se piden sin mostrarlas en pantalla.
$claveLocal = if ($env:SIG_CLAVE_LOCAL) { $env:SIG_CLAVE_LOCAL } else { Leer-Clave "Contraseña de PostgreSQL local ($LocalUser@$LocalHost/$LocalDb)" }
$claveSupabase = if ($env:SIG_CLAVE_SUPABASE) { $env:SIG_CLAVE_SUPABASE } else { Leer-Clave "Contraseña de la base de Supabase" }

$carpeta = Join-Path $PSScriptRoot 'salida'
New-Item -ItemType Directory -Force $carpeta | Out-Null
$volcado = Join-Path $carpeta "sig-sama-$(Get-Date -Format yyyyMMdd-HHmmss).sql"

# ---------------- 1. Comprobar Supabase ----------------
Write-Host "`n[1/5] Comprobando Supabase..." -ForegroundColor Cyan
$esquemaPostgis = (Invocar-Psql $claveSupabase @('-Atc', "select extnamespace::regnamespace from pg_extension where extname = 'postgis'") | Out-String).Trim()
if (-not $esquemaPostgis) {
  # Las tablas locales usan public.geometry: PostGIS debe quedar en el esquema public.
  Invocar-Psql $claveSupabase @('-qc', 'create extension postgis with schema public') | Out-Null
  Write-Host '      PostGIS activado en el esquema public.'
} elseif ($esquemaPostgis -ne 'public') {
  throw "PostGIS ya está activado en el esquema '$esquemaPostgis'. En Supabase > Database > Extensions desactive postgis y vuelva a ejecutar este script (lo activará en 'public')."
} else {
  Write-Host '      PostGIS ya está en el esquema public.'
}

$tablas = [int]((Invocar-Psql $claveSupabase @('-Atc', "select count(*) from information_schema.tables where table_schema = 'public' and table_type = 'BASE TABLE' and table_name <> 'spatial_ref_sys'") | Out-String).Trim())
if ($tablas -gt 0) {
  throw "La base de Supabase ya tiene $tablas tabla(s) en 'public'. Use un proyecto vacío (o bórrelas) antes de migrar."
}

# ---------------- 2. Volcado local ----------------
Write-Host "[2/5] Exportando $LocalDb local..." -ForegroundColor Cyan
$env:PGPASSWORD = $claveLocal
try {
  & pg_dump -h $LocalHost -p $LocalPort -U $LocalUser -d $LocalDb `
    --schema=public --no-owner --no-privileges `
    --exclude-table-data=public.spatial_ref_sys `
    -f $volcado
  if ($LASTEXITCODE -ne 0) { throw "pg_dump terminó con código $LASTEXITCODE" }
} finally {
  Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}

# El esquema public ya existe en Supabase: se quitan su CREATE y su COMMENT.
$lineas = Get-Content -LiteralPath $volcado -Encoding UTF8 |
  Where-Object { $_ -notmatch '^CREATE SCHEMA public;' -and $_ -notmatch '^COMMENT ON SCHEMA public ' }
[IO.File]::WriteAllLines($volcado, $lineas, (New-Object Text.UTF8Encoding($false)))
Write-Host "      Volcado: $volcado"

# ---------------- 3. Restaurar en Supabase ----------------
Write-Host '[3/5] Importando en Supabase (todo o nada)...' -ForegroundColor Cyan
Invocar-Psql $claveSupabase @('-q', '--single-transaction', '-f', $volcado) | Out-Null

# ---------------- 4. Limpieza opcional ----------------
if ($LimpiarVertices) {
  Write-Host '[4/5] Borrando vértices antiguos de puntos_ruta...' -ForegroundColor Cyan
  # Solo ASCII en el SQL: PowerShell 5.1 pasa los argumentos a psql en ANSI y la "é"
  # llegaría mal codificada; '^V.rtice GPS [0-9]+$' equivale a "Vértice GPS N".
  Invocar-Psql $claveSupabase @('-c', "delete from public.puntos_ruta where nombre is null or trim(nombre) = '' or nombre ~ '^V.rtice GPS [0-9]+$'") | Write-Host
} else {
  Write-Host '[4/5] Sin limpieza de vértices (use -LimpiarVertices si la desea).'
}

# ---------------- 5. Verificación ----------------
Write-Host '[5/5] Comparando cantidad de filas (local vs Supabase)...' -ForegroundColor Cyan
$consulta = "select table_name from information_schema.tables where table_schema = 'public' and table_type = 'BASE TABLE' and table_name <> 'spatial_ref_sys' order by 1"
$env:PGPASSWORD = $claveLocal
$tablasLocales = & psql -h $LocalHost -p $LocalPort -U $LocalUser -d $LocalDb -Atc $consulta
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue

$diferencias = 0
foreach ($tabla in $tablasLocales) {
  $sql = "select count(*) from public.""$tabla"""
  $env:PGPASSWORD = $claveLocal
  $nLocal = (& psql -h $LocalHost -p $LocalPort -U $LocalUser -d $LocalDb -Atc $sql | Out-String).Trim()
  Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
  $nRemoto = (Invocar-Psql $claveSupabase @('-Atc', $sql) | Out-String).Trim()
  $marca = if ($nLocal -eq $nRemoto) { 'OK' } else { $diferencias++; 'DIFERENTE' }
  '{0,-24} local {1,7}   supabase {2,7}   {3}' -f $tabla, $nLocal, $nRemoto, $marca | Write-Host
}

if ($diferencias -gt 0 -and -not $LimpiarVertices) {
  Write-Warning "$diferencias tabla(s) con distinta cantidad de filas."
} else {
  Write-Host "`nMigración completada." -ForegroundColor Green
}
Write-Host 'El archivo .sql contiene datos reales: bórrelo cuando ya no lo necesite (scripts\salida\ no se sube a GitHub).'
