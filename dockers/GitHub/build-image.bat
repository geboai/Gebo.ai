@echo off
REM ==========================================================================
REM build-image.bat [tag]  -  build geboai/gebo.ai:<tag> for the GitHub test stack
REM ==========================================================================
REM Builds this checkout, on whatever branch it is on, with a full upstream (-am)
REM reactor build so no stale .m2 jar ends up in the image, then builds the
REM image from a private copy of dockers\gebo.ai. Only the tag given is
REM written: geboai/gebo.ai:latest, run by the development stack, is left alone
REM (dockers\gebo.ai\create-image.bat would overwrite it).
REM
REM   dockers\GitHub\build-image.bat               -> geboai/gebo.ai:github-address
REM   dockers\GitHub\build-image.bat my-branch     -> geboai/gebo.ai:my-branch
REM
REM Do not run it while another Maven build is running.
REM --------------------------------------------------------------------------
setlocal
set "TAG=%~1"
if "%TAG%"=="" set "TAG=github-address"
for %%I in ("%~dp0..\..") do set "REPO=%%~fI"
set "CTX=%~dp0image-context"
set "TARGET=%REPO%\gebo.apps.parent\gebo.ai.app\target"

echo Building %REPO% into geboai/gebo.ai:%TAG%, branch:
git -C "%REPO%" branch --show-current

pushd "%REPO%" || exit /b 1
call mvn -pl gebo.apps.parent/gebo.ai.app -am -P angular-ui,bootables clean install -DskipTests
if errorlevel 1 (
  popd
  echo ERROR: the Maven build failed
  exit /b 1
)
popd

if exist "%CTX%" rmdir /s /q "%CTX%"
mkdir "%CTX%\config"
copy /Y "%REPO%\dockers\gebo.ai\Dockerfile" "%CTX%\" >nul || exit /b 1
copy /Y "%REPO%\dockers\gebo.ai\config\application.yml" "%CTX%\config\" >nul || exit /b 1
copy /Y "%TARGET%\classes\META-INF\sbom\application.cdx.json" "%CTX%\" >nul || exit /b 1
for %%F in ("%TARGET%\gebo.ai.app-*-bootable.jar") do copy /Y "%%F" "%CTX%\" >nul
if not exist "%CTX%\gebo.ai.app-*-bootable.jar" (
  echo ERROR: no bootable jar in %TARGET%
  exit /b 1
)

docker build --build-arg JAVA_EXTRA_SECURITY_DIR=/opt/gebo.ai -t geboai/gebo.ai:%TAG% "%CTX%"
if errorlevel 1 exit /b 1
rmdir /s /q "%CTX%"
echo.
echo Built geboai/gebo.ai:%TAG%. Start it with GEBO_TAG=%TAG%:
echo   docker compose -f dockers\GitHub\docker-compose.yml up -d
endlocal
