param(
    [ValidateSet('start', 'stop', 'status')]
    [string]$Action = 'start',
    [string]$MySqlHome = 'C:\Program Files\MySQL\MySQL Server 8.0'
)
$ErrorActionPreference = 'Stop'
$backend = Split-Path -Parent $PSScriptRoot
$local = Join-Path $backend '.local'
$data = Join-Path $local 'mysql-data'
$server = Join-Path $MySqlHome 'bin\mysqld.exe'
$admin = Join-Path $MySqlHome 'bin\mysqladmin.exe'
$client = Join-Path $MySqlHome 'bin\mysql.exe'
$adminFile = Join-Path $local 'admin.ini'
$config = Join-Path $local 'mysql.properties'
$bootstrap = Join-Path $local 'bootstrap.sql'
$log = Join-Path $data 'mysql.log'
$port = 33306

function New-DatabasePassword {
    $bytes = New-Object byte[] 24
    $random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $random.GetBytes($bytes) } finally { $random.Dispose() }
    return 'Pp7!' + [Convert]::ToBase64String($bytes)
}

function Test-PlanetDatabase {
    if (!(Test-Path -LiteralPath $adminFile)) { return $false }
    $ErrorActionPreference = 'Continue'
    Push-Location -LiteralPath $local
    try {
        $check = & $client --defaults-file=admin.ini --connect-timeout=2 --batch --skip-column-names --execute='SELECT COUNT(*) FROM mbti.app_user' 2>$null
    } finally { Pop-Location }
    return ($LASTEXITCODE -eq 0 -and $null -ne $check)
}

if (!(Test-Path -LiteralPath $server)) { throw 'Set -MySqlHome to the MySQL Server 8.0 directory.' }
$listening = [Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains $port
if ($listening) {
    if (!(Test-PlanetDatabase)) { throw "Port $port is in use. No other database was changed." }
    if ($Action -eq 'stop') {
        Push-Location -LiteralPath $local
        try { & $admin --defaults-file=admin.ini shutdown } finally { Pop-Location }
        if ($LASTEXITCODE -ne 0) { throw 'Could not stop the local database.' }
        Write-Output 'Personality Planet MySQL stopped.'
    } else { Write-Output "Personality Planet MySQL is running on 127.0.0.1:$port." }
    return
}
if ($Action -ne 'start') { Write-Output 'Personality Planet MySQL is stopped.'; return }

$null = New-Item -ItemType Directory -Path $local -Force
# Some Windows MySQL builds truncate non-ASCII paths passed on the command line.
$baseArgs = @('--no-defaults', '--datadir=./mysql-data', '--log-error=mysql.log')
if (!(Test-Path -LiteralPath $data)) {
    $setup = Start-Process -FilePath $server -ArgumentList ($baseArgs + '--initialize') -WorkingDirectory $local -WindowStyle Hidden -Wait -PassThru
    if ($setup.ExitCode -ne 0) { throw "MySQL initialization failed. Check $log." }
    $adminPassword = New-DatabasePassword
    $appPassword = New-DatabasePassword
    $schema = Get-Content -LiteralPath (Join-Path $backend 'src\main\resources\schema.sql') -Raw -Encoding UTF8
    $onboarding = Get-Content -LiteralPath (Join-Path $backend 'src\main\resources\onboarding.sql') -Raw -Encoding UTF8
    $personalInfo = Get-Content -LiteralPath (Join-Path $backend 'src\main\resources\personal-info.sql') -Raw -Encoding UTF8
    $demo = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'demo-user.sql') -Raw -Encoding UTF8
    @(
        "ALTER USER 'root'@'localhost' IDENTIFIED BY '$adminPassword';"
        # MySQL init-file requires one complete statement per line.
        ($schema -replace '\s+', ' ' -replace ';\s*', ";`n")
        ($onboarding -replace '\s+', ' ' -replace ';\s*', ";`n")
        ($personalInfo -replace '\s+', ' ' -replace ';\s*', ";`n")
        ($demo -replace '\s+', ' ')
        "CREATE USER IF NOT EXISTS 'planet_app'@'127.0.0.1' IDENTIFIED BY '$appPassword' REQUIRE SSL;"
        "GRANT SELECT, INSERT (username, email, password_hash), UPDATE (password_hash) ON mbti.app_user TO 'planet_app'@'127.0.0.1';"
        foreach ($table in 'user_profile','assessment_record','assessment_answer','user_personal_info') {
            "GRANT SELECT, INSERT, UPDATE ON mbti.$table TO 'planet_app'@'127.0.0.1';"
        }
    ) | Set-Content -LiteralPath $bootstrap -Encoding ASCII
    '[client]', 'protocol=TCP', 'host=127.0.0.1', "port=$port", 'ssl-mode=REQUIRED', 'user=root', "password=$adminPassword" |
        Set-Content -LiteralPath $adminFile -Encoding ASCII
    "spring.datasource.password=$appPassword" | Set-Content -LiteralPath $config -Encoding ASCII
}
if (!(Test-Path -LiteralPath $config) -or !(Test-Path -LiteralPath $adminFile)) {
    throw 'Existing data directory has no matching local configuration. Refusing to reinitialize it.'
}

$serverArgs = $baseArgs + @('--bind-address=127.0.0.1', "--port=$port", '--mysqlx=OFF',
    '--require-secure-transport=ON', '--innodb-buffer-pool-size=64M', '--max-connections=30')
if (Test-Path -LiteralPath $bootstrap) { $serverArgs += '--init-file=../bootstrap.sql' }
$process = Start-Process -FilePath $server -ArgumentList $serverArgs -WorkingDirectory $local -WindowStyle Hidden -PassThru
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Milliseconds 500
    if ($process.HasExited) { break }
    if (Test-PlanetDatabase) {
        if (Test-Path -LiteralPath $bootstrap) { Remove-Item -LiteralPath $bootstrap }
        Write-Output "Personality Planet MySQL ready on 127.0.0.1:$port."
        return
    }
}
throw "MySQL did not become ready. Check $log."
