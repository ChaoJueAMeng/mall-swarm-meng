package com.macro.mall.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.admin.mapper.PmsProductMapper;
import com.macro.mall.admin.model.PmsProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String CACHE_KEY = "mall:product:list";

    private final PmsProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @SuppressWarnings("unchecked")
    public List<PmsProduct> listPublished() {
        Object cached = redisTemplate.opsForValue().get(CACHE_KEY);
        if (cached instanceof List) {
            return (List<PmsProduct>) cached;
        }
        List<PmsProduct> list = productMapper.selectList(new LambdaQueryWrapper<PmsProduct>()
                .eq(PmsProduct::getPublishStatus, 1)
                .orderByDesc(PmsProduct::getId));
        redisTemplate.opsForValue().set(CACHE_KEY, list, 10, TimeUnit.MINUTES);
        return list;
    }

    public PmsProduct getById(Long id) {
        return productMapper.selectById(id);
    }

    public void create(PmsProduct product) {
        if (product.getPublishStatus() == null) {
            product.setPublishStatus(1);
        }
        product.setCreateTime(new Date());
        productMapper.insert(product);
        clearCache();
    }

    public void update(PmsProduct product) {
        productMapper.updateById(product);
        clearCache();
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
        clearCache();
    }

    private void clearCache() {
        redisTemplate.delete(CACHE_KEY);
    }
}
