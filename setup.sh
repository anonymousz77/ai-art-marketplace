#!/bin/bash

# AI Art NFT Marketplace Setup Script
# This script sets up the complete full-stack AI Art NFT Marketplace

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if required tools are installed
check_requirements() {
    print_status "Checking system requirements..."
    
    # Check Docker
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    # Check Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    # Check Node.js
    if ! command -v node &> /dev/null; then
        print_warning "Node.js is not installed. Some features may not work."
    fi
    
    # Check Java
    if ! command -v java &> /dev/null; then
        print_warning "Java is not installed. Backend development may not work."
    fi
    
    print_success "System requirements check completed."
}

# Create environment file
setup_environment() {
    print_status "Setting up environment variables..."
    
    if [ ! -f .env ]; then
        if [ -f env.template ]; then
            cp env.template .env
            print_success "Environment file created from template."
            print_warning "Please edit .env file with your API keys before continuing."
        else
            print_error "env.template file not found. Please create .env file manually."
            exit 1
        fi
    else
        print_status "Environment file already exists."
    fi
}

# Deploy smart contracts
deploy_contracts() {
    print_status "Deploying smart contracts..."
    
    if [ -d "contracts" ]; then
        cd contracts
        
        # Install dependencies
        if [ ! -d "node_modules" ]; then
            print_status "Installing contract dependencies..."
            npm install
        fi
        
        # Compile contracts
        print_status "Compiling smart contracts..."
        npx hardhat compile
        
        # Deploy to local network
        print_status "Deploying to local Hardhat network..."
        npx hardhat deploy --network localhost
        
        cd ..
        print_success "Smart contracts deployed successfully."
    else
        print_error "Contracts directory not found."
        exit 1
    fi
}

# Build and start services
start_services() {
    print_status "Starting AI Art NFT Marketplace services..."
    
    # Pull latest images
    print_status "Pulling Docker images..."
    docker-compose pull
    
    # Build images
    print_status "Building Docker images..."
    docker-compose build --no-cache
    
    # Start services
    print_status "Starting services..."
    docker-compose up -d
    
    print_success "Services started successfully."
}

# Wait for services to be ready
wait_for_services() {
    print_status "Waiting for services to be ready..."
    
    # Wait for MongoDB
    print_status "Waiting for MongoDB..."
    until docker-compose exec -T mongodb mongosh --eval "db.runCommand({ping: 1})" > /dev/null 2>&1; do
        sleep 2
    done
    
    # Wait for Backend
    print_status "Waiting for Backend..."
    until curl -f http://localhost:8080/api/health > /dev/null 2>&1; do
        sleep 5
    done
    
    # Wait for Frontend
    print_status "Waiting for Frontend..."
    until curl -f http://localhost:3000 > /dev/null 2>&1; do
        sleep 5
    done
    
    print_success "All services are ready!"
}

# Show service status
show_status() {
    print_status "Service Status:"
    docker-compose ps
    
    echo ""
    print_status "Service URLs:"
    echo "Frontend: http://localhost:3000"
    echo "Backend API: http://localhost:8080/api"
    echo "Backend Health: http://localhost:8080/api/health"
    echo "Swagger UI: http://localhost:8080/api/swagger-ui.html"
    echo "MongoDB: mongodb://localhost:27017"
    echo "Hardhat Node: http://localhost:8545"
    echo "Grafana: http://localhost:3001 (admin/admin)"
    echo "Kibana: http://localhost:5601"
    echo "Prometheus: http://localhost:9090"
}

# Run tests
run_tests() {
    print_status "Running tests..."
    
    # Contract tests
    if [ -d "contracts" ]; then
        print_status "Running smart contract tests..."
        cd contracts
        npm test
        cd ..
    fi
    
    # Backend tests
    if [ -d "backend" ]; then
        print_status "Running backend tests..."
        cd backend
        ./mvnw test
        cd ..
    fi
    
    # Frontend tests
    if [ -d "frontend" ]; then
        print_status "Running frontend tests..."
        cd frontend
        npm test -- --watchAll=false
        cd ..
    fi
    
    print_success "All tests completed."
}

# Stop services
stop_services() {
    print_status "Stopping services..."
    docker-compose down
    print_success "Services stopped."
}

# Clean up
cleanup() {
    print_status "Cleaning up..."
    docker-compose down -v
    docker system prune -f
    print_success "Cleanup completed."
}

# Show logs
show_logs() {
    print_status "Showing service logs..."
    docker-compose logs -f
}

# Main menu
show_menu() {
    echo ""
    echo "AI Art NFT Marketplace Setup"
    echo "============================"
    echo "1. Check requirements"
    echo "2. Setup environment"
    echo "3. Deploy smart contracts"
    echo "4. Start all services"
    echo "5. Run tests"
    echo "6. Show service status"
    echo "7. Show logs"
    echo "8. Stop services"
    echo "9. Cleanup everything"
    echo "10. Full setup (1-6)"
    echo "0. Exit"
    echo ""
    read -p "Select an option: " choice
}

# Main function
main() {
    case $1 in
        "check")
            check_requirements
            ;;
        "env")
            setup_environment
            ;;
        "contracts")
            deploy_contracts
            ;;
        "start")
            start_services
            wait_for_services
            show_status
            ;;
        "test")
            run_tests
            ;;
        "status")
            show_status
            ;;
        "logs")
            show_logs
            ;;
        "stop")
            stop_services
            ;;
        "cleanup")
            cleanup
            ;;
        "full")
            check_requirements
            setup_environment
            deploy_contracts
            start_services
            wait_for_services
            run_tests
            show_status
            ;;
        *)
            # Interactive mode
            while true; do
                show_menu
                case $choice in
                    1)
                        check_requirements
                        ;;
                    2)
                        setup_environment
                        ;;
                    3)
                        deploy_contracts
                        ;;
                    4)
                        start_services
                        wait_for_services
                        show_status
                        ;;
                    5)
                        run_tests
                        ;;
                    6)
                        show_status
                        ;;
                    7)
                        show_logs
                        ;;
                    8)
                        stop_services
                        ;;
                    9)
                        cleanup
                        ;;
                    10)
                        check_requirements
                        setup_environment
                        deploy_contracts
                        start_services
                        wait_for_services
                        run_tests
                        show_status
                        ;;
                    0)
                        print_status "Goodbye!"
                        exit 0
                        ;;
                    *)
                        print_error "Invalid option. Please try again."
                        ;;
                esac
                echo ""
                read -p "Press Enter to continue..."
            done
            ;;
    esac
}

# Check if script is run with arguments
if [ $# -eq 0 ]; then
    main
else
    main "$1"
fi 