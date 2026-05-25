package com.wang.asset.controller;


import com.wang.asset.common.result.PageResult;
import com.wang.asset.common.result.Result;
import com.wang.asset.domain.dto.GenerateRequest;
import com.wang.asset.domain.dto.RecordResponse;
import com.wang.asset.domain.po.GenerationRecord;
import com.wang.asset.domain.vo.GenerationRecordVO;
import com.wang.asset.service.IGenerationService;
import com.wang.asset.service.IGenerationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
/**
 * 素材生成 Controller
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class GenerationController {
    private final IGenerationService generationService;

    /**
     * 生成素材
     * POST /api/generate
     */
    @PostMapping("/generate")
    public Result<GenerationRecordVO> generate(@Valid @RequestBody GenerateRequest request) {
        GenerationRecordVO vo = generationService.generate(request);
        return Result.success(vo);
    }
}
