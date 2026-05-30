package com.wang.asset.service.impl;

import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.ResultCode;
import com.wang.asset.domain.po.AssetStyle;
import com.wang.asset.mapper.AssetStyleMapper;
import com.wang.asset.service.IAssetStyleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 风格配置表 服务实现类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetStyleServiceImpl extends ServiceImpl<AssetStyleMapper, AssetStyle> implements IAssetStyleService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_KEY = "asset:style:list";
    private static final long CACHE_EXPIRE = 3600;

//    @PostConstruct
    public void initCache() {
        refreshCache();
    }

    @Override
    public List<AssetStyle> listActiveStyles() {
        return lambdaQuery()
                .eq(AssetStyle::getStatus, 1)
                .eq(AssetStyle::getDeleted, 0)
                .orderByAsc(AssetStyle::getSortOrder)
                .list();
    }

    @Override
    public AssetStyle getStyleById(Long id) {
        AssetStyle style = getById(id);
        if (style == null || style.getDeleted() == 1) {
            throw new BusinessException(ResultCode.STYLE_NOT_FOUND);
        }
        return style;
    }

    private List<AssetStyle> refreshCache() {
        List<AssetStyle> list = lambdaQuery()
                .eq(AssetStyle::getStatus, 1)
                .eq(AssetStyle::getDeleted, 0)
                .orderByAsc(AssetStyle::getSortOrder)
                .list();
        redisTemplate.opsForValue().set(CACHE_KEY, list, CACHE_EXPIRE, TimeUnit.SECONDS);
        return list;
    }
}
