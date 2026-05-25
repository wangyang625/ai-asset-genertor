package com.wang.asset.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wang.asset.common.result.PageResult;
import com.wang.asset.domain.dto.GenerateRequest;
import com.wang.asset.domain.dto.RecordResponse;
import com.wang.asset.domain.po.GenerationRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wang.asset.domain.vo.GenerationRecordVO;
import jakarta.validation.Valid;

/**
 * <p>
 * 生成记录表 服务类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
public interface IGenerationService extends IService<GenerationRecord> {

    GenerationRecordVO generate(GenerateRequest request);

    IPage<GenerationRecordVO> listRecords(Long pageNum, Long pageSize);

    GenerationRecordVO getRecordDetail(Long id);
}
