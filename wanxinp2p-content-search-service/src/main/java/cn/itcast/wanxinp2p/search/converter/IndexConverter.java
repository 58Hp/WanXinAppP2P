package cn.itcast.wanxinp2p.search.converter;

import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.search.model.ProjectDoc;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface IndexConverter {

    IndexConverter INSTANCE = Mappers.getMapper(IndexConverter.class);

    ProjectDTO convertProjectDocToDto(ProjectDoc projectDoc);
}
