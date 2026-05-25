package com.wang.asset.service.impl;

import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.ResultCode;
import com.wang.asset.domain.po.AssetSize;
import com.wang.asset.mapper.AssetSizeMapper;
import com.wang.asset.service.IAssetSizeService;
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
 * 尺寸配置表 服务实现类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetSizeServiceImpl extends ServiceImpl<AssetSizeMapper, AssetSize> implements IAssetSizeService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_KEY = "asset:size:list";
    private static final long CACHE_EXPIRE = 3600;

//    @PostConstruct
    public void initCache() {
        refreshCache();
    }

    @Override
    public List<AssetSize> listActiveSizes() {
        List<AssetSize> cached = (List<AssetSize>) redisTemplate.opsForValue().get(CACHE_KEY);
        if (cached != null) {
            return cached;
        }
        return refreshCache();
    }

    @Override
    public AssetSize getSizeById(Long id) {
        AssetSize size = getById(id);
        if (size == null || size.getDeleted() == 1) {
            throw new BusinessException(ResultCode.SIZE_NOT_FOUND);
        }
        return size;
    }

    private List<AssetSize> refreshCache() {
        List<AssetSize> list = lambdaQuery()
                .eq(AssetSize::getStatus, 1)
                .eq(AssetSize::getDeleted, 0)
                .orderByAsc(AssetSize::getSortOrder)
                .list();
        redisTemplate.opsForValue().set(CACHE_KEY, list, CACHE_EXPIRE, TimeUnit.SECONDS);
        return list;
    }
}
