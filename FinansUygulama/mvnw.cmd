@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.
@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script

@REM Begin all REM lines with '@' in case MAVEN_BATCH_ECHO is 'on'
@echo off
@setlocal

set WRAPPER_JAR="%~dp0\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_PROPERTIES="%~dp0\.mvn\wrapper\maven-wrapper.properties"

@REM Find Java
if defined JAVA_HOME goto javaHomeSet
set JAVA_HOME=%USERPROFILE%\.jdks\ms-21.0.7
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Error: JAVA_HOME is not set and cannot be found at default location.
    echo Please set JAVA_HOME to point to your JDK installation.
    exit /b 1
)

:javaHomeSet
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
if not exist %JAVA_EXE% (
    echo Error: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
    exit /b 1
)

@REM Check if maven-wrapper.jar exists
if exist %WRAPPER_JAR% (
    %JAVA_EXE% -jar %WRAPPER_JAR% %*
) else (
    echo Error: Could not find maven-wrapper.jar at %WRAPPER_JAR%
    exit /b 1
)

@endlocal
