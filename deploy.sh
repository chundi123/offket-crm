#!/bin/bash

# Production Deployment Script
# Usage: ./deploy.sh [build|start|stop|restart|logs]

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if .env.prod exists
if [ ! -f .env.prod ]; then
    echo -e "${RED}Error: .env.prod file not found!${NC}"
    echo "Please copy env.prod.template to .env.prod and fill in your values."
    exit 1
fi

# Load environment variables
export $(cat .env.prod | grep -v '^#' | xargs)

# Functions
build() {
    echo -e "${GREEN}Building application...${NC}"
    mvn clean package -DskipTests
    echo -e "${GREEN}Build completed!${NC}"
}

build_docker() {
    echo -e "${GREEN}Building Docker image...${NC}"
    docker-compose -f docker-compose.prod.yml build
    echo -e "${GREEN}Docker build completed!${NC}"
}

start() {
    echo -e "${GREEN}Starting application...${NC}"
    docker-compose -f docker-compose.prod.yml up -d
    echo -e "${GREEN}Application started!${NC}"
    echo "Check logs with: ./deploy.sh logs"
}

stop() {
    echo -e "${YELLOW}Stopping application...${NC}"
    docker-compose -f docker-compose.prod.yml down
    echo -e "${GREEN}Application stopped!${NC}"
}

restart() {
    echo -e "${YELLOW}Restarting application...${NC}"
    docker-compose -f docker-compose.prod.yml restart
    echo -e "${GREEN}Application restarted!${NC}"
}

logs() {
    docker-compose -f docker-compose.prod.yml logs -f crm
}

status() {
    docker-compose -f docker-compose.prod.yml ps
}

# Main script
case "$1" in
    build)
        build
        ;;
    build-docker)
        build_docker
        ;;
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        restart
        ;;
    logs)
        logs
        ;;
    status)
        status
        ;;
    *)
        echo "Usage: $0 {build|build-docker|start|stop|restart|logs|status}"
        echo ""
        echo "Commands:"
        echo "  build         - Build JAR file (Maven)"
        echo "  build-docker  - Build Docker image"
        echo "  start         - Start application (Docker)"
        echo "  stop          - Stop application"
        echo "  restart       - Restart application"
        echo "  logs          - View application logs"
        echo "  status        - Check application status"
        exit 1
        ;;
esac

