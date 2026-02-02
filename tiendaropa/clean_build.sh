#!/bin/bash

# Script para limpiar completamente el proyecto Android
# Uso: ./clean_build.sh

echo "=================================================="
echo "   Limpieza Completa del Proyecto Android"
echo "=================================================="

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}1. Deteniendo Gradle daemon...${NC}"
./gradlew --stop

echo -e "${YELLOW}2. Limpiando builds...${NC}"
./gradlew clean

echo -e "${YELLOW}3. Eliminando directorios de build...${NC}"
rm -rf app/build
rm -rf build
rm -rf .gradle

echo -e "${YELLOW}4. Eliminando caché de Android Studio...${NC}"
rm -rf .idea
rm -rf *.iml
rm -rf app/*.iml

echo -e "${YELLOW}5. Limpiando archivos temporales...${NC}"
find . -name "*.DS_Store" -type f -delete
find . -name "*~" -type f -delete

echo -e "${GREEN}✅ Limpieza completa exitosa!${NC}"
echo ""
echo "Próximos pasos recomendados:"
echo "  1. Abrir Android Studio"
echo "  2. File -> Invalidate Caches / Restart"
echo "  3. Build -> Clean Project"
echo "  4. Build -> Rebuild Project"
echo ""
echo "O desde línea de comandos:"
echo "  ./gradlew clean"
echo "  ./gradlew assembleDebug"
echo ""
