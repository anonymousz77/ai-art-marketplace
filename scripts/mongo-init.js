// MongoDB initialization script for AI Art NFT Marketplace
db = db.getSiblingDB('aiart');

// Create collections
db.createCollection('nfts');
db.createCollection('users');

// Create indexes for better performance
db.nfts.createIndex({ "tokenId": 1 }, { unique: true });
db.nfts.createIndex({ "creatorAddress": 1 });
db.nfts.createIndex({ "ownerAddress": 1 });
db.nfts.createIndex({ "isForSale": 1 });
db.nfts.createIndex({ "category": 1 });
db.nfts.createIndex({ "createdAt": -1 });

db.users.createIndex({ "walletAddress": 1 }, { unique: true });
db.users.createIndex({ "email": 1 });

// Insert sample data (optional)
db.nfts.insertOne({
  tokenId: "1",
  contractAddress: "0x0000000000000000000000000000000000000000",
  creatorAddress: "0x0000000000000000000000000000000000000000",
  ownerAddress: "0x0000000000000000000000000000000000000000",
  tokenURI: "ipfs://QmSample",
  transactionHash: "0x0000000000000000000000000000000000000000000000000000000000000000",
  name: "Sample AI Art",
  description: "A sample AI-generated artwork",
  imageUrl: "https://via.placeholder.com/400x400",
  prompt: "A beautiful landscape",
  aiModel: "stability-ai",
  style: "realistic",
  category: "landscape",
  isForSale: false,
  price: "0",
  createdAt: new Date(),
  updatedAt: new Date()
});

print("MongoDB initialization completed successfully!"); 