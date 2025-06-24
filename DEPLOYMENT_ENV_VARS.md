# Deployment Environment Variables Guide

## Required Environment Variables for Render.com Deployment

### Backend Service Environment Variables

#### MongoDB Configuration
- `MONGODB_URI` - Your MongoDB Atlas connection string
  - **Value**: `REDACTED_MONGODB_URI`

#### Blockchain Configuration
- `RPC_URL` - Ethereum RPC URL (Sepolia testnet)
  - **Value**: `https://eth-sepolia.g.alchemy.com/v2/REDACTED_ALCHEMY_API_KEY`
- `CONTRACT_ADDRESS` - Your deployed smart contract address
  - **✅ DEPLOYED**: `0x5D62c21d2E5773E32F46368f9416D5D0B0c6887A`
- `PRIVATE_KEY` - Your Ethereum private key (without 0x prefix)
  - **Value**: `REDACTED_PRIVATE_KEY`

#### AI Services Configuration
- `GEMINI_API_KEY` - Google Gemini API key
  - **Value**: `REDACTED_GEMINI_API_KEY`
- `STABILITY_API_KEY` - Stability AI API key
  - **Value**: `REDACTED_STABILITY_API_KEY`

#### IPFS Configuration
- `PINATA_API_KEY` - Pinata API key
  - **Value**: `REDACTED_PINATA_API_KEY`
- `PINATA_API_SECRET` - Pinata API secret
  - **Value**: `REDACTED_PINATA_API_SECRET`
- `PINATA_JWT` - Pinata JWT token
  - **Value**: `REDACTED_PINATA_JWT`

#### OAuth Configuration
- `GOOGLE_CLIENT_ID` - Google OAuth client ID
  - **Value**: `REDACTED_GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET` - Google OAuth client secret
  - **Value**: `REDACTED_GOOGLE_CLIENT_SECRET`

#### JWT Configuration
- `JWT_SECRET` - Secret key for JWT token signing
  - **Value**: `REDACTED_JWT_SECRET`

#### Server Configuration
- `SERVER_PORT` - Server port (default: 8080)
  - **Value**: `8080`
- `FRONTEND_URL` - Frontend application URL
  - **Value**: Will be set to your Render frontend URL after deployment

#### WebSocket Configuration
- `WS_ENDPOINT` - WebSocket endpoint (default: /ws)
  - **Value**: `/ws`
- `WS_ALLOWED_ORIGINS` - Allowed origins for WebSocket
  - **Value**: Will be set to your Render frontend URL after deployment

### Frontend Service Environment Variables

#### API Configuration
- `REACT_APP_API_URL` - Backend API URL
  - **Value**: Will be set to your Render backend URL + `/api`
- `REACT_APP_WS_URL` - WebSocket URL
  - **Value**: Will be set to your Render backend URL with `wss://`

#### Blockchain Configuration
- `REACT_APP_RPC_URL` - Ethereum RPC URL
  - **Value**: `https://eth-sepolia.g.alchemy.com/v2/REDACTED_ALCHEMY_API_KEY`
- `REACT_APP_CONTRACT_ADDRESS` - Smart contract address
  - **✅ DEPLOYED**: `0x5D62c21d2E5773E32F46368f9416D5D0B0c6887A`
- `REACT_APP_CHAIN_ID` - Ethereum chain ID (11155111 for Sepolia)
  - **Value**: `11155111`

#### AI Services Configuration
- `REACT_APP_GEMINI_API_KEY` - Google Gemini API key
  - **Value**: `REDACTED_GEMINI_API_KEY`
- `REACT_APP_STABILITY_API_KEY` - Stability AI API key
  - **Value**: `REDACTED_STABILITY_API_KEY`

#### IPFS Configuration
- `REACT_APP_PINATA_API_KEY` - Pinata API key
  - **Value**: `REDACTED_PINATA_API_KEY`
- `REACT_APP_PINATA_JWT` - Pinata JWT token
  - **Value**: `REDACTED_PINATA_JWT`

## ✅ All Requirements Met!

Your smart contract has been successfully deployed to Sepolia testnet:
- **Contract Address**: `0x5D62c21d2E5773E32F46368f9416D5D0B0c6887A`
- **Network**: Sepolia (Chain ID: 11155111)
- **Deployer**: `0x9e97B5B2016Fb7aFaAc97132280DFe541eF335bE`

## Environment Variables Setup Instructions

1. **✅ Smart contract deployed** - Contract address: `0x5D62c21d2E5773E32F46368f9416D5D0B0c6887A`
2. **Copy all variables above to Render.com dashboard** for each service
3. **All values are ready** - No placeholders to replace
4. **Ensure no spaces around the = sign**
5. **Use quotes only if the value contains spaces**

## Security Notes

- Never commit environment variables to version control
- Use strong, unique values for JWT_SECRET
- Rotate API keys regularly
- Use environment-specific values for different deployments 