@echo off
setlocal enabledelayedexpansion

:: Check Java version function
call :check_java_version
if %errorlevel% equ 1 (
    echo Installation/Upgrade de Java sur Windows...
    call :install_windows
    
    echo.
    echo Java a ete installe avec succes, mais vous devez redemarrer
    echo votre invite de commande pour utiliser la nouvelle installation.
    echo.
    echo Options:
    echo 1. Fermer cette fenetre et relancer le script
    echo 2. Continuer avec l'execution directe en utilisant le chemin complet de Java
    echo.
    
    choice /C 12 /M "Que voulez-vous faire"
    if errorlevel 2 goto :direct_execution
    if errorlevel 1 goto :end
) else (
    echo Version de Java suffisante.
)

:: Regular JAR search and execution
:normal_execution
echo Recherche d'un fichier JAR dans le repertoire courant...
set "found_jar=false"
for %%F in (*.jar) do (
    set "found_jar=true"
    set "jar_file=%%F"
    echo Fichier JAR trouve: %%F
    goto :process_jar
)

if "%found_jar%"=="false" (
    echo Aucun fichier JAR trouve dans le repertoire courant.
    goto :end
)

:process_jar
echo.
echo Lancement de l'application Java : !jar_file! avec arguments : %*
java -jar "!jar_file!" %*
goto :end

:: Direct execution with full path after installation
:direct_execution
echo Recherche d'un fichier JAR pour execution directe...
set "found_jar=false"
for %%F in (*.jar) do (
    set "found_jar=true"
    set "jar_file=%%F"
    echo Fichier JAR trouve: %%F
    goto :direct_process_jar
)

if "%found_jar%"=="false" (
    echo Aucun fichier JAR trouve dans le repertoire courant.
    goto :end
)

:direct_process_jar
echo.
echo Lancement direct de l'application Java : !jar_file! avec arguments : %*
"C:\Program Files\Java\jdk-21\bin\java.exe" -jar "!jar_file!" %*
goto :end














:: Nos fonctions

:check_java_version
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Java n'est pas installe. Installation necessaire.
    exit /b 1
)

for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
)

set JAVA_VERSION=!JAVA_VERSION:"=!
for /f "tokens=1 delims=." %%a in ("!JAVA_VERSION!") do (
    set JAVA_MAJOR=%%a
)

echo Version de Java actuelle : !JAVA_VERSION! (Major: !JAVA_MAJOR!)

if !JAVA_MAJOR! LSS 17 (
    echo La version de Java est inferieure a 17. Mise a niveau necessaire.
    exit /b 1
) else (
    echo La version de Java est suffisante ^>= 17. Aucune mise a niveau necessaire.
    exit /b 0
)

:install_windows
echo Telechargement de Java 21...
curl -L -o java_installer.exe https://download.oracle.com/java/21/latest/jdk-21_windows-x64_bin.exe

if not exist java_installer.exe (
    echo ERREUR: Impossible de telecharger Java 21.
    echo Verifiez votre connexion internet ou le lien de telechargement.
    goto :end
)

echo Installation de Java 21...
start /wait java_installer.exe /s
if %errorlevel% neq 0 (
    echo ERREUR: L'installation de Java 21 a echoue.
    del java_installer.exe
    goto :end
)

del java_installer.exe
echo Java 21 a ete installe avec succes.
exit /b 0

:end
echo.
echo Script termine. Appuyez sur une touche pour fermer...
pause
exit