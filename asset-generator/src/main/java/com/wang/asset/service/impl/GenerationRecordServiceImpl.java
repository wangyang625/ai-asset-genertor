package com.wang.asset.service.impl;

import com.wang.asset.domain.po.GenerationRecord;
import com.wang.asset.mapper.GenerationRecordMapper;
import com.wang.asset.service.IGenerationRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 生成记录表 服务实现类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Service
public class GenerationRecordServiceImpl extends ServiceImpl<GenerationRecordMapper, GenerationRecord> implements IGenerationRecordService {

}
