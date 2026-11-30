@echo off
setlocal
pushd "%~dp0"
if errorlevel 1 exit /b 1
echo(
echo(   _____   __      __   _____
echo(  / ____^|  \ \    / /  / ____^|
echo( ^| ^|  __    \ \  / /  ^| ^(___
echo( ^| ^| ^|_ ^|    \ \/ /    \___ \
echo( ^| ^|__^| ^|     \  /     ____^) ^|
echo(  \_____^|      \/     ^|_____/
echo(
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\Start-GvsDesktop.ps1"
set "gvsExitCode=%errorlevel%"
if not "%gvsExitCode%"=="0" (
    echo.
    echo O GVS nao foi iniciado. Confira a orientacao acima.
    pause
)
popd
exit /b %gvsExitCode%
