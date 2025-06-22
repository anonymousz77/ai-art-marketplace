# 🎨 AI Art NFT Marketplace

A complete full-stack AI Art NFT Marketplace built with Java Spring Boot, React, Solidity smart contracts, and modern web3 technologies.

## 🚀 Features

- **AI Art Generation**: Google Gemini + Stability AI integration
- **NFT Minting**: ERC-721 smart contracts with IPFS metadata
- **3D Frontend**: React + Three.js + Spline for immersive experience
- **Real-time Updates**: WebSocket integration for live marketplace updates
- **Blockchain Integration**: Web3j + Ethers.js for Ethereum interaction
- **Docker Deployment**: Complete containerized stack
- **CI/CD Pipeline**: GitHub Actions for automated deployment

## 📁 Project Structure

```
~/Desktop/java/
├─ contracts/               → Solidity files + deploy scripts
├─ backend/                 → Spring Boot app
├─ frontend/                → React + Three.js app
├─ docker-compose.yml      → Docker full stack
├─ .github/workflows/ci.yml → GitHub Actions CI/CD
├─ README.md               → Setup & usage instructions
├─ .env.template           → Example env variables
└─ docs/                   → Screenshots, diagrams
```

## 🛠 Tech Stack

### Backend
- **Java 17** + **Spring Boot 3.x**
- **MongoDB** for NFT metadata storage
- **Web3j** for Ethereum interaction
- **IPFS** via Pinata API
- **Google Gemini** + **Stability AI** for art generation
- **JWT** + **OAuth** authentication
- **WebSocket** for real-time updates

### Frontend
- **React 18** + **TypeScript**
- **Three.js** + **@react-three/fiber** for 3D graphics
- **Spline** for interactive 3D scenes
- **Ethers.js** + **Web3-React** for wallet integration
- **Ant Design** for UI components
- **Framer Motion** for animations

### Blockchain
- **Solidity** smart contracts (ERC-721)
- **Hardhat** for development and deployment
- **Alchemy** for Ethereum node access
- **Goerli** testnet deployment

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Git

### 1. Clone & Setup
```bash
git clone <your-repo>
cd java
cp .env.template .env
# Edit .env with your API keys
```

### 2. Start with Docker
```bash
docker-compose up -d
```

### 3. Manual Setup (Alternative)

#### Backend
```bash
cd backend
./mvnw spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm start
```

#### Smart Contracts
```bash
cd contracts
npm install
npx hardhat compile
npx hardhat deploy --network goerli
```

## 🔧 Configuration

### Environment Variables
Copy `.env.template` to `.env` and configure:

- **MongoDB**: Database connection string
- **Pinata**: IPFS API credentials
- **AI APIs**: Gemini + Stability AI keys
- **Blockchain**: Alchemy API + Private key
- **OAuth**: Google credentials

### Smart Contract Deployment
1. Deploy to Goerli testnet
2. Update contract address in backend config
3. Verify contract on Etherscan

## 📱 Usage

### For Artists
1. Connect wallet (MetaMask)
2. Generate AI art with prompts
3. Preview and customize
4. Mint NFT with metadata
5. List on marketplace

### For Collectors
1. Browse 3D gallery
2. View NFT details
3. Purchase with ETH
4. Transfer to wallet

## 🔐 Security

- JWT-based authentication
- Wallet signature verification
- Environment variable protection
- Input validation and sanitization
- Rate limiting on AI APIs

## 🧪 Testing

### Backend Tests
```bash
cd backend
./mvnw test
```

### Smart Contract Tests
```bash
cd contracts
npx hardhat test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## 🚀 Deployment

### Local Development
```bash
docker-compose up -d
```

### Production
- Backend: Deploy to Heroku/Railway
- Frontend: Deploy to Vercel/Netlify
- Smart Contracts: Deploy to Ethereum mainnet

## 📊 API Documentation

### REST Endpoints
- `POST /api/generate` - Generate AI art
- `POST /api/ipfs/pin` - Upload to IPFS
- `POST /api/mint` - Mint NFT
- `GET /api/nfts` - List NFTs
- `PUT /api/nfts/{id}/price` - Set price
- `POST /api/nfts/{id}/buy` - Purchase NFT

### WebSocket Events
- `nft.minted` - New NFT created
- `nft.sold` - NFT purchased
- `nft.price.updated` - Price changed

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📄 License

MIT License - see LICENSE file for details

## 🆘 Support

- Create GitHub issue
- Check documentation in `/docs`
- Review troubleshooting guide

---

**Built with ❤️ using modern web3 technologies** 