$ErrorActionPreference = "Stop"

Write-Host "--- Fuel Report Generator Build ---"

# 1. Find JDK
$javaRoot = "C:\Program Files\Java"
$jdk = Get-ChildItem -Path $javaRoot -Filter "zulu21*" | Select-Object -First 1

if ($jdk) {
    Write-Host "Found JDK: $($jdk.FullName)"
    $env:JAVA_HOME = $jdk.FullName
    $env:PATH = "$($jdk.FullName)\bin;$env:PATH"
} else {
    Write-Error "Could not find Zulu JDK 21 in $javaRoot."
    exit 1
}

# 2. Setup Maven (Reuse existing if possible)
$mavenVersion = "3.9.6"
$mavenDir = "$PSScriptRoot\maven"
$mavenHome = "$mavenDir\apache-maven-$mavenVersion"
$mvnExec = "$mavenHome\bin\mvn.cmd"

if (-not (Test-Path "$mavenHome\bin\mvn.cmd")) {
    Write-Host "Maven not found locally. Running run.ps1 first is recommended to setup environment."
    # Fallback download logic mirroring run.ps1 could be here, but let's assume run.ps1 was run at least once or copy logic.
    # Copying logic for standalone correctness:
    $mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
    if (-not (Test-Path $mavenDir)) { New-Item -ItemType Directory -Path $mavenDir | Out-Null }
    $zipPath = "$mavenDir\maven.zip"
    Invoke-WebRequest -Uri $mavenUrl -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath $mavenDir -Force
    Remove-Item $zipPath
}

Write-Host "Using Maven: $mvnExec"

# 3. Build Fat Jar
Write-Host "Building Executable Jar..."
& $mvnExec clean package

Write-Host "Done. Executable created in target/ directory."
