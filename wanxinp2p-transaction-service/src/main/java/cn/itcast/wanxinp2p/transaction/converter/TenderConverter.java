package cn.itcast.wanxinp2p.transaction.converter;

import cn.itcast.wanxinp2p.api.transaction.model.TenderDTO;
import cn.itcast.wanxinp2p.api.transaction.model.TenderOverviewDTO;
import cn.itcast.wanxinp2p.transaction.entity.Tender;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TenderConverter {
    TenderConverter INSTANCE = Mappers.getMapper(TenderConverter.class);

    TenderOverviewDTO toTenderOverviewDTO(Tender tender);

    TenderDTO toTenderDTO(Tender tender);

    List<TenderDTO> toTenderDTOList(List<Tender> TenderList);
}
