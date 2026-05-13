package com.parking.paymentservice.repository;

import com.parking.common.entity.ICCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * IC卡数据访问接口
 * 作用：用于IC卡数据的CRUD操作
 */
@Repository
public interface ICCardRepository extends JpaRepository<ICCard, Long> {

    /**
     * 根据卡编号查询IC卡
     * @param cardNo 卡编号
     * @return IC卡信息
     */
    Optional<ICCard> findByCardNo(String cardNo);

    /**
     * 根据用户ID查询IC卡列表
     * @param userId 用户ID
     * @return IC卡列表
     */
    List<ICCard> findByUserId(Long userId);

    /**
     * 根据用户ID和状态查询IC卡列表
     * @param userId 用户ID
     * @param status 状态
     * @return IC卡列表
     */
    List<ICCard> findByUserIdAndStatus(Long userId, Integer status);

    /**
     * 根据状态查询IC卡列表
     * @param status 状态
     * @return IC卡列表
     */
    List<ICCard> findByStatus(Integer status);
}
