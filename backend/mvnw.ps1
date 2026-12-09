# FolkBridge Maven Wrapper (PowerShell)
param([Parameter(Position = 0)][string[]]$RemainingArgs)

$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$wrapperJar = Join-Path $baseDir ".mvn\wrapper\maven-wrapper.jar"

if (Test-Path $wrapperJar) {
  & "$env:JAVA_HOME\bin\java.exe" -jar $wrapperJar $RemainingArgs
} else {
  mvn $RemainingArgs
}
