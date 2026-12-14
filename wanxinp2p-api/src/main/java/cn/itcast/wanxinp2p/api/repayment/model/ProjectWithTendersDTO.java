package cn.itcast.wanxinp2p.api.repayment.model;

import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.api.transaction.model.TenderDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 标的信息 + 投标信息（用于启动还款、生成还款计划）
 */
@Data
public class ProjectWithTendersDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 标的信息
     */
    private ProjectDTO project;

    /**
     * 标的下的投标信息列表
     */
    private List<TenderDTO> tenders;
}
