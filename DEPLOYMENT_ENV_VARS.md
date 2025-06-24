# Deployment Environment Variables Guide

## Required Environment Variables for Render.com Deployment

### Backend Service Environment Variables

#### MongoDB Configuration
- `MONGODB_URI` - Your MongoDB Atlas connection string
  - Format: `mongodb+srv://username:password@cluster.mongodb.net/database?retryWrites=true&w=majority`

#### Blockchain Configuration
- `RPC_URL` - Ethereum RPC URL (Sepolia testnet)
  - Example: `https://eth-sepolia.g.alchemy.com/v2/YOUR_API_KEY`
- `CONTRACT_ADDRESS` - Your deployed smart contract address
  - Example: `0x1234567890abcdef...`
- `PRIVATE_KEY` - Your Ethereum private key (without 0x prefix)
  - Example: `REDACTED_PRIVATE_KEY`

#### AI Services Configuration
- `GEMINI_API_KEY` - Google Gemini API key
  - Example: `REDACTED_GEMINI_API_KEY`
- `STABILITY_API_KEY` - Stability AI API key
  - Example: `REDACTED_STABILITY_API_KEY`

#### IPFS Configuration
- `PINATA_API_KEY` - Pinata API key
  - Example: `REDACTED_PINATA_API_KEY`
- `PINATA_API_SECRET` - Pinata API secret
  - Example: `REDACTED_PINATA_API_SECRET`
- `PINATA_JWT` - Pinata JWT token
  - Example: `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`

#### OAuth Configuration
- `GOOGLE_CLIENT_ID` - Google OAuth client ID
- `GOOGLE_CLIENT_SECRET` - Google OAuth client secret

#### JWT Configuration
- `JWT_SECRET` - Secret key for JWT token signing
  - Example: `REDACTED_JWT_SECRET`

#### Server Configuration
- `SERVER_PORT` - Server port (default: 8080)
- `FRONTEND_URL` - Frontend application URL
  - Example: `https://your-frontend-app.onrender.com`

#### WebSocket Configuration
- `WS_ENDPOINT` - WebSocket endpoint (default: /ws)
- `WS_ALLOWED_ORIGINS` - Allowed origins for WebSocket

### Frontend Service Environment Variables

#### API Configuration
- `REACT_APP_API_URL` - Backend API URL
  - Example: `https://your-backend-app.onrender.com/api`
- `REACT_APP_WS_URL` - WebSocket URL
  - Example: `wss://your-backend-app.onrender.com/ws`

#### Blockchain Configuration
- `REACT_APP_RPC_URL` - Ethereum RPC URL
- `REACT_APP_CONTRACT_ADDRESS` - Smart contract address
- `REACT_APP_CHAIN_ID` - Ethereum chain ID (11155111 for Sepolia)

#### AI Services Configuration
- `REACT_APP_GEMINI_API_KEY` - Google Gemini API key
- `REACT_APP_STABILITY_API_KEY` - Stability AI API key

#### IPFS Configuration
- `REACT_APP_PINATA_API_KEY` - Pinata API key
- `REACT_APP_PINATA_JWT` - Pinata JWT token

## Environment Variables Setup Instructions

1. **Copy all variables above to a text file**
2. **Replace placeholder values with your actual values**
3. **Set these in Render.com dashboard for each service**
4. **Ensure no spaces around the = sign**
5. **Use quotes only if the value contains spaces**

## Security Notes

- Never commit environment variables to version control
- Use strong, unique values for JWT_SECRET
- Rotate API keys regularly
- Use environment-specific values for different deployments 