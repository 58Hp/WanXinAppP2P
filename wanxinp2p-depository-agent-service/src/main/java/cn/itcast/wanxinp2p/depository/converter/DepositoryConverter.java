package cn.itcast.wanxinp2p.depository.converter;

import cn.itcast.wanxinp2p.api.depository.model.ProjectRequestDataDTO;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DepositoryConverter {

    DepositoryConverter INSTANCE = Mappers.getMapper(DepositoryConverter.class);

    ProjectRequestDataDTO convertProjectDTOToProjectRequestDataDTO(ProjectDTO projectDTO, String requestNo);
}
