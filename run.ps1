$ErrorActionPreference = "Stop"

Write-Host "--- Fuel Report Generator Setup ---"

# 1. Find JDK
$javaRoot = "C:\Program Files\Java"
$jdk = Get-ChildItem -Path $javaRoot -Filter "zulu21*" | Select-Object -First 1

if ($jdk) {
    Write-Host "Found JDK: $($jdk.FullName)"
    $env:JAVA_HOME = $jdk.FullName
    $env:PATH = "$($jdk.FullName)\bin;$env:PATH"
} else {
    Write-Error "Could not find Zulu JDK 21 in $javaRoot. Please install JDK 17+."
    exit 1
}

# 2. Setup Maven
$mavenVersion = "3.9.6"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$mavenDir = "$PSScriptRoot\maven"
$mavenHome = "$mavenDir\apache-maven-$mavenVersion"
$mvnExec = "$mavenHome\bin\mvn.cmd"

if (-not (Test-Path "$mavenHome\bin\mvn.cmd")) {
    Write-Host "Downloading Maven present..."
    if (-not (Test-Path $mavenDir)) { New-Item -ItemType Directory -Path $mavenDir | Out-Null }
    
    $zipPath = "$mavenDir\maven.zip"
    Invoke-WebRequest -Uri $mavenUrl -OutFile $zipPath
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $zipPath -DestinationPath $mavenDir -Force
    Remove-Item $zipPath
}

Write-Host "Using Maven: $mvnExec"

# 3. Run
Write-Host "Running Application..."
& $mvnExec clean javafx:run
