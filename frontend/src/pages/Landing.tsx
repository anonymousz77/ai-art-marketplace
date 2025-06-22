import React, { useRef, useEffect } from 'react';
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, Text, Float, Environment } from '@react-three/drei';
import { motion } from 'framer-motion-3d';
import { useNavigate } from 'react-router-dom';
import { Button, Typography, Space, Card, Row, Col } from 'antd';
import { 
  RocketOutlined, 
  BulbOutlined, 
  SafetyOutlined, 
  TeamOutlined,
  ArrowRightOutlined 
} from '@ant-design/icons';

const { Title, Paragraph } = Typography;

// 3D Components
const FloatingNFT = ({ position, rotation, scale }: any) => {
  const meshRef = useRef<any>();

  useFrame((state) => {
    if (meshRef.current) {
      meshRef.current.rotation.y += 0.01;
      meshRef.current.position.y = Math.sin(state.clock.elapsedTime) * 0.1;
    }
  });

  return (
    <Float speed={2} rotationIntensity={0.5} floatIntensity={0.5}>
      <mesh ref={meshRef} position={position} rotation={rotation} scale={scale}>
        <boxGeometry args={[1, 1, 0.1]} />
        <meshStandardMaterial color="#6366f1" />
      </mesh>
    </Float>
  );
};

const HeroScene = () => {
  return (
    <Canvas camera={{ position: [0, 0, 5], fov: 75 }}>
      <ambientLight intensity={0.5} />
      <pointLight position={[10, 10, 10]} />
      <Environment preset="sunset" />
      
      <FloatingNFT position={[-2, 0, 0]} rotation={[0, 0, 0]} scale={[1, 1, 1]} />
      <FloatingNFT position={[2, 0, 0]} rotation={[0, Math.PI / 4, 0]} scale={[0.8, 0.8, 0.8]} />
      <FloatingNFT position={[0, 2, 0]} rotation={[0, -Math.PI / 4, 0]} scale={[0.6, 0.6, 0.6]} />
      
      <Text
        position={[0, -2, 0]}
        fontSize={0.5}
        color="#6366f1"
        anchorX="center"
        anchorY="middle"
      >
        AI Art NFT
      </Text>
      
      <OrbitControls enableZoom={false} autoRotate autoRotateSpeed={0.5} />
    </Canvas>
  );
};

// Features Component
const FeatureCard = ({ icon, title, description }: any) => (
  <motion.div
    initial={{ opacity: 0, y: 50 }}
    whileInView={{ opacity: 1, y: 0 }}
    transition={{ duration: 0.6 }}
    viewport={{ once: true }}
  >
    <Card className="feature-card" hoverable>
      <Space direction="vertical" size="large" style={{ width: '100%' }}>
        <div className="feature-icon">
          {icon}
        </div>
        <Title level={4}>{title}</Title>
        <Paragraph>{description}</Paragraph>
      </Space>
    </Card>
  </motion.div>
);

// Landing Page
const Landing: React.FC = () => {
  const navigate = useNavigate();
  const heroRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleScroll = () => {
      if (heroRef.current) {
        const scrolled = window.scrollY;
        const rate = scrolled * -0.5;
        heroRef.current.style.transform = `translateY(${rate}px)`;
      }
    };

    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  const features = [
    {
      icon: <RocketOutlined style={{ fontSize: '2rem', color: '#6366f1' }} />,
      title: 'AI-Powered Generation',
      description: 'Create unique digital art using cutting-edge AI models like Stable Diffusion and DALL-E.'
    },
    {
      icon: <BulbOutlined style={{ fontSize: '2rem', color: '#10b981' }} />,
      title: 'Smart Contracts',
      description: 'Mint your creations as NFTs on Ethereum with automated royalties and marketplace features.'
    },
    {
      icon: <SafetyOutlined style={{ fontSize: '2rem', color: '#f59e0b' }} />,
      title: 'Secure & Decentralized',
      description: 'Your art is stored on IPFS with blockchain verification for true ownership.'
    },
    {
      icon: <TeamOutlined style={{ fontSize: '2rem', color: '#ef4444' }} />,
      title: 'Community Driven',
      description: 'Connect with artists, collectors, and enthusiasts in our vibrant marketplace.'
    }
  ];

  return (
    <div className="landing-page">
      {/* Hero Section */}
      <section className="hero-section" ref={heroRef}>
        <div className="hero-content">
          <motion.div
            initial={{ opacity: 0, y: 50 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.8 }}
          >
            <Title level={1} className="hero-title">
              Create, Mint & Trade
              <br />
              <span className="gradient-text">AI-Generated Art</span>
            </Title>
            <Paragraph className="hero-description">
              The future of digital art is here. Generate unique pieces with AI, 
              mint them as NFTs, and trade in our decentralized marketplace.
            </Paragraph>
            <Space size="large">
              <Button 
                type="primary" 
                size="large" 
                onClick={() => navigate('/generate')}
                icon={<RocketOutlined />}
              >
                Start Creating
              </Button>
              <Button 
                size="large" 
                onClick={() => navigate('/gallery')}
                icon={<ArrowRightOutlined />}
              >
                Explore Gallery
              </Button>
            </Space>
          </motion.div>
        </div>
        <div className="hero-canvas">
          <HeroScene />
        </div>
      </section>

      {/* Features Section */}
      <section className="features-section">
        <div className="container">
          <motion.div
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
            viewport={{ once: true }}
            className="section-header"
          >
            <Title level={2} className="text-center">
              Why Choose AI Art NFT?
            </Title>
            <Paragraph className="text-center">
              Experience the perfect blend of artificial intelligence and blockchain technology
            </Paragraph>
          </motion.div>

          <Row gutter={[32, 32]} className="features-grid">
            {features.map((feature, index) => (
              <Col xs={24} sm={12} lg={6} key={index}>
                <FeatureCard {...feature} />
              </Col>
            ))}
          </Row>
        </div>
      </section>

      {/* Stats Section */}
      <section className="stats-section">
        <div className="container">
          <Row gutter={[32, 32]} className="stats-grid">
            <Col xs={12} sm={6}>
              <motion.div
                initial={{ opacity: 0, scale: 0.5 }}
                whileInView={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.6 }}
                viewport={{ once: true }}
                className="stat-item"
              >
                <Title level={1} className="stat-number">10K+</Title>
                <Paragraph>NFTs Created</Paragraph>
              </motion.div>
            </Col>
            <Col xs={12} sm={6}>
              <motion.div
                initial={{ opacity: 0, scale: 0.5 }}
                whileInView={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.6, delay: 0.1 }}
                viewport={{ once: true }}
                className="stat-item"
              >
                <Title level={1} className="stat-number">5K+</Title>
                <Paragraph>Artists</Paragraph>
              </motion.div>
            </Col>
            <Col xs={12} sm={6}>
              <motion.div
                initial={{ opacity: 0, scale: 0.5 }}
                whileInView={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.6, delay: 0.2 }}
                viewport={{ once: true }}
                className="stat-item"
              >
                <Title level={1} className="stat-number">$2M+</Title>
                <Paragraph>Volume Traded</Paragraph>
              </motion.div>
            </Col>
            <Col xs={12} sm={6}>
              <motion.div
                initial={{ opacity: 0, scale: 0.5 }}
                whileInView={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.6, delay: 0.3 }}
                viewport={{ once: true }}
                className="stat-item"
              >
                <Title level={1} className="stat-number">50K+</Title>
                <Paragraph>Community</Paragraph>
              </motion.div>
            </Col>
          </Row>
        </div>
      </section>

      {/* CTA Section */}
      <section className="cta-section">
        <div className="container">
          <motion.div
            initial={{ opacity: 0, y: 30 }}
            whileInView={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
            viewport={{ once: true }}
            className="cta-content"
          >
            <Title level={2} className="text-center">
              Ready to Create Your First AI Art NFT?
            </Title>
            <Paragraph className="text-center">
              Join thousands of artists and collectors in the future of digital art
            </Paragraph>
            <div className="cta-buttons">
              <Button 
                type="primary" 
                size="large" 
                onClick={() => navigate('/generate')}
                icon={<RocketOutlined />}
              >
                Start Creating Now
              </Button>
            </div>
          </motion.div>
        </div>
      </section>
    </div>
  );
};

export default Landing; 