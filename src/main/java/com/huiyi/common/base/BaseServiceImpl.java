package com.huiyi.common.base;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.Serializable;
import java.util.Collection;

/**
 * 读写分离基类：读→从库(slave)，写→主库(master)
 * <p>
 * 所有 ServiceImpl 继承此类即可自动实现读写分离，
 * 无需逐个方法加注解。
 */
@DS("slave")  // 默认走从库（读）
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> {

    // ========== 以下写操作强制走主库 ==========

    @Override
    @DS("master")
    public boolean save(T entity) {
        return super.save(entity);
    }

    @Override
    @DS("master")
    public boolean saveBatch(Collection<T> entityList) {
        return super.saveBatch(entityList);
    }

    @Override
    @DS("master")
    public boolean saveOrUpdate(T entity) {
        return super.saveOrUpdate(entity);
    }

    @Override
    @DS("master")
    public boolean saveOrUpdateBatch(Collection<T> entityList) {
        return super.saveOrUpdateBatch(entityList);
    }

    @Override
    @DS("master")
    public boolean updateById(T entity) {
        return super.updateById(entity);
    }

    @Override
    @DS("master")
    public boolean updateBatchById(Collection<T> entityList) {
        return super.updateBatchById(entityList);
    }

    @Override
    @DS("master")
    public boolean removeById(Serializable id) {
        return super.removeById(id);
    }

    @Override
    @DS("master")
    public boolean removeBatchByIds(Collection<?> list) {
        return super.removeBatchByIds(list);
    }
}
