#!/bin/bash
# Script para resetar e reiniciar o backend corretamente

echo "=== Resetando ambiente WISELY Library ==="

# Matar processo na porta 8080 se existir
echo "Liberando porta 8080..."
fuser -k 8080/tcp 2>/dev/null
sleep 2

# Rebuild do projeto
echo "Recompilando projeto..."
cd "$(dirname "$0")"
mvn clean package -DskipTests -q

if [ $? -ne 0 ]; then
    echo "ERRO: Falha na compilação"
    exit 1
fi

# Iniciar backend
echo "Iniciando backend..."
java -jar target/wisely-library-1.0.0.jar &
PID=$!

# Aguardar inicialização
echo "Aguardando inicialização (20s)..."
sleep 20

# Verificar se está rodando
if curl -s http://localhost:8080/actuator/health | grep -q "UP"; then
    echo ""
    echo "=== BACKEND PRONTO ==="
    echo "URL: http://localhost:8080"
    echo "Swagger: http://localhost:8080/swagger-ui.html"
    echo "Health: http://localhost:8080/actuator/health"
    echo ""
    echo "Credenciais de teste:"
    echo "  Username: admin"
    echo "  Password: admin123"
    echo ""
    echo "PID: $PID"
    echo "Para parar: kill $PID"
else
    echo "ERRO: Backend não respondeu"
    kill $PID 2>/dev/null
    exit 1
fi
