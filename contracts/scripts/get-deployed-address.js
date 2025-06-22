// Script to get the deployed contract address
const fs = require('fs');
const path = require('path');

async function main() {
    try {
        // Read the deployment artifacts
        const deploymentPath = path.join(__dirname, '../deployed-localhost.json');
        
        if (!fs.existsSync(deploymentPath)) {
            console.error('Deployment file not found. Please deploy the contract first.');
            process.exit(1);
        }
        
        const deployment = JSON.parse(fs.readFileSync(deploymentPath, 'utf8'));
        
        // Get the contract address
        const contractAddress = deployment.AiArtMarketplace;
        
        if (!contractAddress) {
            console.error('Contract address not found in deployment file.');
            process.exit(1);
        }
        
        console.log(contractAddress);
        
    } catch (error) {
        console.error('Error reading deployment address:', error);
        process.exit(1);
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error(error);
        process.exit(1);
    }); 