import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { Web3ReactProvider } from '@web3-react/core';
import { Web3Provider } from '@ethersproject/providers';
import { QueryClient, QueryClientProvider } from 'react-query';
import { Toaster } from 'react-hot-toast';
import { ConfigProvider } from 'antd';

// Pages
import Landing from './pages/Landing';
import Generate from './pages/Generate';
import Gallery from './pages/Gallery';
import Profile from './pages/Profile';
import NFTDetail from './pages/NFTDetail';

// Components
import Layout from './components/Layout';
import Web3Connector from './components/Web3Connector';

// Styles
import './styles/globals.css';
import 'antd/dist/reset.css';

// Web3 Provider
function getLibrary(provider: any) {
  const library = new Web3Provider(provider);
  library.pollingInterval = 12000;
  return library;
}

// React Query Client
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

// Ant Design Theme
const theme = {
  token: {
    colorPrimary: '#6366f1',
    colorSuccess: '#10b981',
    colorWarning: '#f59e0b',
    colorError: '#ef4444',
    colorInfo: '#3b82f6',
    borderRadius: 8,
    fontFamily: 'Inter, -apple-system, BlinkMacSystemFont, sans-serif',
  },
};

function App() {
  return (
    <Web3ReactProvider getLibrary={getLibrary}>
      <QueryClientProvider client={queryClient}>
        <ConfigProvider theme={theme}>
          <Router>
            <div className="App">
              <Web3Connector />
              <Layout>
                <Routes>
                  <Route path="/" element={<Landing />} />
                  <Route path="/generate" element={<Generate />} />
                  <Route path="/gallery" element={<Gallery />} />
                  <Route path="/profile" element={<Profile />} />
                  <Route path="/nft/:id" element={<NFTDetail />} />
                </Routes>
              </Layout>
              <Toaster
                position="top-right"
                toastOptions={{
                  duration: 4000,
                  style: {
                    background: '#363636',
                    color: '#fff',
                  },
                }}
              />
            </div>
          </Router>
        </ConfigProvider>
      </QueryClientProvider>
    </Web3ReactProvider>
  );
}

export default App; 