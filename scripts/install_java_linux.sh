#!/bin/bash

# Fonction pour installer Java sur Linux
install_linux() {
    echo "Installation de Java sur Linux..."
    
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
    echo "Installation de Java sur Mac..."
    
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

echo "Installation Java terminée!"