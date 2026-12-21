
@echo off
setlocal

set GRADLE_VERSION=8.9
set GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GRADLE_VERSION%-bin

if not exist "%GRADLE_HOME%\gradle-%GRADLE_VERSION%\bin\gradle.bat" (
    echo Gradle is not installed.
    echo Please install Gradle 8.9 first.
    exit /b 1
)

call "%GRADLE_HOME%\gradle-%GRADLE_VERSION%\bin\gradle.bat" %*

endlocal
