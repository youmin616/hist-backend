# MyBatis 自定义 SQL XML 目录

自定义 SQL 的 XML 映射文件放这里（如 `XxxMapper.xml`）。

目前项目全部使用 MyBatis-Plus `BaseMapper` 与条件构造器，无 XML 映射文件。
如后续加入 XML，需在 `application.yml` 的 mybatis-plus 节点配置：

```yaml
mybatis-plus:
  mapper-locations: classpath:mybatis/mapper/*.xml
```
