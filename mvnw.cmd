@ECHO OFF
SETLOCAL

set "MAVEN_PROJECTBASEDIR=%~dp0"
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"

REM ----------------------------------------------------------------------------
REM Resolve Java executable
REM ----------------------------------------------------------------------------
set "JAVA_EXE="
if defined JAVA_HOME (
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)
if not defined JAVA_EXE (
  set "JAVA_EXE=java"
)

REM ----------------------------------------------------------------------------
REM Maven Wrapper JAR location
REM ----------------------------------------------------------------------------
set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.4/maven-wrapper-3.3.4.jar"

REM ----------------------------------------------------------------------------
REM Download wrapper JAR if missing
REM ----------------------------------------------------------------------------
if not exist "%WRAPPER_JAR%" (
  echo [mvnw] Lade Maven Wrapper JAR: %WRAPPER_URL%
  if not exist "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper" (
    mkdir "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper" >NUL 2>&1
  )
  powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ErrorActionPreference='Stop';" ^
    "Invoke-WebRequest -UseBasicParsing -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'" ^
    || (echo [mvnw] ERROR: Konnte Maven Wrapper JAR nicht herunterladen. & exit /B 1)
)

REM ----------------------------------------------------------------------------
REM Execute Maven Wrapper
REM ----------------------------------------------------------------------------
"%JAVA_EXE%" %MAVEN_OPTS% %JAVA_OPTS% ^
  "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" ^
  -classpath "%WRAPPER_JAR%" ^
  org.apache.maven.wrapper.MavenWrapperMain %*

exit /B %ERRORLEVEL%
