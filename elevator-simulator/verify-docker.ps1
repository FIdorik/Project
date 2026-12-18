$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$dockerCommand = Get-Command docker -ErrorAction SilentlyContinue
$dockerExecutable = if ($dockerCommand) { $dockerCommand.Source } else { 'C:\Program Files\Docker\Docker\resources\bin\docker.exe' }
if (-not (Test-Path -LiteralPath $dockerExecutable)) { throw 'Docker is not installed. Install and start Docker Desktop with Linux containers.' }
New-Item -ItemType Directory -Force evidence | Out-Null
Remove-Item -LiteralPath 'evidence/docker-verification.json' -Force -ErrorAction SilentlyContinue
function Invoke-DockerCheck {
    param([string]$Log, [string[]]$Arguments, [int]$ExpectedCode = 0)
    $previousPreference = $ErrorActionPreference
    try {
        # Windows PowerShell 5 treats native stderr as error records.
        $ErrorActionPreference = 'Continue'
        & $dockerExecutable @Arguments 2>&1 | ForEach-Object { $_.ToString() } | Set-Content -LiteralPath "evidence/$Log" -Encoding UTF8
        $actualCode = $LASTEXITCODE
    } finally { $ErrorActionPreference = $previousPreference }
    if ($actualCode -ne $ExpectedCode) {
        Get-Content "evidence/$Log"
        throw "Docker failed: $Log"
    }
}
Invoke-DockerCheck -Log 'docker-version.txt' -Arguments @('version')
Invoke-DockerCheck -Log 'docker-build.txt' -Arguments @('build','--progress=plain','-t','elevator-demo','.')
Invoke-DockerCheck -Log 'docker-demo.txt' -Arguments @('run','--rm','elevator-demo')
if (-not (Select-String -Quiet -SimpleMatch 'Completed: 3 | ticks: 8 | average wait: 3.00' evidence/docker-demo.txt)) { throw 'Incorrect demo result' }
Invoke-DockerCheck -Log 'docker-custom.txt' -Arguments @('run','--rm','--mount',"type=bind,source=$PSScriptRoot/examples,target=/data,readonly",'elevator-demo','/data/scenario.json')
if (-not (Select-String -Quiet -SimpleMatch 'Completed: 2 | ticks: 6 | average wait: 2.00' evidence/docker-custom.txt)) { throw 'Incorrect custom result' }
Invoke-DockerCheck -Log 'docker-help.txt' -Arguments @('run','--rm','elevator-demo','--help')
Invoke-DockerCheck -Log 'docker-invalid.txt' -ExpectedCode 2 -Arguments @('run','--rm','elevator-demo','/missing.json')
Invoke-DockerCheck -Log 'docker-test-build.txt' -Arguments @('build','--target','tests','-t','elevator-tests','.')
Invoke-DockerCheck -Log 'docker-tests.txt' -Arguments @('run','--rm','elevator-tests')
foreach ($expectedLine in @('Tests run: 169, Failures: 0, Errors: 0, Skipped: 0','Tests run: 7, Failures: 0, Errors: 0, Skipped: 0','BUILD SUCCESS')) {
    if (-not (Select-String -Quiet -SimpleMatch $expectedLine evidence/docker-tests.txt)) { throw "Missing JUnit result: $expectedLine" }
}
Invoke-DockerCheck -Log 'docker-runtime.txt' -Arguments @('run','--rm','--entrypoint','sh','elevator-demo','-c','test ! -d /workspace && test ! -d /root/.m2 && ! command -v mvn && ! command -v javac')
@{verified=$true;timestamp=(Get-Date).ToString('o');unitTests=169;integrationTests=7} | ConvertTo-Json | Set-Content evidence/docker-verification.json -Encoding UTF8
Write-Host 'Docker verification passed.'
