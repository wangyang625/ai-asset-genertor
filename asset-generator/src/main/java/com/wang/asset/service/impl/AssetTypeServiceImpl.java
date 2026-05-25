package com.wang.asset.service.impl;

import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.ResultCode;
import com.wang.asset.domain.po.AssetType;
import com.wang.asset.mapper.AssetTypeMapper;
import com.wang.asset.service.IAssetTypeService;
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
 * 素材类型配置表 服务实现类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetTypeServiceImpl extends ServiceImpl<AssetTypeMapper, AssetType> implements IAssetTypeService {
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_KEY = "asset:type:list";
    private static final long CACHE_EXPIRE = 3600;

//    @PostConstruct
    public void initCache() {
        refreshCache();
    }

    @Override
    public List<AssetType> listActiveTypes() {
        List<AssetType> cached = (List<AssetType>) redisTemplate.opsForValue().get(CACHE_KEY);
        if (cached != null) {
            return cached;
        }
        return refreshCache();
    }

    @Override
    public AssetType getTypeByCode(String code) {
        AssetType type = baseMapper.selectByCode(code);
        if (type == null || type.getDeleted() == 1) {
            throw new BusinessException(ResultCode.TYPE_NOT_FOUND);
        }
        return type;
    }

    @Override
    public AssetType getTypeById(Long id) {
        AssetType type = getById(id);
        if (type == null || type.getDeleted() == 1) {
            throw new BusinessException(ResultCode.TYPE_NOT_FOUND);
        }
        return type;
    }

    private List<AssetType> refreshCache() {
        List<AssetType> list = lambdaQuery()
                .eq(AssetType::getStatus, 1)
                .eq(AssetType::getDeleted, 0)
                .orderByAsc(AssetType::getSortOrder)
                .list();
        redisTemplate.opsForValue().set(CACHE_KEY, list, CACHE_EXPIRE, TimeUnit.SECONDS);
        return list;
    }
}
