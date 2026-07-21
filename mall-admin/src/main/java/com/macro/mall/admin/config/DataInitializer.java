package com.macro.mall.admin.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.macro.mall.admin.mapper.PmsProductMapper;
import com.macro.mall.admin.mapper.UmsAdminMapper;
import com.macro.mall.admin.model.PmsProduct;
import com.macro.mall.admin.model.UmsAdmin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UmsAdminMapper adminMapper;
    private final PmsProductMapper productMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Long adminCount = adminMapper.selectCount(new LambdaQueryWrapper<UmsAdmin>()
                .eq(UmsAdmin::getUsername, "admin"));
        if (adminCount == null || adminCount == 0) {
            UmsAdmin admin = new UmsAdmin();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickName("管理员");
            admin.setCreateTime(new Date());
            adminMapper.insert(admin);
            log.info("已初始化管理员账号 admin / 123456");
        }

        Long productCount = productMapper.selectCount(null);
        if (productCount == null || productCount == 0) {
            PmsProduct p1 = new PmsProduct();
            p1.setName("小米手环");
            p1.setPrice(19900);
            p1.setDescription("演示商品");
            p1.setPublishStatus(1);
            p1.setCreateTime(new Date());
            productMapper.insert(p1);

            PmsProduct p2 = new PmsProduct();
            p2.setName("机械键盘");
            p2.setPrice(39900);
            p2.setDescription("阶段2 MySQL 数据");
            p2.setPublishStatus(1);
            p2.setCreateTime(new Date());
            productMapper.insert(p2);
            log.info("已初始化演示商品");
        }
    }
}
