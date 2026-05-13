package com.parking.paymentservice.service.impl;

import com.parking.common.entity.ICCard;
import com.parking.paymentservice.repository.ICCardRepository;
import com.parking.paymentservice.service.ICCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * IC卡服务实现类
 * 作用：实现IC卡相关的业务逻辑
 */
@Service
public class ICCardServiceImpl implements ICCardService {

    @Autowired
    private ICCardRepository icCardRepository;

    @Override
    public ICCard generateICCard(Long userId) {
        ICCard icCard = new ICCard();
        // 生成唯一的卡编号
        String cardNo = "IC" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16).toUpperCase();
        icCard.setCardNo(cardNo);
        icCard.setUserId(userId);
        icCard.setBalance(0.0); // 初始余额为0
        icCard.setStatus(ICCard.STATUS_NORMAL);
        icCard.setCreateTime(new Date());
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard getICCardById(Long id) {
        Optional<ICCard> optionalICCard = icCardRepository.findById(id);
        return optionalICCard.orElse(null);
    }

    @Override
    public ICCard getICCardByCardNo(String cardNo) {
        Optional<ICCard> optionalICCard = icCardRepository.findByCardNo(cardNo);
        return optionalICCard.orElse(null);
    }

    @Override
    public List<ICCard> getICCardsByUserId(Long userId) {
        return icCardRepository.findByUserId(userId);
    }

    @Override
    public List<ICCard> getAllICCards() {
        return icCardRepository.findAll();
    }

    @Override
    public ICCard rechargeICCard(String cardNo, Double amount) {
        ICCard icCard = getICCardByCardNo(cardNo);
        if (icCard == null) {
            throw new RuntimeException("IC卡不存在");
        }
        if (icCard.getStatus() != ICCard.STATUS_NORMAL) {
            throw new RuntimeException("IC卡状态异常，无法充值");
        }
        if (amount <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        icCard.setBalance(icCard.getBalance() + amount);
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard consumeICCard(String cardNo, Double amount) {
        ICCard icCard = getICCardByCardNo(cardNo);
        if (icCard == null) {
            throw new RuntimeException("IC卡不存在");
        }
        if (icCard.getStatus() != ICCard.STATUS_NORMAL) {
            throw new RuntimeException("IC卡状态异常，无法消费");
        }
        if (amount <= 0) {
            throw new RuntimeException("消费金额必须大于0");
        }
        if (icCard.getBalance() < amount) {
            throw new RuntimeException("IC卡余额不足");
        }
        icCard.setBalance(icCard.getBalance() - amount);
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard freezeICCard(String cardNo) {
        ICCard icCard = getICCardByCardNo(cardNo);
        if (icCard == null) {
            throw new RuntimeException("IC卡不存在");
        }
        if (icCard.getStatus() == ICCard.STATUS_CANCELLED) {
            throw new RuntimeException("IC卡已注销，无法冻结");
        }
        icCard.setStatus(ICCard.STATUS_FROZEN);
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard unfreezeICCard(String cardNo) {
        ICCard icCard = getICCardByCardNo(cardNo);
        if (icCard == null) {
            throw new RuntimeException("IC卡不存在");
        }
        if (icCard.getStatus() != ICCard.STATUS_FROZEN) {
            throw new RuntimeException("IC卡未冻结，无法解冻");
        }
        icCard.setStatus(ICCard.STATUS_NORMAL);
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard cancelICCard(String cardNo) {
        ICCard icCard = getICCardByCardNo(cardNo);
        if (icCard == null) {
            throw new RuntimeException("IC卡不存在");
        }
        if (icCard.getStatus() == ICCard.STATUS_CANCELLED) {
            throw new RuntimeException("IC卡已注销");
        }
        icCard.setStatus(ICCard.STATUS_CANCELLED);
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }

    @Override
    public ICCard updateICCard(ICCard icCard) {
        if (icCard.getId() == null) {
            throw new RuntimeException("IC卡ID不能为空");
        }
        icCard.setUpdateTime(new Date());
        return icCardRepository.save(icCard);
    }
}
