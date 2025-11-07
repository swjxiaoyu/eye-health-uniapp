/**
 * 钱包配置
 * WalletConnect、网络配置等
 */

// WalletConnect Project ID
// 在 uniApp 中，可以：
// 1. 通过环境变量设置（需要在 manifest.json 中配置）
// 2. 或直接在这里设置（仅用于开发测试）
// 注意：如果使用环境变量，需要在项目配置中设置 VITE_WALLETCONNECT_PROJECT_ID

// 默认 Project ID（如果环境变量未设置，使用此值）
// 您可以从 https://cloud.walletconnect.com/ 获取您自己的 Project ID
const DEFAULT_PROJECT_ID = '4744cac4136b8c3cd7d65c4d9c9821ab'

// 尝试从环境变量获取（H5 环境）
let projectId = DEFAULT_PROJECT_ID
// #ifdef H5
try {
  if (typeof process !== 'undefined' && process.env && process.env.VITE_WALLETCONNECT_PROJECT_ID) {
    projectId = process.env.VITE_WALLETCONNECT_PROJECT_ID
  }
} catch (e) {
  // 忽略环境变量获取错误
}
// #endif

export const WALLETCONNECT_PROJECT_ID = projectId

if (!WALLETCONNECT_PROJECT_ID) {
  // 开发环境提示
  console.warn('[wallet] 未检测到 WalletConnect Project ID，WalletConnect 功能将不可用')
  console.warn('[wallet] 请在 wallet-config.js 中设置 WALLETCONNECT_PROJECT_ID 或配置环境变量')
}

// 默认支持的链（用于 WalletConnect）
// 注意：将 Polygon Amoy 测试网放在第一位，确保它是默认链
export const SUPPORTED_CHAINS = [
  {
    id: 80002,
    name: 'Polygon Amoy测试网',
    network: 'polygon-amoy',
    nativeCurrency: { name: 'MATIC', symbol: 'MATIC', decimals: 18 },
    rpcUrls: { default: { http: ['https://rpc-amoy.polygon.technology'] } },
    blockExplorers: {
      default: {
        name: 'Polygonscan',
        url: 'https://amoy.polygonscan.com'
      }
    }
  },
  {
    id: 137,
    name: 'Polygon',
    network: 'polygon',
    nativeCurrency: { name: 'MATIC', symbol: 'MATIC', decimals: 18 },
    rpcUrls: { default: { http: ['https://rpc.ankr.com/polygon'] } }
  },
  {
    id: 1,
    name: 'Ethereum',
    network: 'homestead',
    nativeCurrency: { name: 'Ether', symbol: 'ETH', decimals: 18 },
    rpcUrls: { default: { http: ['https://rpc.ankr.com/eth'] } }
  },
  {
    id: 56,
    name: 'BNB Smart Chain',
    network: 'bsc',
    nativeCurrency: { name: 'BNB', symbol: 'BNB', decimals: 18 },
    rpcUrls: { default: { http: ['https://bsc-dataseed.binance.org/'] } }
  }
]

// 网络配置（用于浏览器钱包切换网络，如 MetaMask）
// 默认使用 Polygon Amoy 测试网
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

