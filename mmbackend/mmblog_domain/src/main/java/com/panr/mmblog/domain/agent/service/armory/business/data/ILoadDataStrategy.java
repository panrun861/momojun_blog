package com.panr.mmblog.domain.agent.service.armory.business.data;


import com.panr.mmblog.domain.agent.model.entity.ArmoryCommandEntity;
import com.panr.mmblog.domain.agent.service.armory.node.factory.DefaultArmoryStrategyFactory;

/**
 * 数据加载策略
 *
 * @author xiaofuge bugstack.cn @小傅哥
 * 2025/6/27 17:16
 */
public interface ILoadDataStrategy {

    void loadData(ArmoryCommandEntity armoryCommandEntity, DefaultArmoryStrategyFactory.DynamicContext dynamicContext);

}
