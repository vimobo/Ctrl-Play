#!/bin/bash

echo ""
echo "===================================="
echo "GRUPO CTRL+PLAY - FloraTrack"
echo "Java 17 + Maven 3.9"
echo "===================================="
echo ""

# Verificar Java 17 (usa JAVA_HOME si está configurado)
if [ -z "$JAVA_HOME" ]; then
  echo "JAVA_HOME no está configurado. Asegúrate de tener Java 17 instalado."
else
  export PATH="$JAVA_HOME/bin:$PATH"
fi
echo "Verificando Java..."
java -version
echo ""

# Función para iniciar backend
start_backend() {
  echo "FloraTrack - Iniciando Backend..."
  echo "Directorio: $(pwd)"
  echo ""

  cd backend

  echo "Compilando y ejecutando Spring Boot (Java 17)..."
  echo "Backend disponible en: http://localhost:8080"
  echo "Consola H2 en: http://localhost:8080/h2-console"
  echo ""

  mvn spring-boot:run
}

# Función para iniciar frontend
start_frontend() {
  echo "FloraTrack - Iniciando Frontend..."
  echo "Directorio: $(pwd)"
  echo ""

  cd frontend

  if [ ! -d "node_modules" ]; then
    echo "Instalando dependencias..."
    npm install
    echo ""
  fi

  echo "Iniciando servidor Angular..."
  echo "Frontend disponible en: http://localhost:4200"
  echo ""

  ng serve --open
}

# Función para iniciar ambos
start_both() {
  echo "Iniciando Backend en background..."
  start_backend &
  BACKEND_PID=$!

  sleep 3

  echo "Iniciando Frontend..."
  start_frontend
}

# Verificar argumento
case "$1" in
  "backend")
    start_backend
    ;;
  "frontend")
    start_frontend
    ;;
  "")
    start_both
    ;;
  *)
    echo "Uso: ./start.sh [backend|frontend]"
    echo ""
    echo "Ejemplos:"
    echo "  ./start.sh backend   - Inicia solo Backend"
    echo "  ./start.sh frontend  - Inicia solo Frontend"
    echo "  ./start.sh           - Inicia ambos (Backend en background)"
    echo ""
    exit 1
    ;;
esac
