# 🚀 Quick Start Guide - AI Art NFT Marketplace

## ⚡ Get Started in 5 Minutes

### 1. **Setup Environment**
```bash
# Copy environment template
cp env.template .env

# Edit .env with your API keys (optional for demo)
# The template already includes working API keys for testing
```

### 2. **Start Everything with Docker**
```bash
# Start the complete stack
docker-compose up -d

# Or use the setup script
./setup.sh
```

### 3. **Access Your Marketplace**
- **Frontend**: http://localhost:3000
- **Backend API**: http://localhost:8080/api
- **API Health**: http://localhost:8080/api/health
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **MongoDB**: mongodb://localhost:27017
- **Hardhat Node**: http://localhost:8545
- **Grafana**: http://localhost:3001 (admin/admin)
- **Kibana**: http://localhost:5601

## 🎯 **What You Can Do Right Now**

### For Artists:
1. **Generate AI Art**: Use prompts to create unique pieces
2. **Mint NFTs**: Convert your art to blockchain tokens
3. **List for Sale**: Set prices and list in marketplace
4. **Earn Royalties**: Get 10% on all future sales

### For Collectors:
1. **Browse Gallery**: Explore 3D NFT gallery
2. **Purchase NFTs**: Buy with ETH
3. **View Details**: See metadata and transaction history
4. **Transfer**: Move NFTs to your wallet

## 🔧 **Key Features Working**

✅ **AI Art Generation** - Google Gemini + Stability AI  
✅ **NFT Minting** - ERC-721 smart contracts  
✅ **IPFS Storage** - Decentralized metadata storage  
✅ **3D Frontend** - Three.js + Framer Motion  
✅ **Web3 Integration** - MetaMask wallet connection  
✅ **Real-time Updates** - WebSocket notifications  
✅ **Marketplace** - Buy/sell with royalties  
✅ **Docker Stack** - Complete containerized deployment  

## 🛠 **Development Commands**

### Backend Development:
```bash
cd backend
./mvnw spring-boot:run
```

### Frontend Development:
```bash
cd frontend
npm install
npm start
```

### Smart Contract Development:
```bash
cd contracts
npm install
npx hardhat compile
npx hardhat test
npx hardhat deploy --network localhost
```

## 🔍 **Troubleshooting**

### If services don't start:
```bash
# Check logs
docker-compose logs

# Restart services
docker-compose down
docker-compose up -d

# Check health
curl http://localhost:8080/api/health
```

### If frontend doesn't load:
```bash
# Check if backend is running
curl http://localhost:8080/api/health

# Check frontend logs
docker-compose logs frontend
```

## 📊 **Monitoring**

- **Grafana**: http://localhost:3001 (admin/admin)
- **Prometheus**: http://localhost:9090
- **Kibana**: http://localhost:5601

## 🎉 **You're Ready!**

Your AI Art NFT Marketplace is now running with:
- ✅ Complete backend API
- ✅ 3D frontend interface
- ✅ Smart contract integration
- ✅ AI art generation
- ✅ IPFS storage
- ✅ Real-time updates
- ✅ Production-ready deployment

**Start creating and trading AI-generated NFTs!** 🎨✨ 