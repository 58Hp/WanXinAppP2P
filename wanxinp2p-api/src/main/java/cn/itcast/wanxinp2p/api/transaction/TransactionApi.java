package cn.itcast.wanxinp2p.api.transaction;

import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;

/**
 * <P>
 * 交易中心服务API
 * </p>
 */

public interface TransactionApi{
    /**
     * 借款人发标
     * @param projectDTO
     * @return
     */
    ProjectDTO createProject(ProjectDTO projectDTO);

}
