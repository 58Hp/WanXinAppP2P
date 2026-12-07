package cn.itcast.wanxinp2p.search.service.impl;

import cn.itcast.wanxinp2p.api.search.model.ProjectQueryParamsDTO;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.common.domain.PageVO;
import cn.itcast.wanxinp2p.search.model.ProjectDoc;
import cn.itcast.wanxinp2p.search.service.ProjectIndexService;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonData;
import com.alibaba.cloud.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectIndexServiceImpl implements ProjectIndexService {

    @Autowired
    ElasticsearchOperations elasticsearchOperations;

    @Value("${wanxinp2p.es.index}")
    private String projectIndex;

    public PageVO<ProjectDTO> queryProjectIndex(ProjectQueryParamsDTO projectQueryParamsDTO,
                                                Integer pageNo, Integer pageSize, String sortBy, String order) {
        // 1. 构建布尔查询（新版 lambda DSL，替代 QueryBuilders.boolQuery()）
        BoolQuery.Builder boolBuilder = new BoolQuery.Builder();
        if (StringUtils.isNotBlank(projectQueryParamsDTO.getName())) {
            boolBuilder.must(m -> m.term(t -> t.field("name").value(projectQueryParamsDTO.getName())));
        }
        if (projectQueryParamsDTO.getStartPeriod() != null) {
            boolBuilder.must(m -> m.range(r -> r.field("period").gte(JsonData.of(projectQueryParamsDTO.getStartPeriod()))));
        }
        if (projectQueryParamsDTO.getEndPeriod() != null) {
            boolBuilder.must(m -> m.range(r -> r.field("period").lte(JsonData.of(projectQueryParamsDTO.getEndPeriod()))));
        }
        Query query = boolBuilder.build()._toQuery();

        // 2. 排序（Spring 的 Sort，字段名用驼峰）
        Sort sort;
        if (StringUtils.isNotBlank(sortBy) && StringUtils.isNotBlank(order)) {
            Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
            sort = Sort.by(direction, sortBy);
        } else {
            sort = Sort.by(Sort.Direction.DESC, "createDate");
        }

        // 3. 组装查询 + 分页（替代 SearchSourceBuilder）
        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(query)
                .withSort(sort)
                .withPageable(PageRequest.of(pageNo - 1, pageSize))
                .build();

        // 4. 执行搜索（返回类型安全的 SearchHits<ProjectDoc>）
        SearchHits<ProjectDoc> searchHits = elasticsearchOperations.search(nativeQuery, ProjectDoc.class);

        // 5. 转换 ProjectDoc -> ProjectDTO（不再手动 getSourceAsMap）
        List<ProjectDTO> list = new ArrayList<>();
        for (SearchHit<ProjectDoc> hit : searchHits) {
            ProjectDoc doc = hit.getContent();
            ProjectDTO dto = new ProjectDTO();
            dto.setId(doc.getId());
            dto.setAmount(doc.getAmount());
            dto.setProjectStatus(doc.getProjectStatus());
            dto.setPeriod(doc.getPeriod());
            dto.setName(doc.getName());
            dto.setDescription(doc.getDescription());
            list.add(dto);
        }

        // 6. 封装 PageVO
        PageVO<ProjectDTO> pageVO = new PageVO<>();
        pageVO.setContent(list);
        pageVO.setTotal(searchHits.getTotalHits());
        pageVO.setPageNo(pageNo);
        pageVO.setPageSize(pageSize);
        return pageVO;
    }

}
