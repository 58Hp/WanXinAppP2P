FROM docker.elastic.co/elasticsearch/elasticsearch:8.11.4

# 安装 IK 中文分词插件（版本与 ES 保持一致）
# 官方下载地址：https://get.infini.cloud/elasticsearch/analysis-ik/{es版本}
RUN bin/elasticsearch-plugin install --batch https://get.infini.cloud/elasticsearch/analysis-ik/8.11.4
