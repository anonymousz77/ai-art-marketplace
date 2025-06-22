import React, { useState } from 'react';
import { Card, Input, Button, Space, Typography, message, Image } from 'antd';
import { SendOutlined, WalletOutlined } from '@ant-design/icons';
import useContract from '../hooks/useContract';
import { useWeb3React } from '@web3-react/core';

const { TextArea } = Input;
const { Title, Paragraph } = Typography;

const Generate: React.FC = () => {
  const [prompt, setPrompt] = useState('');
  const [loading, setLoading] = useState(false);
  const [generatedImage, setGeneratedImage] = useState<string | null>(null);
  const [ipfsUri, setIpfsUri] = useState<string | null>(null);
  const contract = useContract();
  const { account } = useWeb3React();

  const handleGenerate = async () => {
    if (!prompt.trim()) {
      message.error('Please enter a prompt');
      return;
    }

    setLoading(true);
    setGeneratedImage(null);
    setIpfsUri(null);

    try {
      const response = await fetch('/api/generate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ prompt }),
      });

      if (!response.ok) {
        throw new Error('Failed to generate art');
      }

      const data = await response.json();
      setGeneratedImage(data.imageUrl);
      setIpfsUri(data.ipfsUri);
      message.success('AI art generated successfully!');
    } catch (error) {
      message.error((error as Error).message);
    } finally {
      setLoading(false);
    }
  };

  const handleMint = async () => {
    if (!contract || !account || !ipfsUri) {
      message.error('Please connect your wallet and generate art first');
      return;
    }

    setLoading(true);
    try {
      const tx = await contract.mintTo(account, ipfsUri);
      await tx.wait();
      message.success('NFT minted successfully!');
      setGeneratedImage(null);
      setIpfsUri(null);
    } catch (error) {
      message.error('Failed to mint NFT');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="generate-page">
      <div className="container">
        <Title level={2}>Generate AI Art</Title>
        <Paragraph>
          Create unique digital art using advanced AI models. Describe what you want to see!
        </Paragraph>
        
        <Card className="generate-card">
          <Space direction="vertical" size="large" style={{ width: '100%' }}>
            {!generatedImage ? (
              <>
                <div>
                  <Title level={4}>Art Prompt</Title>
                  <TextArea
                    rows={4}
                    placeholder="Describe the art you want to create... (e.g., 'A futuristic cityscape with neon lights and flying cars')"
                    value={prompt}
                    onChange={(e) => setPrompt(e.target.value)}
                  />
                </div>
                
                <Button
                  type="primary"
                  size="large"
                  icon={<SendOutlined />}
                  loading={loading}
                  onClick={handleGenerate}
                  disabled={!prompt.trim()}
                >
                  Generate Art
                </Button>
              </>
            ) : (
              <>
                <Title level={4}>Your Generated Art</Title>
                <Image src={generatedImage} alt="Generated AI Art" width="100%" />
                <Space>
                  <Button
                    type="primary"
                    size="large"
                    icon={<WalletOutlined />}
                    loading={loading}
                    onClick={handleMint}
                  >
                    Mint NFT
                  </Button>
                  <Button size="large" onClick={() => setGeneratedImage(null)}>
                    Generate New Art
                  </Button>
                </Space>
              </>
            )}
          </Space>
        </Card>
      </div>
    </div>
  );
};

export default Generate; 