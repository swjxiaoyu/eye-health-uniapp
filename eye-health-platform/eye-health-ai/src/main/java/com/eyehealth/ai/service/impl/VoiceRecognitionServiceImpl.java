package com.eyehealth.ai.service.impl;

import com.eyehealth.ai.service.VoiceRecognitionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
public class VoiceRecognitionServiceImpl implements VoiceRecognitionService {

    @Value("${asr.baidu.apiKey:6j19LgdsD4JHXLhfqvnry7RV}")
    private String baiduApiKey;

    @Value("${asr.baidu.secretKey:q73krygpVsqM3f2t2MQgCrca6dHxL3zM}")
    private String baiduSecretKey;

    @Value("${asr.ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    private static final String BAIDU_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String BAIDU_VOP_URL = "https://vop.baidu.com/server_api";

    private RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    public String recognize(MultipartFile audioFile) {
        File tempFile = null;
        File wavFile = null;
        try {
            log.info("[ASR] 开始语音识别，文件名: {}, 大小: {} bytes, ContentType: {}",
                    audioFile.getOriginalFilename(), audioFile.getSize(), audioFile.getContentType());
            
            // 保存临时文件
            tempFile = File.createTempFile("asr-", ".tmp");
            audioFile.transferTo(tempFile);
            
            // 判断文件格式
            String contentType = audioFile.getContentType();
            String fileName = audioFile.getOriginalFilename();
            String mimeType = resolveMime(contentType, fileName);
            
            log.info("[ASR] 文件格式: {}", mimeType);
            
            byte[] audioData;
            String finalMimeType = "audio/pcm;rate=16000";
            
            // 强制统一转换所有音频为 PCM WAV（16k采样率、单声道）
            // 确保音频参数符合百度ASR要求，提高识别准确率
            // 即使已经是WAV格式，也可能采样率或声道数不对，需要转换
            
            // 检查 ffmpeg 是否可用
            if (!isFfmpegAvailable()) {
                // ffmpeg不可用，必须安装才能确保识别准确率
                // 即使文件是WAV格式，也可能采样率或声道数不对，需要转换
                log.error("[ASR] ffmpeg不可用，无法进行音频格式转换");
                log.error("[ASR] 百度ASR要求：16k采样率、单声道、PCM WAV格式");
                log.error("[ASR] 当前音频可能不符合要求，导致识别结果为空或不准确");
                throw new RuntimeException("系统未安装 ffmpeg，无法转换音频格式。\n" +
                        "百度ASR要求：16k采样率、单声道、PCM WAV格式\n" +
                        "当前音频参数可能不符合要求，导致识别失败（err_no=0但result为空）。\n\n" +
                        "请安装 ffmpeg：\n" +
                        "Windows: 下载 ffmpeg 并添加到 PATH 环境变量\n" +
                        "Linux: sudo apt-get install ffmpeg\n" +
                        "macOS: brew install ffmpeg");
            } else {
                // ffmpeg可用，统一转换所有音频为 PCM WAV（16k采样率、单声道）
                log.info("[ASR] 统一转换为 PCM WAV 格式（16k采样率、单声道）以确保识别准确率");
                try {
                    wavFile = convertToPcmWav(tempFile);
                    
                    // 读取转换后的文件字节
                    audioData = Files.readAllBytes(wavFile.toPath());
                    
                    log.info("[ASR] 音频转换完成，原始大小: {} bytes, 转换后大小: {} bytes", 
                            audioFile.getSize(), audioData.length);
                    
                    // 验证转换后的文件大小（应该大于0）
                    if (audioData.length == 0) {
                        throw new RuntimeException("音频转换失败，转换后文件为空");
                    }
                    
                    log.info("[ASR] 音频已成功转换为 PCM WAV（16k采样率、单声道），准备发送给百度ASR");
                } catch (Exception e) {
                    log.error("[ASR] 音频转换失败", e);
                    throw new RuntimeException("音频转换失败: " + e.getMessage(), e);
                }
            }
            
            // 调用百度识别
            return recognizeBytes(audioData, finalMimeType);

        } catch (Exception e) {
            log.error("语音识别失败", e);
            throw new RuntimeException("语音识别失败: " + e.getMessage(), e);
        } finally {
            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                try {
                    tempFile.delete();
                } catch (Exception e) {
                    log.warn("删除临时文件失败: {}", tempFile.getAbsolutePath(), e);
                }
            }
            if (wavFile != null && wavFile.exists()) {
                try {
                    wavFile.delete();
                } catch (Exception e) {
                    log.warn("删除转换后文件失败: {}", wavFile.getAbsolutePath(), e);
                }
            }
        }
    }

    @Override
    public String recognizeByUrl(String audioUrl) {
        try {
            ResponseEntity<byte[]> res = restTemplate().getForEntity(audioUrl, byte[].class);
            if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
                throw new RuntimeException("音频下载失败，HTTP状态：" + res.getStatusCode());
            }
            String mime = resolveMime(null, audioUrl); // 通过URL后缀尽力判断
            return recognizeBytes(res.getBody(), mime);
        } catch (Exception e) {
            log.error("通过URL识别失败", e);
            throw new RuntimeException("通过URL识别失败: " + e.getMessage(), e);
        }
    }

    private String recognizeBytes(byte[] audioData, String mime) {
        // 1) 读取密钥（支持环境变量覆盖）
        String apiKey = System.getenv().getOrDefault("BAIDU_ASR_API_KEY", baiduApiKey);
        String secretKey = System.getenv().getOrDefault("BAIDU_ASR_SECRET_KEY", baiduSecretKey);
        if (apiKey == null || apiKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("未配置百度ASR密钥[BAIDU_ASR_API_KEY/BAIDU_ASR_SECRET_KEY 或 asr.baidu.*]");
        }

        // 2) 获取 access_token
        String token = fetchBaiduAccessToken(apiKey, secretKey);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("获取百度access_token失败");
        }

        // 3) 调用 vop（注意：若非16k单声道wav/pcm，可能返回3301）
        String cuid = java.util.Base64.getEncoder().encodeToString("java-backend".getBytes(StandardCharsets.UTF_8));
        String query = "?cuid=" + URLEncoder.encode(cuid, StandardCharsets.UTF_8) +
                "&token=" + URLEncoder.encode(token, StandardCharsets.UTF_8) +
                "&dev_pid=1537"; // 中文普通话

        // 强制使用 PCM WAV 格式（16k采样率、单声道）
        // 无论输入格式是什么，都使用 audio/pcm;rate=16000
        String ctHeader = "audio/pcm;rate=16000";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", ctHeader);

        log.info("[ASR] 发送给百度ASR - ContentType: {}, 音频大小: {} bytes, dev_pid: 1537 (中文普通话)", 
                ctHeader, audioData != null ? audioData.length : 0);

        HttpEntity<byte[]> entity = new HttpEntity<>(audioData, headers);
        ResponseEntity<Map> resp = restTemplate().exchange(BAIDU_VOP_URL + query, HttpMethod.POST, entity, Map.class);
        
        if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
            Map<String, Object> body = resp.getBody();
            Object errNo = body.get("err_no");
            Object errMsg = body.get("err_msg");
            Object result = body.get("result");
            
            log.info("[ASR] 百度ASR响应 - err_no: {}, err_msg: {}, result: {}", errNo, errMsg, result);

            if (errNo instanceof Number) {
                int errCode = ((Number) errNo).intValue();
                if (errCode == 0) {
                    // 成功
                    if (result instanceof List && !((List<?>) result).isEmpty()) {
                        Object first = ((List<?>) result).get(0);
                        String transcript = first != null ? first.toString() : "";
                        log.info("[ASR] 识别成功，识别结果: {}", transcript);
                        return transcript;
                    }
                    log.warn("[ASR] 识别成功但结果为空");
                    return "";
                } else {
                    // 错误码说明
                    String errorDesc = getBaiduErrorDescription(errCode);
                    log.error("[ASR] 百度ASR错误 - err_no: {}, err_msg: {}, 说明: {}", errCode, errMsg, errorDesc);
                    throw new RuntimeException("百度ASR错误(" + errCode + "): " + 
                            (errMsg != null ? errMsg.toString() : "未知错误") + 
                            (errorDesc != null ? " (" + errorDesc + ")" : ""));
                }
            }
            throw new RuntimeException("百度ASR响应格式错误: " + resp.getBody());
        }
        throw new RuntimeException("调用百度ASR失败，HTTP状态：" + (resp != null ? resp.getStatusCode() : "null"));
    }

    /**
     * 获取百度ASR错误码说明
     */
    private String getBaiduErrorDescription(int errNo) {
        switch (errNo) {
            case 3300: return "输入参数不正确";
            case 3301: return "音频质量过差（可能是采样率、声道数或格式不对，需要16k采样率、单声道、PCM WAV格式）";
            case 3302: return "鉴权失败";
            case 3303: return "语音服务器后端问题";
            case 3304: return "用户的请求QPS超限";
            case 3305: return "用户的日请求量超限";
            case 3307: return "语音服务器后端识别出错问题";
            case 3308: return "音频过长";
            case 3309: return "音频数据问题";
            case 3310: return "输入的音频文件不存在";
            case 3311: return "输入的音频格式无法解析";
            case 3312: return "输入的音频采样率异常（需要16k采样率）";
            case 3313: return "输入的音频声道数异常（需要单声道）";
            default: return "未知错误";
        }
    }

    private String resolveMime(String contentType, String nameOrUrl) {
        if (contentType != null && !contentType.isBlank() && !"application/octet-stream".equalsIgnoreCase(contentType)) {
            return contentType;
        }
        if (nameOrUrl == null) return "application/octet-stream";
        String n = nameOrUrl.toLowerCase(Locale.ROOT);
        if (n.endsWith(".wav")) return "audio/wav";
        if (n.endsWith(".pcm")) return "audio/pcm";
        if (n.endsWith(".mp3")) return "audio/mpeg";
        if (n.endsWith(".m4a")) return "audio/m4a"; // 有的服务用 audio/mp4
        if (n.endsWith(".mp4")) return "audio/mp4";
        if (n.endsWith(".amr")) return "audio/amr";
        if (n.endsWith(".aac")) return "audio/aac";
        if (n.endsWith(".ogg")) return "audio/ogg";
        if (n.endsWith(".webm")) return "audio/webm";
        return "application/octet-stream";
    }

    private String fetchBaiduAccessToken(String apiKey, String secretKey) {
        try {
            String url = BAIDU_TOKEN_URL + "?grant_type=client_credentials" +
                    "&client_id=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8) +
                    "&client_secret=" + URLEncoder.encode(secretKey, StandardCharsets.UTF_8);
            ResponseEntity<Map> resp = restTemplate().getForEntity(url, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Object token = resp.getBody().get("access_token");
                return token != null ? token.toString() : null;
            }
            return null;
        } catch (Exception e) {
            log.error("获取百度access_token失败", e);
            return null;
        }
    }

    /**
     * 检查 ffmpeg 是否可用
     * 
     * @return true 如果 ffmpeg 可用，false 否则
     */
    private boolean isFfmpegAvailable() {
        // 如果配置了 ffmpeg 路径，使用配置的路径
        String ffmpegCmd = ffmpegPath != null && !ffmpegPath.isBlank() ? ffmpegPath : "ffmpeg";
        
        // Windows 系统尝试 ffmpeg.exe
        if (System.getProperty("os.name").toLowerCase().contains("windows") && !ffmpegCmd.contains(".exe")) {
            // 如果配置的路径不是 .exe，尝试添加 .exe
            String ffmpegExe = ffmpegCmd + ".exe";
            if (tryFfmpeg(ffmpegExe)) {
                ffmpegPath = ffmpegExe;
                return true;
            }
        }
        
        // 尝试使用配置的路径或默认的 ffmpeg
        if (tryFfmpeg(ffmpegCmd)) {
            return true;
        }
        
        // 显示诊断信息
        logDiagnosticInfo();
        return false;
    }
    
    /**
     * 尝试执行 ffmpeg 命令
     */
    private boolean tryFfmpeg(String cmd) {
        try {
            log.info("[ASR] 尝试检查 ffmpeg: {}", cmd);
            ProcessBuilder processBuilder = new ProcessBuilder(cmd, "-version");
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            boolean available = exitCode == 0;
            if (available) {
                log.info("[ASR] ffmpeg 可用: {}", cmd);
            }
            return available;
        } catch (Exception e) {
            log.debug("[ASR] ffmpeg 检查失败 ({}): {}", cmd, e.getMessage());
            return false;
        }
    }
    
    /**
     * 显示诊断信息
     */
    private void logDiagnosticInfo() {
        String osName = System.getProperty("os.name");
        String osArch = System.getProperty("os.arch");
        String javaHome = System.getProperty("java.home");
        String pathEnv = System.getenv("PATH");
        
        log.error("[ASR] ========== ffmpeg 诊断信息 ==========");
        log.error("[ASR] 操作系统: {} ({})", osName, osArch);
        log.error("[ASR] Java Home: {}", javaHome);
        log.error("[ASR] 配置的 ffmpeg 路径: {}", ffmpegPath != null && !ffmpegPath.isBlank() ? ffmpegPath : "未配置");
        log.error("[ASR] PATH 环境变量: {}", pathEnv != null ? (pathEnv.length() > 200 ? pathEnv.substring(0, 200) + "..." : pathEnv) : "未设置");
        log.error("[ASR] =====================================");
        log.error("[ASR] 请确保：");
        log.error("[ASR] 1. ffmpeg 已正确安装");
        log.error("[ASR] 2. ffmpeg 已添加到 PATH 环境变量");
        log.error("[ASR] 3. 已重启后端服务（修改环境变量后必须重启）");
        log.error("[ASR] 4. 或在配置文件中设置 asr.ffmpeg.path=ffmpeg完整路径");
        log.error("[ASR] =====================================");
    }

    /**
     * 将音频文件转换为 PCM WAV 格式（16k采样率、单声道）
     * 使用 ffmpeg 进行转换
     * 
     * @param inputFile 输入音频文件
     * @return 转换后的 WAV 文件
     * @throws IOException 如果转换失败
     * @throws InterruptedException 如果转换过程被中断
     */
    private File convertToPcmWav(File inputFile) throws IOException, InterruptedException {
        File outputFile = File.createTempFile("converted-", ".wav");
        
        // 构建 ffmpeg 命令
        // -y: 覆盖输出文件
        // -i: 输入文件
        // -acodec pcm_s16le: PCM 16位小端编码
        // -ac 1: 单声道
        // -ar 16000: 采样率16k
        // -f wav: 输出格式为 WAV
        // 使用配置的 ffmpeg 路径或默认的 ffmpeg
        String ffmpegCmd = (ffmpegPath != null && !ffmpegPath.isBlank()) ? ffmpegPath : "ffmpeg";
        
        String[] cmd = {
                ffmpegCmd,
                "-y",
                "-i", inputFile.getAbsolutePath(),
                "-acodec", "pcm_s16le",
                "-ac", "1",
                "-ar", "16000",
                "-f", "wav",
                outputFile.getAbsolutePath()
        };

        log.info("[ASR] 开始音频转换: {}", String.join(" ", cmd));
        
        ProcessBuilder processBuilder = new ProcessBuilder(cmd);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        
        // 等待转换完成
        int exitCode = process.waitFor();
        
        if (exitCode != 0) {
            // 读取错误信息
            String errorOutput = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.error("[ASR] ffmpeg转换失败，退出码: {}, 错误信息: {}", exitCode, errorOutput);
            throw new IOException("音频转换失败，ffmpeg退出码: " + exitCode + ", 错误: " + errorOutput);
        }
        
        if (!outputFile.exists() || outputFile.length() == 0) {
            throw new IOException("音频转换失败，输出文件不存在或为空");
        }
        
        log.info("[ASR] 音频转换成功，输出文件: {}, 大小: {} bytes", 
                outputFile.getAbsolutePath(), outputFile.length());
        
        return outputFile;
    }

}

