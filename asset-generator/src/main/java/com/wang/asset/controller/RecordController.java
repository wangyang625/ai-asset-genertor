package com.wang.asset.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wang.asset.common.result.PageResult;
import com.wang.asset.common.result.Result;
import com.wang.asset.domain.vo.GenerationRecordVO;
import com.wang.asset.service.IGenerationService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.bind.annotation.*;

/**
 * 生成记录 Controller
 */
@RestController
@RequestMapping("/api/record")
@RequiredArgsConstructor
public class RecordController  {
    private final IGenerationService generationService;

    /**
     * 分页查询生成记录
     * GET /api/record/list?pageNum=1&pageSize=10
     */
    @GetMapping("/list")
    public Result<PageResult<GenerationRecordVO>> list(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "14") Long pageSize) {
        IPage<GenerationRecordVO> page = generationService.listRecords(pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取记录详情
     * GET /api/record/{id}
     */
    @GetMapping("/{id}")
    public Result<GenerationRecordVO> detail(@PathVariable String id) {
        Long newId = Long.valueOf(id);
        GenerationRecordVO vo = generationService.getRecordDetail(newId);
        return Result.success(vo);
    }

}
