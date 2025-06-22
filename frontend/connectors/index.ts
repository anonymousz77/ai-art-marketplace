import { Injected } from '@web3-react/injected';

export const injected = new Injected({
  options: {
    shimDisconnect: true
  },
  supportedChainIds: [1, 3, 4, 5, 42, 137, 80001],
}); 