package cn.itcast.wanxinp2p.search.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 标的信息 ES 文档实体（对应索引 wanxinp2p_project）
 * <p>
 * 字段对齐 MySQL project_0/project_1 表 + ES mappings。
 */
@Data
@Document(indexName = "${wanxinp2p.es.index}")
public class ProjectDoc {

    /**
     * 主键（文档 ID）
     */
    @Id
    private Long id;

    /**
     * 发标人用户标识
     */
    @Field(type = FieldType.Long)
    private Long consumerId;

    /**
     * 发标人用户编码
     */
    @Field(type = FieldType.Keyword)
    private String userNo;

    /**
     * 标的编码
     */
    @Field(type = FieldType.Keyword)
    private String projectNo;

    /**
     * 标的名称（中文，IK 分词：索引用细粒度，搜索用粗粒度）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String name;

    /**
     * 标的描述（中文，IK 分词）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String description;

    /**
     * 标的类型
     */
    @Field(type = FieldType.Keyword)
    private String type;

    /**
     * 标的期限(单位:天)
     */
    @Field(type = FieldType.Integer)
    private Integer period;

    /**
     * 年化利率(投资人视图)
     */
    @Field(type = FieldType.Double)
    private BigDecimal annualRate;

    /**
     * 年化利率(借款人视图)
     */
    @Field(type = FieldType.Double)
    private BigDecimal borrowerAnnualRate;

    /**
     * 年化利率(平台佣金，利差)
     */
    @Field(type = FieldType.Double)
    private BigDecimal commissionAnnualRate;

    /**
     * 还款方式
     */
    @Field(type = FieldType.Keyword)
    private String repaymentWay;

    /**
     * 募集金额
     */
    @Field(type = FieldType.Double)
    private BigDecimal amount;

    /**
     * 标的状态
     */
    @Field(type = FieldType.Keyword)
    private String projectStatus;

    /**
     * 创建时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime createDate;

    /**
     * 修改时间（用于增量同步）
     */
    @Field(type = FieldType.Date)
    private LocalDateTime modifyDate;

    /**
     * 可用状态
     */
    @Field(type = FieldType.Integer)
    private Integer status;

    /**
     * 是否是债权出让标
     */
    @Field(type = FieldType.Integer)
    private Integer isAssignment;
}
