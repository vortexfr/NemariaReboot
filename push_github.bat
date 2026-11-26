@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

set "REMOTE_URL=https://github.com/vortexfr/NemariaReboot.git"

where git >nul 2>nul
if errorlevel 1 (
    echo Git est introuvable. Installe Git puis relance ce fichier.
    pause
    exit /b 1
)

if not exist ".git" git init
if errorlevel 1 goto :error

set "GIT_USER_NAME="
for /f "delims=" %%A in ('git config user.name 2^>nul') do set "GIT_USER_NAME=%%A"
if not defined GIT_USER_NAME (
    set /p "GIT_USER_NAME=Nom a afficher sur les commits Git : "
    if not defined GIT_USER_NAME goto :error
    git config user.name "!GIT_USER_NAME!"
    if errorlevel 1 goto :error
)

set "GIT_USER_EMAIL="
for /f "delims=" %%A in ('git config user.email 2^>nul') do set "GIT_USER_EMAIL=%%A"
if not defined GIT_USER_EMAIL (
    set /p "GIT_USER_EMAIL=Adresse e-mail associee a GitHub : "
    if not defined GIT_USER_EMAIL goto :error
    git config user.email "!GIT_USER_EMAIL!"
    if errorlevel 1 goto :error
)

if not exist "README.md" (
    >"README.md" echo # NemariaReboot
)

if exist ".git\index.lock" del /f /q ".git\index.lock" >nul 2>nul

git add -A
if errorlevel 1 goto :error

git diff --cached --quiet
if errorlevel 1 (
    git commit -m "Update Nemaria"
    if errorlevel 1 goto :error
) else (
    echo Aucun nouveau changement a enregistrer.
)

git branch -M main
if errorlevel 1 goto :error

git remote get-url origin >nul 2>nul
if errorlevel 1 (
    git remote add origin "%REMOTE_URL%"
) else (
    git remote set-url origin "%REMOTE_URL%"
)
if errorlevel 1 goto :error

git push -u origin main
if errorlevel 1 goto :error

echo.
echo Envoi termine vers %REMOTE_URL%
pause
exit /b 0

:error
echo.
echo Une etape a echoue. Lis le message Git ci-dessus avant de relancer.
pause
exit /b 1
