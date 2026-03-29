#!/bin/bash
# Script de Setup do Ambiente de Desenvolvimento WISELY
# Instala Java 17, Maven e Node.js 20

set -e

echo "==================================="
echo "WISELY - Setup de Ambiente"
echo "==================================="

# Cores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verificar sistema
if ! command -v apt-get &> /dev/null; then
    echo -e "${RED}Erro: Este script é para sistemas Debian/Ubuntu${NC}"
    exit 1
fi

echo -e "${YELLOW}Atualizando pacotes...${NC}"
sudo apt-get update -qq

echo -e "${YELLOW}Instalando Java 17...${NC}"
sudo apt-get install -y -qq openjdk-17-jdk-headless

echo -e "${YELLOW}Instalando Maven...${NC}"
sudo apt-get install -y -qq maven

echo -e "${YELLOW}Instalando Node.js 20...${NC}"
if ! command -v node &> /dev/null; then
    curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
    sudo apt-get install -y -qq nodejs
fi

echo ""
echo -e "${GREEN}===================================${NC}"
echo -e "${GREEN}Instalação concluída!${NC}"
echo -e "${GREEN}===================================${NC}"
echo ""
echo "Versões instaladas:"
echo "  Java: $(java -version 2>&1 | head -1)"
echo "  Maven: $(mvn -version 2>&1 | head -1)"
echo "  Node: $(node --version)"
echo "  npm: $(npm --version)"
echo ""
echo "Para build do backend:"
echo "  cd backend && mvn clean package -DskipTests"
echo ""
echo "Para iniciar o frontend:"
echo "  cd frontend && npm install && npm run dev"
