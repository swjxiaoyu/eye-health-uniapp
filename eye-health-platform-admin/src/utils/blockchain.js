/**
 * 区块链工具函数
 * 用于与智能合约交互
 */

import { ethers } from 'ethers'
import { CONTRACT_ADDRESSES, CONTRACT_ABIS, NETWORK_CONFIG } from '../config/contracts'
import { connectMetaMask, getMetaMaskAccount, isWeb3Supported, switchNetwork } from './wallet'

/**
 * 获取合约实例（只读）
 */
export const getReadOnlyContract = async (contractName) => {
  const address = CONTRACT_ADDRESSES[contractName]
  const abi = CONTRACT_ABIS[contractName]
  
  if (!address || !abi) {
    throw new Error(`合约 ${contractName} 配置不存在`)
  }
  
  const provider = new ethers.JsonRpcProvider(NETWORK_CONFIG.rpcUrls[0])
  return new ethers.Contract(address, abi, provider)
}

/**
 * 获取合约实例（可写，需要签名者）
 */
export const getContract = async (contractName, forceConnect = false) => {
  if (!isWeb3Supported()) {
    throw new Error('请安装 MetaMask 钱包扩展')
  }
  
  // 检查是否已连接钱包
  let account = await getMetaMaskAccount()
  
  // 如果未连接或强制连接，则连接钱包
  if (!account || forceConnect) {
    // 不强制重连，使用已授权的账户
    account = await connectMetaMask(false)
  }
  
  if (!account) {
    throw new Error('无法获取钱包账户')
  }
  
  // 确保网络正确
  await switchNetwork()
  
  const address = CONTRACT_ADDRESSES[contractName]
  const abi = CONTRACT_ABIS[contractName]
  
  if (!address || !abi) {
    throw new Error(`合约 ${contractName} 配置不存在`)
  }
  
  const provider = new ethers.BrowserProvider(window.ethereum)
  const signer = await provider.getSigner()
  
  return new ethers.Contract(address, abi, signer)
}

/**
 * 注册产品到区块链
 */
export const registerProduct = async (productId, productName, manufacturer, batchNumber, productionDate, expiryDate) => {
  try {
    const contract = await getContract('ProductTraceability')
    
    console.log('注册产品到区块链:', {
      productId,
      productName,
      manufacturer,
      batchNumber,
      productionDate,
      expiryDate
    })
    
    // 调用合约方法
    const tx = await contract.registerProduct(
      productId,
      productName,
      manufacturer,
      batchNumber,
      productionDate,
      expiryDate
    )
    
    console.log('交易已发送:', tx.hash)
    
    // 等待交易确认
    const receipt = await tx.wait()
    console.log('交易已确认:', receipt)
    
    return {
      success: true,
      txHash: tx.hash,
      receipt
    }
  } catch (error) {
    console.error('注册产品失败:', error)
    throw error
  }
}

/**
 * 添加供应链步骤
 */
export const addSupplyChainStep = async (productId, stepName, location, operator, notes) => {
  try {
    const contract = await getContract('ProductTraceability')
    
    const tx = await contract.addSupplyChainStep(
      productId,
      stepName,
      location,
      operator,
      notes || ''
    )
    
    const receipt = await tx.wait()
    
    return {
      success: true,
      txHash: tx.hash,
      receipt
    }
  } catch (error) {
    console.error('添加供应链步骤失败:', error)
    throw error
  }
}

/**
 * 获取产品信息
 */
export const getProductInfo = async (productId) => {
  try {
    const contract = await getReadOnlyContract('ProductTraceability')
    
    const [productInfo, steps] = await contract.getProductInfo(productId)
    
    return {
      productInfo: {
        productId: productInfo.productId,
        productName: productInfo.productName,
        manufacturer: productInfo.manufacturer,
        batchNumber: productInfo.batchNumber,
        productionDate: Number(productInfo.productionDate),
        expiryDate: Number(productInfo.expiryDate),
        isValid: productInfo.isValid,
        registrar: productInfo.registrar
      },
      steps: steps.map(step => ({
        stepName: step.stepName,
        location: step.location,
        timestamp: Number(step.timestamp),
        operator: step.operator,
        notes: step.notes
      }))
    }
  } catch (error) {
    console.error('获取产品信息失败:', error)
    throw error
  }
}

/**
 * 验证产品真伪
 */
export const verifyProduct = async (productId) => {
  try {
    const contract = await getReadOnlyContract('ProductTraceability')
    return await contract.verifyProduct(productId)
  } catch (error) {
    console.error('验证产品失败:', error)
    throw error
  }
}

