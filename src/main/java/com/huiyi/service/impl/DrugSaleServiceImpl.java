package com.huiyi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.huiyi.entity.DrugSale;
import com.huiyi.mapper.DrugSaleMapper;
import com.huiyi.service.DrugSaleService;
import org.springframework.stereotype.Service;

@Service
public class DrugSaleServiceImpl extends ServiceImpl<DrugSaleMapper, DrugSale> implements DrugSaleService {
}
