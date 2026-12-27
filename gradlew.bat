@echo off
setlocal
if exist "%~dp0gradle\wrapper\gradle-wrapper.jar" (
  java -classpath "%~dp0gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
  exit /b %ERRORLEVEL%
)
where gradle >nul 2>nul
if errorlevel 1 (
  echo Install Gradle 8.7 or generate the wrapper with gradle wrapper --gradle-version 8.7
  exit /b 1
)
call gradle -p "%~dp0" %*
exit /b %ERRORLEVEL%
