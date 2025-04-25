@echo off
:: Script d'installation de Java pour Windows

echo Installation de Java sur Windows...
echo.

:: Vérifier si Java est déjà installé
java -version 2>nul
if %errorlevel% equ 0 (
    echo Java est deja installe.
    pause
    exit /b
)

:: Télécharger OpenJDK
echo Téléchargement de OpenJDK...
powershell -Command "Invoke-WebRequest -Uri 'https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.8.1%2B1/OpenJDK17U-jdk_x64_windows_hotspot_17.0.8.1_1.msi' -OutFile 'OpenJDK17.msi'"

:: Installer
echo Installation en cours...
msiexec /i OpenJDK17.msi /quiet

:: Nettoyer
del OpenJDK17.msi

:: Configurer les variables d'environnement
echo Configuration des variables d'environnement...
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-17.0.8.101-hotspot"
setx PATH "%PATH%;%JAVA_HOME%\bin"

echo Installation terminee!
pause