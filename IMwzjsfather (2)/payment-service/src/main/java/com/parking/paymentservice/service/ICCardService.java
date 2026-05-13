package com.parking.paymentservice.service;

import com.parking.common.entity.ICCard;

import java.util.List;

/**
 * IC卡服务接口
 * 作用：定义IC卡相关的业务逻辑方法
 */
public interface ICCardService {

    /**
     * 生成IC卡
     * @param userId 用户ID
     * @return IC卡信息
     */
    ICCard generateICCard(Long userId);

    /**
     * 根据ID查询IC卡
     * @param id IC卡ID
     * @return IC卡信息
     */
    ICCard getICCardById(Long id);

    /**
     * 根据卡编号查询IC卡
     * @param cardNo 卡编号
     * @return IC卡信息
     */
    ICCard getICCardByCardNo(String cardNo);

    /**
     * 根据用户ID查询IC卡列表
     * @param userId 用户ID
     * @return IC卡列表
     */
    List<ICCard> getICCardsByUserId(Long userId);

    /**
     * 获取所有IC卡列表
     * @return IC卡列表
     */
    List<ICCard> getAllICCards();

    /**
     * 充值IC卡
     * @param cardNo 卡编号
     * @param amount 充值金额
     * @return 充值后的IC卡信息
     */
    ICCard rechargeICCard(String cardNo, Double amount);

    /**
     * IC卡消费
     * @param cardNo 卡编号
     * @param amount 消费金额
     * @return 消费后的IC卡信息
     */
    ICCard consumeICCard(String cardNo, Double amount);

    /**
     * 冻结IC卡
     * @param cardNo 卡编号
     * @return 冻结后的IC卡信息
     */
    ICCard freezeICCard(String cardNo);

    /**
     * 解冻IC卡
     * @param cardNo 卡编号
     * @return 解冻后的IC卡信息
     */
    ICCard unfreezeICCard(String cardNo);

    /**
     * 注销IC卡
     * @param cardNo 卡编号
     * @return 注销后的IC卡信息
     */
    ICCard cancelICCard(String cardNo);

    /**
     * 更新IC卡信息
     * @param icCard IC卡信息
     * @return 更新后的IC卡信息
     */
    ICCard updateICCard(ICCard icCard);
}
