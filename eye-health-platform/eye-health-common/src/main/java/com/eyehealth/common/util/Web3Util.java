package com.eyehealth.common.util;

import org.springframework.stereotype.Component;
import org.web3j.crypto.ECDSASignature;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

/**
 * Web3签名验证工具类
 * 参考 eye-health-v2.0/eye-back/src/main/java/com/example/eyeback/util/Web3Util.java
 */
@Component
public class Web3Util {
    /**
     * 验证以太坊签名
     *
     * @param message 原始消息
     * @param signature 签名（十六进制字符串，0x开头）
     * @param walletAddress 钱包地址（用于验证）
     * @return 是否验证通过
     */
    public boolean verifySignature(String message, String signature, String walletAddress) {
        try {
            // 1. 将消息转换为以太坊签名消息格式
            // 以太坊消息签名格式：\x19Ethereum Signed Message:\n{消息长度}{消息内容}
            String prefix = "\u0019Ethereum Signed Message:\n" + message.getBytes(StandardCharsets.UTF_8).length;
            String prefixedMessage = prefix + message;

            // 2. 对消息进行哈希
            byte[] messageHash = Hash.sha3(prefixedMessage.getBytes(StandardCharsets.UTF_8));

            // 3. 解析签名（去除0x前缀）
            String signatureHex = signature.startsWith("0x") ? signature.substring(2) : signature;
            byte[] signatureBytes = Numeric.hexStringToByteArray(signatureHex);
            
            // 4. 提取r, s, v
            byte[] r = new byte[32];
            byte[] s = new byte[32];
            byte v = signatureBytes[64];
            
            System.arraycopy(signatureBytes, 0, r, 0, 32);
            System.arraycopy(signatureBytes, 32, s, 0, 32);

            // 5. 调整v值（如果v是27或28，需要转换为0或1）
            int recoveryId = 0;
            if (v >= 27) {
                recoveryId = v - 27;
            }

            // 6. 创建ECDSASignature对象
            BigInteger rBigInt = Numeric.toBigInt(r);
            BigInteger sBigInt = Numeric.toBigInt(s);
            ECDSASignature ecdsaSignature = new ECDSASignature(rBigInt, sBigInt);

            // 7. 从签名恢复公钥（尝试recoveryId=0和1）
            BigInteger publicKey = null;
            for (int i = 0; i < 2; i++) {
                try {
                    int currentRecoveryId = (recoveryId + i) % 2;
                    publicKey = Sign.recoverFromSignature(currentRecoveryId, ecdsaSignature, messageHash);
                    if (publicKey != null) {
                        break;
                    }
                } catch (Exception e) {
                    // 尝试下一个recoveryId
                }
            }

            if (publicKey == null) {
                return false;
            }

            // 8. 从公钥计算地址
            String recoveredAddress = "0x" + Keys.getAddress(publicKey);

            // 9. 验证地址是否匹配（忽略大小写）
            return recoveredAddress.equalsIgnoreCase(walletAddress);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

