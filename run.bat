@echo off
setlocal

cd /d "%~dp0"

set "DEFAULT_JAVA_HOME=C:\Program Files\Java\jdk-17"
set "DEFAULT_MAVEN=C:\Program Files\apache-maven-3.9.16\bin\mvn.cmd"

if exist "%DEFAULT_JAVA_HOME%\bin\java.exe" (
    set "JAVA_HOME=%DEFAULT_JAVA_HOME%"
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: Nu am gasit JDK 17.
    echo Instaleaza JDK 17 sau seteaza JAVA_HOME catre folderul JDK.
    pause
    exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%PATH%"

set "MVN_CMD="
for %%I in (mvn.cmd) do set "MVN_CMD=%%~$PATH:I"

if not defined MVN_CMD (
    if exist "%DEFAULT_MAVEN%" (
        set "MVN_CMD=%DEFAULT_MAVEN%"
    )
)

if not defined MVN_CMD (
    echo ERROR: Nu am gasit Maven.
    echo Instaleaza Maven sau adauga folderul bin in PATH.
    pause
    exit /b 1
)

if /I "%~1"=="--check" (
    "%JAVA_HOME%\bin\java.exe" -version
    call "%MVN_CMD%" -version
    exit /b %ERRORLEVEL%
)

echo Pornesc Hotel Management...
echo.

call "%MVN_CMD%" javafx:run

if errorlevel 1 (
    echo.
    echo Aplicatia nu a pornit. Verifica mesajele de eroare de mai sus.
    pause
    exit /b 1
)

endlocal
