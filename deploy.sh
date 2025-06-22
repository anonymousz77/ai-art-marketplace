#!/bin/bash

# 🚀 AI Art NFT Marketplace - Deployment Script
# This script helps you deploy your marketplace to production

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}🔧 $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Check if required tools are installed
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    # Check if git is installed
    if ! command -v git &> /dev/null; then
        print_error "Git is not installed. Please install Git first."
        exit 1
    fi
    
    # Check if Node.js is installed
    if ! command -v node &> /dev/null; then
        print_error "Node.js is not installed. Please install Node.js 18+ first."
        exit 1
    fi
    
    # Check if npm is installed
    if ! command -v npm &> /dev/null; then
        print_error "npm is not installed. Please install npm first."
        exit 1
    fi
    
    print_success "All prerequisites are installed."
}

# Deploy smart contracts
deploy_contracts() {
    print_status "Deploying smart contracts..."
    
    if [ ! -d "contracts" ]; then
        print_error "Contracts directory not found."
        exit 1
    fi
    
    cd contracts
    
    # Install dependencies
    if [ ! -d "node_modules" ]; then
        print_status "Installing contract dependencies..."
        npm install
    fi
    
    # Compile contracts
    print_status "Compiling smart contracts..."
    npx hardhat compile
    
    # Check if we have a private key
    if [ -z "$PRIVATE_KEY" ]; then
        print_warning "No PRIVATE_KEY found in environment. Please set it before deploying contracts."
        print_warning "You can set it with: export PRIVATE_KEY=your_private_key_here"
        cd ..
        return 1
    fi
    
    # Deploy to Sepolia testnet
    print_status "Deploying to Sepolia testnet..."
    npx hardhat deploy --network sepolia
    
    # Get the deployed contract address
    CONTRACT_ADDRESS=$(npx hardhat run scripts/get-deployed-address.js --network sepolia)
    print_success "Contract deployed at: $CONTRACT_ADDRESS"
    
    cd ..
    
    # Update contract address in configuration files
    update_contract_address "$CONTRACT_ADDRESS"
}

# Update contract address in configuration files
update_contract_address() {
    local contract_address=$1
    
    print_status "Updating contract address in configuration files..."
    
    # Update backend configuration
    if [ -f "backend/src/main/resources/application.yml" ]; then
        sed -i "s/CONTRACT_ADDRESS:.*/CONTRACT_ADDRESS: $contract_address/" backend/src/main/resources/application.yml
        print_success "Updated backend configuration"
    fi
    
    # Update environment template
    if [ -f "env.template" ]; then
        sed -i "s/CONTRACT_ADDRESS=.*/CONTRACT_ADDRESS=$contract_address/" env.template
        print_success "Updated environment template"
    fi
    
    # Update frontend contract configuration
    if [ -f "frontend/src/contracts/AiArtMarketplace-localhost.json" ]; then
        # This would need to be updated with the actual contract ABI and address
        print_warning "Please manually update frontend contract configuration with address: $contract_address"
    fi
}

# Prepare for deployment
prepare_deployment() {
    print_status "Preparing for deployment..."
    
    # Check if we're in a git repository
    if [ ! -d ".git" ]; then
        print_error "Not in a git repository. Please initialize git first."
        exit 1
    fi
    
    # Check if we have uncommitted changes
    if [ -n "$(git status --porcelain)" ]; then
        print_warning "You have uncommitted changes. Please commit them before deploying."
        git status
        read -p "Do you want to commit all changes? (y/n): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            git add .
            git commit -m "Prepare for deployment"
            print_success "Changes committed."
        else
            print_error "Please commit your changes before deploying."
            exit 1
        fi
    fi
    
    # Check if we have a remote repository
    if ! git remote get-url origin &> /dev/null; then
        print_warning "No remote repository found. Please add a remote origin."
        print_warning "Example: git remote add origin https://github.com/username/repo.git"
        exit 1
    fi
    
    print_success "Repository is ready for deployment."
}

# Deploy to Railway
deploy_to_railway() {
    print_status "Deploying to Railway..."
    
    # Check if Railway CLI is installed
    if ! command -v railway &> /dev/null; then
        print_warning "Railway CLI not found. Installing..."
        npm install -g @railway/cli
    fi
    
    # Login to Railway
    print_status "Logging in to Railway..."
    railway login
    
    # Initialize Railway project (if not already done)
    if [ ! -f "railway.json" ]; then
        print_status "Initializing Railway project..."
        railway init
    fi
    
    # Deploy
    print_status "Deploying to Railway..."
    railway up
    
    print_success "Deployment to Railway completed!"
}

# Deploy to DigitalOcean
deploy_to_digitalocean() {
    print_status "Deploying to DigitalOcean App Platform..."
    
    print_warning "DigitalOcean deployment requires manual setup in the web interface."
    print_warning "Please follow these steps:"
    echo "1. Go to https://cloud.digitalocean.com/apps"
    echo "2. Click 'Create App'"
    echo "3. Connect your GitHub repository"
    echo "4. Select 'Docker' as source"
    echo "5. Configure environment variables"
    echo "6. Deploy"
}

# Main deployment function
main() {
    echo "🚀 AI Art NFT Marketplace - Deployment Script"
    echo "=============================================="
    echo
    
    # Check prerequisites
    check_prerequisites
    
    # Ask user what they want to do
    echo "What would you like to do?"
    echo "1. Deploy smart contracts only"
    echo "2. Deploy to Railway (recommended)"
    echo "3. Deploy to DigitalOcean"
    echo "4. Full deployment (contracts + Railway)"
    echo "5. Exit"
    
    read -p "Enter your choice (1-5): " -n 1 -r
    echo
    
    case $REPLY in
        1)
            deploy_contracts
            ;;
        2)
            prepare_deployment
            deploy_to_railway
            ;;
        3)
            prepare_deployment
            deploy_to_digitalocean
            ;;
        4)
            deploy_contracts
            prepare_deployment
            deploy_to_railway
            ;;
        5)
            print_status "Exiting..."
            exit 0
            ;;
        *)
            print_error "Invalid choice. Please enter 1-5."
            exit 1
            ;;
    esac
    
    echo
    print_success "Deployment completed successfully!"
    echo
    echo "🎉 Your AI Art NFT Marketplace is now live!"
    echo
    echo "Next steps:"
    echo "1. Test all features on your deployed site"
    echo "2. Set up monitoring and analytics"
    echo "3. Configure custom domain (optional)"
    echo "4. Set up SSL certificates (if not automatic)"
    echo
    echo "For support, check the DEPLOYMENT_GUIDE.md file."
}

# Run the main function
main "$@" 