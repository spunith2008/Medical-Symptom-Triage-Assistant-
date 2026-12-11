@echo off
setlocal enabledelayedexpansion
title Medical Symptom Triage Assistant - Runner

echo ====================================================================
echo   THE INTERACTIVE MEDICAL SYMPTOM TRIAGE ASSISTANT
echo ====================================================================
echo.

:: 1. Check & Configure JAVA_HOME
if "%JAVA_HOME%"=="" (
    if exist "C:\Program Files\Java\jdk-26.0.2.1" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.2.1"
        set "PATH=!JAVA_HOME!\bin;!PATH!"
        echo [INFO] Detected Java at !JAVA_HOME!
    ) else if exist "C:\Program Files\Java\latest" (
        set "JAVA_HOME=C:\Program Files\Java\latest"
        set "PATH=!JAVA_HOME!\bin;!PATH!"
        echo [INFO] Detected Java at !JAVA_HOME!
    ) else (
        echo [WARN] JAVA_HOME is not set. Using system java from PATH...
    )
) else (
    echo [INFO] Using existing JAVA_HOME: %JAVA_HOME%
)

:: 2. Ensure Maven Wrapper JAR exists (auto-download if missing)
if not exist ".mvn\wrapper\maven-wrapper.jar" (
    echo [INFO] Downloading Maven Wrapper jar...
    if not exist ".mvn\wrapper" mkdir ".mvn\wrapper"
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object System.Net.WebClient).DownloadFile('https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar', '.mvn\wrapper\maven-wrapper.jar')" 2>nul
)

:: 3. Choose Database Profile
echo --------------------------------------------------------------------
echo Select which mode you want to launch:
echo   [1] Instant Dev Mode (Embedded H2 - Zero Setup, No MySQL needed)
echo   [2] Standard MySQL Mode (Connects to local MySQL database)
echo --------------------------------------------------------------------
set /p MODE="Enter choice (1 or 2, default is 1): "

if "%MODE%"=="2" (
    set "PROFILE=mysql"
    echo.
    echo [INFO] Launching with MySQL profile...
    echo Make sure your MySQL service is running and 'medical_triage' DB is created.
) else (
    set "PROFILE=dev"
    echo.
    echo [INFO] Launching with Instant Dev mode (H2 In-Memory)...
    echo No database setup is needed!
)

:: 4. Check for Gemini / OpenAI Key
if not "%GEMINI_API_KEY%"=="" (
    echo [INFO] Google Gemini AI Key detected.
) else if not "%OPENAI_API_KEY%"=="" (
    echo [INFO] AI API Key detected.
) else (
    echo.
    echo [NOTE] No GEMINI_API_KEY environment variable detected.
    echo (You can set it anytime using: set GEMINI_API_KEY=your_key)
    echo Or paste it in src/main/resources/application.properties
)

echo.
echo ====================================================================
echo Starting Spring Boot application on http://localhost:8080 ...
echo - Patient Chat UI:    http://localhost:8080/index.html
echo - Nurse Dashboard:    http://localhost:8080/nurse.html
echo ====================================================================
echo.

:: Try running with Maven wrapper first, then system mvn
if exist ".mvn\wrapper\maven-wrapper.jar" (
    call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=%PROFILE%
) else (
    mvn spring-boot:run -Dspring-boot.run.profiles=%PROFILE%
)

if %errorlevel% neq 0 (
    echo.
    echo [NOTICE] If running inside NetBeans:
    echo In NetBeans, close the project, then File -> Open Project -> select opps_project.
    echo Right-click the project -> 'Reload Project' or 'Clean and Build'.
    pause
)

pause
