const { ethers } = require("hardhat");
const path = require("path");

async function main() {
  console.log("🚀 Deploying AI Art NFT Marketplace...");

  // Get the deployer
  const [deployer] = await ethers.getSigners();
  console.log("Deploying contracts with the account:", deployer.address);

  // Get the contract factory
  const AiArtMarketplace = await ethers.getContractFactory("AiArtMarketplace", deployer);
  
  // Deploy the contract
  const aiArtMarketplace = await AiArtMarketplace.deploy();
  
  // Wait for deployment to finish
  await aiArtMarketplace.waitForDeployment();

  console.log("✅ AI Art NFT Marketplace deployed to:", aiArtMarketplace.target);
  
  // Log deployment info
  const network = await ethers.provider.getNetwork();
  console.log("📋 Deployment Details:");
  console.log("   Network:", network.name);
  console.log("   Chain ID:", network.chainId);
  console.log("   Contract Address:", aiArtMarketplace.target);
  console.log("   Deployer:", await aiArtMarketplace.runner.getAddress());
  
  // Save deployment info to file
  const fs = require("fs");
  const deploymentInfo = {
    network: network.name,
    chainId: network.chainId.toString(),
    contractAddress: aiArtMarketplace.target,
    deployer: await aiArtMarketplace.runner.getAddress(),
    deployedAt: new Date().toISOString(),
    contractName: "AiArtMarketplace"
  };
  
  fs.writeFileSync(
    `deployed-${network.name}.json`,
    JSON.stringify(deploymentInfo, null, 2)
  );
  
  // Export ABI and address for frontend/backend
  const artifact = require("../artifacts/contracts/AiArtMarketplace.sol/AiArtMarketplace.json");
  const exportObj = {
    address: aiArtMarketplace.target,
    abi: artifact.abi,
    network: network.name,
    chainId: network.chainId.toString()
  };
  // Frontend
  const frontendDir = path.resolve(__dirname, '../../frontend/src/contracts');
  if (!fs.existsSync(frontendDir)) fs.mkdirSync(frontendDir, { recursive: true });
  fs.writeFileSync(
    path.join(frontendDir, `AiArtMarketplace-${network.name}.json`),
    JSON.stringify(exportObj, null, 2)
  );
  // Backend
  const backendDir = path.resolve(__dirname, '../../backend/src/main/resources/contracts');
  if (!fs.existsSync(backendDir)) fs.mkdirSync(backendDir, { recursive: true });
  fs.writeFileSync(
    path.join(backendDir, `AiArtMarketplace-${network.name}.json`),
    JSON.stringify(exportObj, null, 2)
  );
  
  console.log("💾 Deployment info saved to:", `deployed-${network.name}.json`);
  
  // Verify contract on Etherscan (if not localhost)
  if (network.chainId !== 1337 && network.chainId !== 31337) {
    console.log("🔍 Verifying contract on Etherscan...");
    try {
      await aiArtMarketplace.deployTransaction.wait(6); // Wait for 6 confirmations
      await hre.run("verify:verify", {
        address: aiArtMarketplace.target,
        constructorArguments: [],
      });
      console.log("✅ Contract verified on Etherscan");
    } catch (error) {
      console.log("⚠️  Contract verification failed:", error.message);
    }
  }
  
  console.log("🎉 Deployment completed successfully!");
}

// Handle errors
main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error("❌ Deployment failed:", error);
    process.exit(1);
  }); 