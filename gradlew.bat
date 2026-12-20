@echo off
setlocal

set "GRADLE_VERSION=9.2.1"
set "GRADLE_SHA256=72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f"
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
set "CACHE_DIR=%GRADLE_USER_HOME%\wrapper\dists\kezro-gradle-%GRADLE_VERSION%"
set "GRADLE_HOME=%CACHE_DIR%\gradle-%GRADLE_VERSION%"

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $cache=Join-Path $env:GRADLE_USER_HOME 'wrapper\dists\kezro-gradle-9.2.1'; New-Item -ItemType Directory -Force -Path $cache | Out-Null; $zip=Join-Path $cache 'gradle-9.2.1-bin.zip'; if (!(Test-Path -LiteralPath $zip)) { Invoke-WebRequest -UseBasicParsing -Uri 'https://services.gradle.org/distributions/gradle-9.2.1-bin.zip' -OutFile $zip }; $hash=(Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash.ToLowerInvariant(); if ($hash -ne '72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f') { Remove-Item -LiteralPath $zip -Force; throw 'Gradle SHA-256 verification failed.' }; if (!(Test-Path -LiteralPath (Join-Path $cache 'gradle-9.2.1'))) { Expand-Archive -LiteralPath $zip -DestinationPath $cache -Force }"
    if errorlevel 1 exit /b 1
)

call "%GRADLE_HOME%\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
