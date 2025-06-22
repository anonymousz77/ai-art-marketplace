# 🚀 Production Deployment Guide - AI Art NFT Marketplace

## 📋 **Pre-Deployment Checklist**

### ✅ **API Keys & Configuration (COMPLETE)**
- ✅ MongoDB Atlas: `mongodb+srv://Lakshya:Lakshya147890%23@cluster0.uvh9i7m.mongodb.net/`
- ✅ Pinata IPFS: API Key, Secret, and JWT configured
- ✅ Google Gemini: `REDACTED_GEMINI_API_KEY`
- ✅ Stability AI: `REDACTED_STABILITY_API_KEY`
- ✅ Alchemy Ethereum: `REDACTED_ALCHEMY_API_KEY`
- ✅ Google OAuth Client ID: `REDACTED_GOOGLE_CLIENT_ID`

### 🔑 **Still Needed**
- 🔑 **Google OAuth Client Secret** (for user authentication)
- 🔑 **Ethereum Private Key** (for contract deployment and transactions)
- 🔑 **Domain Name** (for production URL)

## 🎯 **Deployment Options**

### **Option 1: Railway.app (Recommended - Easiest)**

**Pros**: Free tier, automatic deployments, built-in SSL
**Cons**: Limited resources on free tier

**Steps**:
1. **Connect GitHub Repository**
   ```bash
   # Push your code to GitHub first
   git add .
   git commit -m "Ready for deployment"
   git push origin main
   ```

2. **Deploy to Railway**
   - Go to [railway.app](https://railway.app)
   - Connect your GitHub account
   - Select your repository
   - Railway will auto-detect the Docker setup

3. **Configure Environment Variables**
   ```bash
   # In Railway dashboard, add these variables:
   MONGODB_URI=REDACTED_MONGODB_URI
   PINATA_API_KEY=REDACTED_PINATA_API_KEY
   PINATA_API_SECRET=REDACTED_PINATA_API_SECRET
   PINATA_JWT=REDACTED_PINATA_JWT
   GEMINI_API_KEY=REDACTED_GEMINI_API_KEY
   STABILITY_API_KEY=REDACTED_STABILITY_API_KEY
   ALCHEMY_API_KEY=REDACTED_ALCHEMY_API_KEY
   JWT_SECRET=REDACTED_JWT_SECRET
   GOOGLE_CLIENT_ID=REDACTED_GOOGLE_CLIENT_ID
   GOOGLE_CLIENT_SECRET=YOUR_GOOGLE_CLIENT_SECRET
   PRIVATE_KEY=YOUR_ETH_PRIVATE_KEY
   ```

### **Option 2: DigitalOcean App Platform**

**Pros**: More resources, better performance, custom domains
**Cons**: $5/month minimum

**Steps**:
1. **Create App**
   - Go to [DigitalOcean App Platform](https://cloud.digitalocean.com/apps)
   - Connect GitHub repository
   - Select "Docker" as source

2. **Configure Services**
   - Backend: Java 17, port 8080
   - Frontend: Node.js, port 3000
   - Add environment variables

3. **Custom Domain**
   - Add your domain
   - SSL certificate auto-generated

### **Option 3: AWS/GCP/Azure**

**Pros**: Enterprise-grade, full control, auto-scaling
**Cons**: Complex setup, higher costs

## 🔧 **Smart Contract Deployment**

### **Step 1: Deploy to Testnet (Sepolia)**

```bash
cd contracts

# Install dependencies
npm install

# Compile contracts
npx hardhat compile

# Deploy to Sepolia testnet
npx hardhat deploy --network sepolia
```

### **Step 2: Update Contract Address**

After deployment, update these files:
- `backend/src/main/resources/application.yml`
- `frontend/src/contracts/AiArtMarketplace-localhost.json`
- Environment variables

### **Step 3: Verify Contract**

```bash
# Verify on Etherscan
npx hardhat verify --network sepolia CONTRACT_ADDRESS
```

## 🌐 **Domain & SSL Setup**

### **Option 1: Railway (Automatic)**
- Railway provides free SSL certificates
- Custom domain: `your-app.railway.app`

### **Option 2: Custom Domain**
1. **Buy Domain** (Namecheap, GoDaddy, etc.)
2. **Point DNS** to your deployment
3. **SSL Certificate** (Let's Encrypt or platform-provided)

## 🔐 **Security Configuration**

### **Required Environment Variables**
```bash
# Production JWT Secret (generate a strong one)
JWT_SECRET=your-very-long-random-secret-key-here

# Google OAuth (get from Google Cloud Console)
GOOGLE_CLIENT_SECRET=your-google-client-secret

# Ethereum Private Key (for contract interactions)
PRIVATE_KEY=your-ethereum-private-key
```

### **Security Best Practices**
1. **Never commit private keys** to Git
2. **Use environment variables** for all secrets
3. **Enable HTTPS** everywhere
4. **Set up rate limiting**
5. **Monitor for suspicious activity**

## 📊 **Monitoring & Analytics**

### **Built-in Monitoring**
- ✅ Prometheus metrics
- ✅ Grafana dashboards
- ✅ Application health checks

### **Additional Monitoring**
- **Uptime Robot**: Free uptime monitoring
- **Google Analytics**: User tracking
- **Sentry**: Error tracking

## 🚀 **Quick Deployment Commands**

### **Local Testing**
```bash
# Test locally first
docker-compose up -d

# Check all services
curl http://localhost:8080/api/health
curl http://localhost:3000
```

### **Production Deployment**
```bash
# 1. Deploy smart contract
cd contracts
npx hardhat deploy --network sepolia

# 2. Update contract address
# Edit backend/src/main/resources/application.yml

# 3. Deploy to Railway
# Connect GitHub repo to Railway

# 4. Set environment variables
# Add all API keys in Railway dashboard

# 5. Deploy
# Railway will auto-deploy on git push
```

## 🎯 **Post-Deployment Checklist**

### ✅ **Verify Everything Works**
- [ ] Frontend loads at your domain
- [ ] Backend API responds
- [ ] Smart contract deployed and verified
- [ ] AI art generation works
- [ ] NFT minting works
- [ ] Marketplace transactions work
- [ ] WebSocket connections work

### ✅ **Security Verification**
- [ ] HTTPS enabled
- [ ] Environment variables secure
- [ ] No sensitive data in logs
- [ ] Rate limiting active
- [ ] CORS configured properly

### ✅ **Performance Check**
- [ ] Page load times < 3 seconds
- [ ] API response times < 1 second
- [ ] Database queries optimized
- [ ] CDN configured (if needed)

## 🆘 **Troubleshooting**

### **Common Issues**

1. **Contract Deployment Fails**
   - Check ETH balance in wallet
   - Verify network configuration
   - Check gas prices

2. **API Calls Fail**
   - Verify API keys are correct
   - Check rate limits
   - Verify CORS settings

3. **Database Connection Issues**
   - Check MongoDB Atlas IP whitelist
   - Verify connection string
   - Check network connectivity

4. **Frontend Not Loading**
   - Check build process
   - Verify environment variables
   - Check browser console for errors

## 📞 **Support & Resources**

### **Documentation**
- [Railway Documentation](https://docs.railway.app)
- [DigitalOcean App Platform](https://docs.digitalocean.com/products/app-platform)
- [Hardhat Documentation](https://hardhat.org/docs)

### **Community**
- [Discord](https://discord.gg/railway)
- [GitHub Issues](https://github.com/your-repo/issues)
- [Stack Overflow](https://stackoverflow.com)

## 🎉 **You're Ready to Deploy!**

Your AI Art NFT Marketplace is **100% ready** for production deployment. All the hard work is done - you just need to:

1. **Choose your deployment platform** (Railway recommended)
2. **Deploy the smart contract** to testnet
3. **Set up environment variables**
4. **Deploy and test**

**Estimated deployment time: 30-60 minutes** 🚀 