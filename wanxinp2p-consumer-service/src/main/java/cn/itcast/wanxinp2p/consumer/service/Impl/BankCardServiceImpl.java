package cn.itcast.wanxinp2p.consumer.service.Impl;

import cn.itcast.wanxinp2p.api.consumer.model.BankCardDTO;
import cn.itcast.wanxinp2p.consumer.converter.BankCardConverter;
import cn.itcast.wanxinp2p.consumer.entity.BankCard;
import cn.itcast.wanxinp2p.consumer.mapper.BankCardMapper;
import cn.itcast.wanxinp2p.consumer.service.BankCardService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BankCardServiceImpl extends ServiceImpl<BankCardMapper, BankCard> implements BankCardService {

    @Override
    public BankCardDTO getByConsumerId(Long consumerId) {
        BankCard bankCard = getOne(new QueryWrapper<BankCard>().lambda().eq(BankCard::getConsumerId, consumerId));
        return BankCardConverter.INSTANCE.convertBankCardEntityToDTO(bankCard);
    }

    @Override
    public BankCardDTO getByCardNumber(String cardNumber) {
        BankCard bankCard = getOne(new QueryWrapper<BankCard>().lambda().eq(BankCard::getCardNumber, cardNumber));
        return BankCardConverter.INSTANCE.convertBankCardEntityToDTO(bankCard);
    }

    /**
     * 获取用户银行卡信息
     * @param mobile 手机号
     * @return
     */
    @Override
    public BankCardDTO getByMobile(String mobile){
        BankCard bankCard = getOne(new QueryWrapper<BankCard>().lambda().eq(BankCard::getMobile, mobile));
        return BankCardConverter.INSTANCE.convertBankCardEntityToDTO(bankCard);
    }
}

