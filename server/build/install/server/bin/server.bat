@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem
@rem SPDX-License-Identifier: Apache-2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  server startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables, and ensure extensions are enabled
setlocal EnableExtensions

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%..

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and SERVER_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS=

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

"%COMSPEC%" /c exit 1

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

"%COMSPEC%" /c exit 1

:execute
@rem Setup the command line

set CLASSPATH=%APP_HOME%\lib\server-1.0.jar;%APP_HOME%\lib\spring-boot-starter-web-3.5.5.jar;%APP_HOME%\lib\spring-boot-starter-data-jpa-3.5.5.jar;%APP_HOME%\lib\spring-boot-starter-security-3.5.5.jar;%APP_HOME%\lib\jjwt-impl-0.12.6.jar;%APP_HOME%\lib\jjwt-jackson-0.12.6.jar;%APP_HOME%\lib\jjwt-api-0.12.6.jar;%APP_HOME%\lib\postgresql-42.7.7.jar;%APP_HOME%\lib\hibernate-core-6.6.26.Final.jar;%APP_HOME%\lib\jaxb-runtime-4.0.5.jar;%APP_HOME%\lib\jaxb-core-4.0.5.jar;%APP_HOME%\lib\txw2-4.0.5.jar;%APP_HOME%\lib\jakarta.xml.bind-api-4.0.2.jar;%APP_HOME%\lib\istack-commons-runtime-4.1.2.jar;%APP_HOME%\lib\angus-activation-2.0.2.jar;%APP_HOME%\lib\jakarta.activation-api-2.1.3.jar;%APP_HOME%\lib\spring-boot-starter-json-3.5.5.jar;%APP_HOME%\lib\jackson-datatype-jdk8-2.19.2.jar;%APP_HOME%\lib\jackson-datatype-jsr310-2.19.2.jar;%APP_HOME%\lib\jackson-module-parameter-names-2.19.2.jar;%APP_HOME%\lib\jackson-core-2.19.2.jar;%APP_HOME%\lib\jackson-databind-2.19.2.jar;%APP_HOME%\lib\jackson-annotations-2.19.2.jar;%APP_HOME%\lib\spring-boot-starter-jdbc-3.5.5.jar;%APP_HOME%\lib\spring-boot-starter-3.5.5.jar;%APP_HOME%\lib\spring-boot-starter-logging-3.5.5.jar;%APP_HOME%\lib\log4j-to-slf4j-2.24.3.jar;%APP_HOME%\lib\log4j-api-2.24.3.jar;%APP_HOME%\lib\spring-security-web-6.5.3.jar;%APP_HOME%\lib\spring-webmvc-6.2.10.jar;%APP_HOME%\lib\spring-web-6.2.10.jar;%APP_HOME%\lib\spring-data-jpa-3.5.3.jar;%APP_HOME%\lib\spring-security-config-6.5.3.jar;%APP_HOME%\lib\spring-boot-autoconfigure-3.5.5.jar;%APP_HOME%\lib\spring-boot-3.5.5.jar;%APP_HOME%\lib\spring-security-core-6.5.3.jar;%APP_HOME%\lib\spring-context-6.2.10.jar;%APP_HOME%\lib\micrometer-observation-1.15.3.jar;%APP_HOME%\lib\micrometer-commons-1.15.3.jar;%APP_HOME%\lib\spring-data-commons-3.5.3.jar;%APP_HOME%\lib\spring-aop-6.2.10.jar;%APP_HOME%\lib\spring-aspects-6.2.10.jar;%APP_HOME%\lib\spring-orm-6.2.10.jar;%APP_HOME%\lib\spring-jdbc-6.2.10.jar;%APP_HOME%\lib\spring-tx-6.2.10.jar;%APP_HOME%\lib\spring-beans-6.2.10.jar;%APP_HOME%\lib\spring-expression-6.2.10.jar;%APP_HOME%\lib\spring-core-6.2.10.jar;%APP_HOME%\lib\spring-jcl-6.2.10.jar;%APP_HOME%\lib\spring-security-crypto-6.5.3.jar;%APP_HOME%\lib\aspectjweaver-1.9.24.jar;%APP_HOME%\lib\byte-buddy-1.17.7.jar;%APP_HOME%\lib\classmate-1.7.0.jar;%APP_HOME%\lib\HikariCP-6.3.2.jar;%APP_HOME%\lib\spring-boot-starter-tomcat-3.5.5.jar;%APP_HOME%\lib\jakarta.annotation-api-2.1.1.jar;%APP_HOME%\lib\jakarta.inject-api-2.0.1.jar;%APP_HOME%\lib\jakarta.persistence-api-3.1.0.jar;%APP_HOME%\lib\jakarta.transaction-api-2.0.1.jar;%APP_HOME%\lib\jboss-logging-3.6.1.Final.jar;%APP_HOME%\lib\logback-classic-1.5.18.jar;%APP_HOME%\lib\logback-core-1.5.18.jar;%APP_HOME%\lib\jul-to-slf4j-2.0.17.jar;%APP_HOME%\lib\slf4j-api-2.0.17.jar;%APP_HOME%\lib\snakeyaml-2.4.jar;%APP_HOME%\lib\tomcat-embed-websocket-10.1.44.jar;%APP_HOME%\lib\tomcat-embed-core-10.1.44.jar;%APP_HOME%\lib\tomcat-embed-el-10.1.44.jar;%APP_HOME%\lib\checker-qual-3.49.3.jar;%APP_HOME%\lib\hibernate-commons-annotations-7.0.3.Final.jar;%APP_HOME%\lib\jandex-3.2.0.jar;%APP_HOME%\lib\antlr4-runtime-4.13.0.jar


@rem Execute server
@rem endlocal doesn't take effect until after the line is parsed and variables are expanded
@rem which allows us to clear the local environment before executing the java command
endlocal & "%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %SERVER_OPTS%  -classpath "%CLASSPATH%" com.example.cursq.AgentServerApplication %* & call :exitWithErrorLevel

:exitWithErrorLevel
@rem Use "%COMSPEC%" /c exit to allow operators to work properly in scripts
"%COMSPEC%" /c exit %ERRORLEVEL%
