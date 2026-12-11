# ====================================================================
# The Interactive Medical Symptom Triage Assistant - PowerShell Runner
# ====================================================================

Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host "  THE INTERACTIVE MEDICAL SYMPTOM TRIAGE ASSISTANT" -ForegroundColor Cyan
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host ""

# 1. Set JAVA_HOME if not already set
if (-not $env:JAVA_HOME) {
    if (Test-Path "C:\Program Files\Java\jdk-26.0.2.1") {
        $env:JAVA_HOME = "C:\Program Files\Java\jdk-26.0.2.1"
        $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
        Write-Host "[INFO] Detected Java at $env:JAVA_HOME" -ForegroundColor Green
    } elseif (Test-Path "C:\Program Files\Java\latest") {
        $env:JAVA_HOME = "C:\Program Files\Java\latest"
        $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
        Write-Host "[INFO] Detected Java at $env:JAVA_HOME" -ForegroundColor Green
    }
}

# 2. Check for Maven
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvnCmd) {
    Write-Host "[WARN] 'mvn' was not found in your PATH." -ForegroundColor Yellow
    Write-Host "Tip: You can open this project in IntelliJ IDEA, Eclipse, or VS Code and click Run on TriageAssistantApplication.java" -ForegroundColor Gray
}

# 3. Select Database Profile
Write-Host "--------------------------------------------------------------------" -ForegroundColor Gray
Write-Host "Select Database Mode:" -ForegroundColor White
Write-Host "  [1] Instant Dev Mode (Embedded H2 - Zero Setup, No MySQL needed)" -ForegroundColor Green
Write-Host "  [2] Standard MySQL Mode (Connects to local MySQL database)" -ForegroundColor Cyan
Write-Host "--------------------------------------------------------------------" -ForegroundColor Gray

$choice = Read-Host "Enter choice (1 or 2, default: 1)"
$profile = "dev"
if ($choice -eq "2") {
    $profile = "mysql"
    Write-Host "[INFO] Running with MySQL profile (requires running MySQL server)." -ForegroundColor Cyan
} else {
    Write-Host "[INFO] Running with Instant Dev mode (Embedded H2, ready immediately)." -ForegroundColor Green
}

# 4. API Key Check
if (-not $env:OPENAI_API_KEY) {
    Write-Host "[NOTE] OPENAI_API_KEY is not set. Running with built-in intelligent clinical heuristic engine." -ForegroundColor Yellow
} else {
    Write-Host "[INFO] Real AI Model API Key is detected." -ForegroundColor Green
}

Write-Host ""
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host " Starting Spring Boot on http://localhost:8080 ..." -ForegroundColor White
Write-Host " - Patient Chat:    http://localhost:8080/index.html" -ForegroundColor Cyan
Write-Host " - Nurse Dashboard: http://localhost:8080/nurse.html" -ForegroundColor Green
Write-Host "====================================================================" -ForegroundColor Cyan
Write-Host ""

if ($mvnCmd) {
    & mvn spring-boot:run "-Dspring-boot.run.profiles=$profile"
} else {
    Write-Host "Please install Maven or run via your favorite Java IDE (IntelliJ IDEA / Eclipse / VS Code)." -ForegroundColor Red
}
