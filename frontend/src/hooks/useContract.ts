import { useMemo } from 'react';
import { ethers } from 'ethers';
import { useWeb3React } from '@web3-react/core';
import contractAbi from '../contracts/AiArtMarketplace-localhost.json';

const useContract = () => {
  const { library, active, chainId } = useWeb3React();

  const contract = useMemo(() => {
    if (!active || !library || !contractAbi.address) {
      return null;
    }

    const signer = library.getSigner();
    return new ethers.Contract(contractAbi.address, contractAbi.abi, signer);
  }, [library, active, chainId]);

  return contract;
};

export default useContract; 