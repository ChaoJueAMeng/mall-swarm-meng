package com.macro.mall.search.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.search.domain.EsProduct;
import com.macro.mall.search.mapper.PmsProductMapper;
import com.macro.mall.search.model.PmsProduct;
import com.macro.mall.search.repository.EsProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EsProductService {

    private final PmsProductMapper productMapper;
    private final EsProductRepository esProductRepository;

    public int importAll() {
        List<PmsProduct> products = productMapper.selectList(new LambdaQueryWrapper<PmsProduct>()
                .eq(PmsProduct::getPublishStatus, 1));
        List<EsProduct> esList = new ArrayList<>();
        for (PmsProduct p : products) {
            EsProduct es = new EsProduct();
            BeanUtils.copyProperties(p, es);
            esList.add(es);
        }
        esProductRepository.saveAll(esList);
        return esList.size();
    }

    public List<EsProduct> search(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            List<EsProduct> all = new ArrayList<>();
            esProductRepository.findAll().forEach(all::add);
            return all;
        }
        return esProductRepository.findByNameContainingOrDescriptionContaining(keyword, keyword);
    }
}
