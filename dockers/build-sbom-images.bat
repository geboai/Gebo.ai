@echo off
REM ==========================================================================
REM build-sbom-images.bat — Build gebo.ai Docker images locally
REM ==========================================================================
REM
REM Builds all 3 images (or a single one) and loads them into the local Docker
REM daemon (single-platform linux/amd64). The Maven SBOM is COPY'd into each
REM image. The BuildKit SBOM attestation (--sbom) is NOT used here — use
REM push-sbom-images.bat for that (pushes to a registry with --sbom=true).
REM
REM Usage:
REM   build-sbom-images.bat                    (build all 3 images)
REM   build-sbom-images.bat platform            (build only geboai/platform)
REM   build-sbom-images.bat gebo.ai             (build only geboai/gebo.ai)
REM   build-sbom-images.bat easyinstall         (build only geboai/easyinstall.gebo.ai)
REM
REM Prerequisites:
REM   mvn -pl gebo.apps.parent/gebo.ai.app -am -P bootables,angular-ui clean package -DskipTests
REM --------------------------------------------------------------------------

setlocal

set "REPO_ROOT=%~dp0.."
REM The project's own <version> is the first one in the root pom.xml, before the one of
REM <parent>. findstr reads it: echoing a pom line into a pipe makes cmd take its < and >
REM as redirections, and the version stays empty.
set "VERSION="
for /f "tokens=3 delims=<>" %%V in ('findstr /c:"<version>" "%REPO_ROOT%\pom.xml"') do if not defined VERSION set "VERSION=%%V"
if not defined VERSION (
  echo ERROR: Could not read project version from %REPO_ROOT%\pom.xml
  exit /b 1
)
set "JAR=%REPO_ROOT%\gebo.apps.parent\gebo.ai.app\target\gebo.ai.app-%VERSION%-bootable.jar"
set "SBOM=%REPO_ROOT%\gebo.apps.parent\gebo.ai.app\target\classes\META-INF\sbom\application.cdx.json"

set "TARGET=%~1"
if "%TARGET%"=="" set "TARGET=all"

if /i "%TARGET%"=="platform" goto :build_platform
if /i "%TARGET%"=="gebo.ai" goto :build_gebo_ai
if /i "%TARGET%"=="easyinstall" goto :build_easyinstall
if /i "%TARGET%"=="all" goto :build_platform
echo Unknown target: %TARGET% ^(use: platform, gebo.ai, easyinstall, or all^)
exit /b 1

:build_platform
echo === Building geboai/platform:3.1 (local) ===
docker buildx build --network=host --platform linux/amd64 --load -t geboai/platform:3.1 "%REPO_ROOT%\dockers\gebo.ai.platform"
if errorlevel 1 exit /b 1
if /i "%TARGET%"=="platform" goto :done
goto :build_gebo_ai

:build_gebo_ai
if not exist "%JAR%" goto :err_jar
if not exist "%SBOM%" goto :err_sbom
echo === Building geboai/gebo.ai (local) ===
copy /Y "%JAR%" "%REPO_ROOT%\dockers\gebo.ai\"
if errorlevel 1 exit /b 1
copy /Y "%SBOM%" "%REPO_ROOT%\dockers\gebo.ai\"
if errorlevel 1 exit /b 1
docker buildx build --network=host --platform linux/amd64 --load -t geboai/gebo.ai -t geboai/gebo.ai:%VERSION% "%REPO_ROOT%\dockers\gebo.ai"
if errorlevel 1 exit /b 1
if /i "%TARGET%"=="gebo.ai" goto :done
goto :build_easyinstall

:build_easyinstall
if not exist "%JAR%" goto :err_jar
if not exist "%SBOM%" goto :err_sbom
echo === Building geboai/easyinstall.gebo.ai (local) ===
copy /Y "%JAR%" "%REPO_ROOT%\dockers\easyinstall.gebo.ai\"
if errorlevel 1 exit /b 1
copy /Y "%SBOM%" "%REPO_ROOT%\dockers\easyinstall.gebo.ai\"
if errorlevel 1 exit /b 1
docker buildx build --network=host --platform linux/amd64 --load -t geboai/easyinstall.gebo.ai -t geboai/easyinstall.gebo.ai:%VERSION% "%REPO_ROOT%\dockers\easyinstall.gebo.ai"
if errorlevel 1 exit /b 1
goto :done

:err_jar
echo ERROR: Bootable jar not found at %JAR%
exit /b 1

:err_sbom
echo ERROR: SBOM not found at %SBOM%
exit /b 1

:done
echo === Done ===
exit /b 0
