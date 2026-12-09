@echo off
:: FolkBridge Maven Wrapper (Windows)
setlocal
set BASE_DIR=%~dp0
set WRAPPER_JAR=%BASE_DIR%.mvn\wrapper\maven-wrapper.jar

if exist "%WRAPPER_JAR%" (
  "%JAVA_HOME%\bin\java" -jar "%WRAPPER_JAR%" %*
) else (
  mvn %*
)
