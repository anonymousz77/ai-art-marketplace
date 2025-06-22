# Project Architecture Overview

This project is a full-stack AI Art NFT Marketplace with the following components:

- **contracts/**: Solidity smart contracts (ERC-721) deployed via Hardhat
- **backend/**: Java Spring Boot API, connects to MongoDB, IPFS, AI APIs, and Ethereum
- **frontend/**: React + Three.js app, connects to backend and smart contracts

## System Diagram

```mermaid
graph TD
  User["User"]
  Frontend["Frontend (React, Three.js)"]
  Backend["Backend (Spring Boot)"]
  MongoDB["MongoDB"]
  IPFS["IPFS (Pinata)"]
  AI["AI APIs (Gemini, Stability)"]
  Blockchain["Ethereum (ERC-721)"]
  Contracts["Smart Contracts"]

  User --> Frontend
  Frontend --> Backend
  Frontend --> Blockchain
  Backend --> MongoDB
  Backend --> IPFS
  Backend --> AI
  Backend --> Blockchain
  Blockchain --> Contracts
```

---

Add screenshots and further diagrams here as the project evolves. 
