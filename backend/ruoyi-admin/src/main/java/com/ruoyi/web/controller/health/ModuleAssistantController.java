package com.ruoyi.web.controller.health;

import java.time.Duration;
import java.util.Base64;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/health/module-assistant")
public class ModuleAssistantController {
    private final RestTemplate imageHttp;
    private final Environment env;
    private final RestTemplate http;
    private final ObjectMapper json = new ObjectMapper();

    public ModuleAssistantController(Environment env, RestTemplateBuilder builder) {
        this.env = env;
        this.imageHttp = builder.setConnectTimeout(Duration.ofSeconds(10)).setReadTimeout(Duration.ofSeconds(150)).build();
        this.http = builder.setConnectTimeout(Duration.ofSeconds(6)).setReadTimeout(Duration.ofSeconds(45)).build();
    }

    @PostMapping("/image")
    public AjaxResult generateImage(@RequestBody JsonNode input) {
        SecurityUtils.getUserId();
        String prompt = input.path("question").asText("").trim();
        String key = env.getProperty("MAAS_API_KEY", "");
        if (key.isEmpty() || prompt.isEmpty() || prompt.length() > 600)
            return AjaxResult.error("请配置模型密钥并输入 1 至 600 字的配图说明");
        ObjectNode body = json.createObjectNode();
        body.put("model", "qwen-image-3.0-pro");
        body.putObject("input").putArray("messages").addObject().put("role","user")
            .putArray("content").addObject().put("text",prompt);
        body.putObject("parameters").put("prompt_extend",true);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(key);
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            JsonNode response = imageHttp.postForObject(
                "https://cn-beijing.maas.qianwenaiapi.com/api/v1/services/aigc/multimodal-generation/generation",
                new HttpEntity<>(body,headers), JsonNode.class);
            if (response != null) {
                for (JsonNode part : response.path("output").path("choices").path(0).path("message").path("content")) {
                    String url = part.path("image").asText("");
                    if (url.startsWith("https://")) return AjaxResult.success().put("image",url);
                }
            }
            return AjaxResult.error("平台未返回生成图片");
        } catch (org.springframework.web.client.RestClientException e) {
            return AjaxResult.error("图片生成未取得结果，请检查模型权限、额度和网络");
        }
    }
    @PostMapping
    public AjaxResult ask(@RequestBody JsonNode input) {
        SecurityUtils.getUserId();
        String key = env.getProperty("MAAS_API_KEY", "").trim();
        String model = env.getProperty("MAAS_MODEL", "qwen3-vl-plus");
        String question = input.path("question").asText("").trim();
        String module = input.path("module").asText("");
        String image = input.path("image").asText("");
        if (question.isEmpty() || question.length() > 600 || module.length() > 100)
            return AjaxResult.error("请输入 1 至 600 字的问题");
        if (key.isEmpty()) return AjaxResult.error("模型密钥尚未配置，可查看本地演示");
        ObjectNode body = json.createObjectNode();
        body.put("model", model);
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", "你是 MyHealthy 课程演示助手。用中文简短解释操作。不能执行写操作、判断付款成功或给出诊断。");
        ArrayNode content = messages.addObject().put("role", "user").putArray("content");
        content.addObject().put("type","text").put("text", module + "模块。" + question);
        if (!image.isEmpty()) {
            String prefix = "data:image/png;base64,";
            if (!image.startsWith(prefix) || image.length() > 1450000) return AjaxResult.error("请使用小于 1 MB 的 PNG 图片");
            try {
                byte[] bytes = Base64.getDecoder().decode(image.substring(prefix.length()));
                if (bytes.length < 8 || bytes.length > 1048576 || bytes[0] != (byte)137 || bytes[1] != 80 || bytes[2] != 78 || bytes[3] != 71)
                    return AjaxResult.error("PNG 文件无效");
            } catch (IllegalArgumentException e) { return AjaxResult.error("图片编码无效"); }
            content.addObject().put("type","image_url").putObject("image_url").put("url",image);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(key);
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            JsonNode result = http.postForObject("https://maas.qianwenaiapi.com/compatible-mode/v1/chat/completions",
                new HttpEntity<>(body, headers), JsonNode.class);
            String answer = result == null ? "" : result.path("choices").path(0).path("message").path("content").asText("").trim();
            if (answer.isEmpty()) return AjaxResult.error("平台没有返回文本回答");
            return AjaxResult.success().put("answer",answer).put("model",result.path("model").asText(model));
        } catch (org.springframework.web.client.RestClientException e) {
            return AjaxResult.error("模型服务未成功返回，请检查授权、模型名称和网络");
        }
    }
}


