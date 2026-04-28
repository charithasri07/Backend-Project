@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Begin all REM://mvnw.cmd
@REM Maven Wrapper script for Windows

@echo off
@setlocal

set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@REM Find project base dir
set MAVEN_PROJECTBASEDIR=%~dp0
@REM strip trailing backslash
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%

@REM Find the java.exe
if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto checkMavenHome
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
goto error

:findJavaFromJavaHome
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
if exist "%JAVA_EXE%" goto checkMavenHome
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
goto error

:checkMavenHome
@REM Use Maven from MAVEN_HOME if available
if defined MAVEN_HOME (
    if exist "%MAVEN_HOME%\bin\mvn.cmd" (
        echo Using Maven from MAVEN_HOME: %MAVEN_HOME%
        call "%MAVEN_HOME%\bin\mvn.cmd" %*
        goto end
    )
)

@REM Check for Maven Wrapper jar
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_PROPERTIES="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties"

@REM Download maven-wrapper.jar if not present
if exist %WRAPPER_JAR% goto runWrapper

echo Downloading Maven Wrapper...
@REM Use PowerShell to download
for /f "tokens=*" %%a in ('powershell -Command "(Get-Content %WRAPPER_PROPERTIES% | Select-String 'wrapperUrl=').ToString().Split('=',2)[1].Trim()"') do set WRAPPER_URL=%%a

if "%WRAPPER_URL%"=="" (
    echo ERROR: Could not find wrapperUrl in maven-wrapper.properties
    goto error
)

powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%WRAPPER_URL%', '%WRAPPER_JAR:"=%')"
if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to download maven-wrapper.jar
    goto error
)

:runWrapper
@REM Download Maven distribution if needed and run
for /f "tokens=*" %%a in ('powershell -Command "(Get-Content %WRAPPER_PROPERTIES% | Select-String 'distributionUrl=').ToString().Split('=',2)[1].Trim()"') do set DISTRIBUTION_URL=%%a

@REM Set Maven user home
if not defined MAVEN_USER_HOME set MAVEN_USER_HOME=%USERPROFILE%\.m2\wrapper

@REM Set distribution directory
set DIST_DIR=%MAVEN_USER_HOME%\dists\apache-maven-3.9.6

@REM Check if maven is already downloaded
if exist "%DIST_DIR%\bin\mvn.cmd" goto runMaven

echo Downloading Maven 3.9.6...
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
set DIST_ZIP=%MAVEN_USER_HOME%\dists\apache-maven-3.9.6-bin.zip

powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%DISTRIBUTION_URL%', '%DIST_ZIP%')"
if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to download Maven distribution
    goto error
)

echo Extracting Maven...
powershell -Command "Expand-Archive -Path '%DIST_ZIP%' -DestinationPath '%MAVEN_USER_HOME%\dists' -Force"
if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to extract Maven distribution
    goto error
)

@REM Move extracted content (it extracts to apache-maven-3.9.6 subfolder)
if exist "%MAVEN_USER_HOME%\dists\apache-maven-3.9.6\apache-maven-3.9.6" (
    xcopy "%MAVEN_USER_HOME%\dists\apache-maven-3.9.6\apache-maven-3.9.6\*" "%MAVEN_USER_HOME%\dists\apache-maven-3.9.6\" /E /Y /Q >NUL
    rmdir "%MAVEN_USER_HOME%\dists\apache-maven-3.9.6\apache-maven-3.9.6" /S /Q >NUL 2>&1
)

:runMaven
set MAVEN_CMD="%DIST_DIR%\bin\mvn.cmd"
if not exist %MAVEN_CMD% (
    echo ERROR: Maven executable not found at %MAVEN_CMD%
    goto error
)

%MAVEN_CMD% -f "%MAVEN_PROJECTBASEDIR%\pom.xml" %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@endlocal & exit /B %ERROR_CODE%
