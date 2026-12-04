package cn.itcast.wanxinp2p.transaction.converter;

import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.transaction.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ProjectConverter {
    ProjectConverter INSTANCE = Mappers.getMapper(ProjectConverter.class);

    Project convertProjectDTOToEntity(ProjectDTO projectDTO);

    ProjectDTO convertProjectEntityToDTO(Project project);

    List<ProjectDTO> convertProjectEntityListToDTOList(List<Project> projects);
}
