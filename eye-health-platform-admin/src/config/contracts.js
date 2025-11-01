// 合约地址配置 - 已部署到 Polygon Amoy 测试网
export const CONTRACT_ADDRESSES = {
  EyeHealthData: '0x8175B8900bf906DC8499dc7c5c504C3ef4c2c9C4',
  ProductTraceability: '0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4',
  AutoRefund: '0x6cC4cA7C4902A8e5afeF4da6Fc4eA3De598A70c0'
}

// 合约ABI - 从编译后的artifacts导入
import ProductTraceabilityABI from '../contracts/ProductTraceability.json'

export const CONTRACT_ABIS = {
  ProductTraceability: ProductTraceabilityABI.abi || ProductTraceabilityABI
}

// Polygon Amoy 测试网配置
export const NETWORK_CONFIG = {
  chainId: '0x13882', // 80002 的十六进制
  chainName: 'Polygon Amoy Testnet',
  nativeCurrency: {
    name: 'MATIC',
    symbol: 'MATIC',
    decimals: 18
  },
  rpcUrls: ['https://rpc-amoy.polygon.technology/'],
  blockExplorerUrls: ['https://amoy.polygonscan.com/']
}

// 区块浏览器链接
export const getExplorerUrl = (address) => {
  return `https://amoy.polygonscan.com/address/${address}`
}

export const getTransactionUrl = (txHash) => {
  return `https://amoy.polygonscan.com/tx/${txHash}`
}

