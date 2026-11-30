package cn.itcast.wanxinp2p.consumer.converter;

import cn.itcast.wanxinp2p.api.consumer.model.BankCardDTO;
import cn.itcast.wanxinp2p.consumer.entity.BankCard;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface BankCardConverter {
    BankCardConverter INSTANCE = Mappers.getMapper(BankCardConverter.class);

    BankCardDTO convertBankCardEntityToDTO(BankCard entity);

}
