@echo off
setlocal
title Update Rimehold
set "URL=https://github.com/dragonrider9012/SkyCraft/releases/download/latest-build/rimehold.jar"
set "MODS=%APPDATA%\.minecraft\mods"
rem If this file is inside a folder named mods, update that folder instead.
for %%I in ("%~dp0.") do if /i "%%~nxI"=="mods" set "MODS=%%~fI"
set "NEW=%TEMP%\rimehold-download.jar"

if not exist "%MODS%" mkdir "%MODS%"
echo Downloading the newest Rimehold build...
curl.exe -fL --retry 2 -o "%NEW%" "%URL%"
if errorlevel 1 (
  echo.
  echo The download failed. Your current version was not changed.
  goto end
)
del /q "%MODS%\rimehold*.jar" 2>nul
if exist "%MODS%\rimehold*.jar" (
  echo.
  echo Could not replace the old version. Close Minecraft and run this again.
  goto end
)
move /y "%NEW%" "%MODS%\rimehold.jar" >nul
if errorlevel 1 (
  echo.
  echo Could not save the new version to %MODS%
  goto end
)
echo.
echo Done. Rimehold is up to date in:
echo %MODS%
if not exist "%MODS%\fabric-api*.jar" (
  echo.
  echo Note: I could not find Fabric API in that folder. Rimehold needs it.
)
:end
echo.
pause
