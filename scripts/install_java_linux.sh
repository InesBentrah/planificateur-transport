#!/bin/bash

# Function to check Java version
check_java_version() {
    if command -v java &> /dev/null; then
        # Extract Java version
        java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
        major_version=$(echo $java_version | cut -d'.' -f1)
        
        echo "Version de Java actuelle : $java_version (Major: $major_version)"
        
        # Check if version is < 17
        if [[ "$major_version" =~ ^[0-9]+$ ]] && [ "$major_version" -lt 17 ]; then
            echo "La version de Java est inférieure à 17. Mise à niveau nécessaire."
            return 1  # Needs upgrade
        elif [[ "$major_version" =~ ^[0-9]+$ ]] && [ "$major_version" -ge 17 ]; then
            echo "La version de Java est suffisante (>= 17). Aucune mise à niveau nécessaire."
            return 0  # No upgrade needed
        else
            echo "Impossible de déterminer la version de Java de manière fiable. Tentative d'installation."
            return 1  # Assume upgrade needed
        fi
    else
        echo "Java n'est pas installé. Installation nécessaire."
        return 1  # Needs installation
    fi
}

# Fonction pour installer Java sur Linux
install_linux() {
    echo "Vérification de l'installation de Java sur Linux..."
    
    # Check if Java needs upgrade
    if check_java_version; then
        return 0  # Exit if no upgrade needed
    fi
    
    echo "Installation/Upgrade de Java sur Linux..."
    
    # Détection de la distribution
    if [ -f /etc/debian_version ]; then
        # Debian/Ubuntu
        sudo apt update
        sudo apt install -y openjdk-17-jdk
    elif [ -f /etc/redhat-release ]; then
        # RedHat/CentOS
        sudo yum install -y java-17-openjdk-devel
    elif [ -f /etc/arch-release ]; then
        # Arch Linux
        sudo pacman -Syu --noconfirm jdk-openjdk
    else
        echo "Distribution non reconnue. Installation manuelle requise."
        exit 1
    fi
    
    # Vérification de l'installation
    java -version
    javac -version
}

# Fonction pour installer Java sur Mac
install_mac() {
    echo "Vérification de l'installation de Java sur Mac..."
    
    # Check if Java needs upgrade
    if check_java_version; then
        return 0  # Exit if no upgrade needed
    fi
    
    echo "Installation/Upgrade de Java sur Mac..."
    
    # Vérification de Homebrew
    if ! command -v brew &> /dev/null; then
        echo "Homebrew n'est pas installé. Installation en cours..."
        /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
    fi
    
    # Installation avec Homebrew
    brew update
    brew install --cask temurin
    
    # Configuration des variables d'environnement
    echo 'export JAVA_HOME=$(/usr/libexec/java_home)' >> ~/.zshrc
    echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc
    source ~/.zshrc
    
    # Vérification
    java -version
}

# Détection du système d'exploitation
case "$(uname -s)" in
    Linux*)     install_linux;;
    Darwin*)    install_mac;;
    *)          echo "Système non supporté: $(uname -s)"
                exit 1
esac

echo "Java a été installé avec succès !"

# Lancement de l'application Java si elle est dans le même répertoire
echo "Recherche d'un fichier JAR dans le répertoire courant..."
jar_file=$(find . -maxdepth 1 -name "*.jar" -type f | head -1)

if [ -n "$jar_file" ]; then
    echo "Lancement de l'application Java : $jar_file avec arguments : $@"
    java -jar "$jar_file" $@
else
    echo "Aucun fichier JAR trouvé dans le répertoire courant."
fi