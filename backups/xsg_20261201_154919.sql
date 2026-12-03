-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: xsg
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ai_collect_log`
--

DROP TABLE IF EXISTS `ai_collect_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_collect_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `trigger_type` varchar(16) DEFAULT NULL COMMENT '瑙﹀彂鏂瑰紡: MANUAL鎵嬪姩/SCHEDULED瀹氭椂',
  `section_code` varchar(64) DEFAULT NULL COMMENT '鏉垮潡缂栫爜',
  `fetched` int DEFAULT '0' COMMENT '鎶撳彇鏉℃暟',
  `inserted` int DEFAULT '0' COMMENT '鏂板叆搴撴潯鏁�',
  `duplicated` int DEFAULT '0' COMMENT '閲嶅璺宠繃鏉℃暟',
  `filtered` int DEFAULT '0' COMMENT '鏁忔劅璇嶈繃婊ゆ潯鏁�',
  `duration_ms` bigint DEFAULT NULL COMMENT '鑰楁椂(姣)',
  `message` varchar(500) DEFAULT NULL COMMENT '鎵ц鎽樿淇℃伅',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_section` (`section_code`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI閲囬泦杩愯鏃ュ織';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_collect_log`
--

LOCK TABLES `ai_collect_log` WRITE;
/*!40000 ALTER TABLE `ai_collect_log` DISABLE KEYS */;
INSERT INTO `ai_collect_log` VALUES (1,'MANUAL','ACHIEVEMENT',30,0,0,0,334,'来源1个, 成功1个, 失败0个','2026-12-01 13:53:52'),(2,'MANUAL','CULTURE',30,0,0,0,187,'来源1个, 成功1个, 失败0个','2026-12-01 13:53:52'),(3,'MANUAL','ACHIEVEMENT',30,0,0,30,201,'来源1个, 成功1个, 失败0个','2026-12-01 13:55:49'),(4,'MANUAL','CULTURE',30,0,0,30,120,'来源1个, 成功1个, 失败0个','2026-12-01 13:55:49'),(5,'MANUAL','MORAL',0,0,0,0,5,'来源0个, 成功0个, 失败0个','2026-12-01 13:55:49'),(6,'MANUAL','ACHIEVEMENT',30,2,0,28,216,'来源1个, 成功1个, 失败0个','2026-12-01 13:58:45'),(7,'MANUAL','CULTURE',30,11,2,17,154,'来源1个, 成功1个, 失败0个','2026-12-01 13:58:45'),(8,'MANUAL','MORAL',0,0,0,0,5,'来源0个, 成功0个, 失败0个','2026-12-01 13:58:45'),(9,'MANUAL','HISTORY',0,0,0,0,4,'来源0个, 成功0个, 失败0个','2026-12-01 13:58:45');
/*!40000 ALTER TABLE `ai_collect_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_keyword`
--

DROP TABLE IF EXISTS `ai_keyword`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_keyword` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `section_code` varchar(64) NOT NULL COMMENT '鏉垮潡缂栫爜',
  `keyword` varchar(128) NOT NULL COMMENT '鎺㈡煡鍏抽敭璇�',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鍚敤 0鍋滅敤',
  PRIMARY KEY (`id`),
  KEY `idx_section` (`section_code`)
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI鎺㈡煡璇嶅簱琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_keyword`
--

LOCK TABLES `ai_keyword` WRITE;
/*!40000 ALTER TABLE `ai_keyword` DISABLE KEYS */;
INSERT INTO `ai_keyword` VALUES (3,'HISTORY','校史',1),(4,'HISTORY','建校',1),(5,'HISTORY','连冈',1),(6,'HISTORY','前身',1),(7,'HISTORY','更名',1),(8,'HISTORY','红色',1),(9,'HISTORY','苏区',1),(10,'TEACHER','教师',1),(11,'TEACHER','名师',1),(12,'TEACHER','教研',1),(13,'TEACHER','课题',1),(14,'TEACHER','公开课',1),(15,'TEACHER','评优',1),(16,'TEACHER','表彰',1),(17,'MORAL','党建',1),(18,'MORAL','德育',1),(19,'MORAL','思政',1),(20,'MORAL','志愿',1),(21,'MORAL','文明校园',1),(22,'ACHIEVEMENT','高考',1),(23,'ACHIEVEMENT','中考',1),(24,'ACHIEVEMENT','竞赛',1),(25,'ACHIEVEMENT','获奖',1),(26,'ACHIEVEMENT','清华',1),(27,'ACHIEVEMENT','北大',1),(28,'ACHIEVEMENT','本科',1),(29,'ACHIEVEMENT','喜报',1),(30,'ACHIEVEMENT','成绩',1),(31,'CULTURE','校园',1),(32,'CULTURE','活动',1),(33,'CULTURE','艺术节',1),(34,'CULTURE','社团',1),(35,'CULTURE','研学',1),(36,'CULTURE','运动会',1),(37,'CULTURE','文化节',1),(38,'ALUMNI','校友',1),(39,'ALUMNI','捐资',1),(40,'ALUMNI','回访',1),(41,'ALUMNI','返校',1),(42,'ALUMNI','基金会',1),(43,'FUTURE','规划',1),(44,'FUTURE','建设',1),(45,'FUTURE','二期',1),(46,'FUTURE','扩建',1),(47,'FUTURE','新校区',1),(48,'ACHIEVEMENT','教育',1),(49,'ACHIEVEMENT','学校',1),(50,'ACHIEVEMENT','学生',1),(51,'ACHIEVEMENT','校园',1),(52,'ACHIEVEMENT','一中',1),(53,'MORAL','文明实践',1),(54,'MORAL','宣讲',1),(55,'MORAL','全会',1),(56,'MORAL','爱国主义',1),(57,'HISTORY','红军',1),(58,'HISTORY','长征',1),(59,'HISTORY','爱国主义',1),(60,'HISTORY','革命',1),(61,'TEACHER','培训班',1),(62,'TEACHER','教学',1),(63,'FUTURE','项目',1),(64,'ALUMNI','台胞',1),(65,'ALUMNI','祖地',1),(66,'ALUMNI','爱心',1);
/*!40000 ALTER TABLE `ai_keyword` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_material`
--

DROP TABLE IF EXISTS `ai_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `section_code` varchar(64) NOT NULL COMMENT '鏉垮潡缂栫爜',
  `title` varchar(255) DEFAULT NULL COMMENT '鏍囬',
  `summary` varchar(1000) DEFAULT NULL COMMENT '鎽樿',
  `source_url` varchar(500) DEFAULT NULL COMMENT '鏉ユ簮URL',
  `source_name` varchar(128) DEFAULT NULL COMMENT '鏉ユ簮鍚嶇О',
  `content` longtext COMMENT '姝ｆ枃',
  `ai_tags` varchar(500) DEFAULT NULL COMMENT 'AI鏍囩',
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT '鐘舵��: PENDING寰呭/ADOPTED宸查噰鐢�/DISCARDED宸插簾寮�',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '瀹℃牳鎰忚',
  `collected_at` datetime DEFAULT NULL COMMENT '閲囬泦鏃堕棿',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_section` (`section_code`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI绱犳潗姹犺〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_material`
--

LOCK TABLES `ai_material` WRITE;
/*!40000 ALTER TABLE `ai_material` DISABLE KEYS */;
INSERT INTO `ai_material` VALUES (5,'ACHIEVEMENT','宁化：乐享运动强体魄 健康校园向未来','【AI摘要】本条为宁化县政府·宁化要闻采集到的相关内容「宁化：乐享运动强体魄 健康校园向未来」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261110_2335166.htm','宁化县政府·宁化要闻','','校园,康校,动强体,向未来','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(6,'ACHIEVEMENT','宁化县翠城幼儿园开展“119”全国消防日宣传教育系列活动','【AI摘要】本条为宁化县政府·宁化要闻采集到的相关内容「宁化县翠城幼儿园开展“119”全国消防日宣传教育系列活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261109_2334837.htm','宁化县政府·宁化要闻','','教育,消防日宣,儿园,日宣传','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(7,'CULTURE','宁化县开展“中医夜市”便民服务活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化县开展“中医夜市”便民服务活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261130_2339847.htm','宁化县政府·政务公开','','活动,中医夜,便民服务,服务活','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(8,'TEACHER','市委党校管理学教研组来宁化县委党校开展“结对子”共建活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「市委党校管理学教研组来宁化县委党校开展“结对子”共建活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261130_2339846.htm','宁化县政府·政务公开','','教研,委党校,党校,委党','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(9,'CULTURE','宁化县开展“声起文昌·薪传翠城”第8期常态化公共文化活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化县开展“声起文昌·薪传翠城”第8期常态化公共文化活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261124_2338553.htm','宁化县政府·政务公开','','活动,常态化,常态,起文昌','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(10,'HISTORY','宁化举行纪念中国工农红军长征胜利90周年自行车骑行活动（福建宁化站）','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化举行纪念中国工农红军长征胜利90周年自行车骑行活动（福建宁化站）」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261124_2338554.htm','宁化县政府·政务公开','','红军,长征,宁化,国工,纪念','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(11,'CULTURE','宁化县开展“深入贯彻《信访工作条例》全面推进信访工作法治化”主题宣传活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化县开展“深入贯彻《信访工作条例》全面推进信访工作法治化”主题宣传活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261123_2338098.htm','宁化县政府·政务公开','','活动,访工作,访工,工作','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(12,'MORAL','宁化石壁镇开展党的二十届五中全会精神宣讲活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化石壁镇开展党的二十届五中全会精神宣讲活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261123_2338097.htm','宁化县政府·政务公开','','宣讲,全会,届五,化石壁,二十届','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(13,'CULTURE','福建省第十八届运动会行业部气排球比赛在宁化开赛','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「福建省第十八届运动会行业部气排球比赛在宁化开赛」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261117_2336712.htm','宁化县政府·政务公开','','运动会,十八届,业部,气排球比','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(14,'CULTURE','宁化：开展“声起文昌·薪传翠城”第7期常态化公共文化活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化：开展“声起文昌·薪传翠城”第7期常态化公共文化活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261117_2336706.htm','宁化县政府·政务公开','','活动,常态化,常态,起文昌','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(15,'MORAL','宁化济村乡举行学习贯彻党的二十届五中全会精神主题宣讲比赛海选活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化济村乡举行学习贯彻党的二十届五中全会精神主题宣讲比赛海选活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261117_2336642.htm','宁化县政府·政务公开','','宣讲,全会,乡举行学,届五,村乡举','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(16,'HISTORY','宁化石壁镇：开展爱国主义主题宣传活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化石壁镇：开展爱国主义主题宣传活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261117_2336641.htm','宁化县政府·政务公开','','爱国主义,活动,化石壁,国主义主','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0),(17,'CULTURE','宁化县开展“声起文昌·薪传翠城”第6期常态化公共文化活动','【AI摘要】本条为宁化县政府·政务公开采集到的相关内容「宁化县开展“声起文昌·薪传翠城”第6期常态化公共文化活动」, 详情见来源链接。','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/202611/t20261110_2335168.htm','宁化县政府·政务公开','','活动,常态化,常态,起文昌','PENDING',NULL,'2026-12-01 13:58:46','2026-12-01 13:58:45','2026-12-01 13:58:45',0);
/*!40000 ALTER TABLE `ai_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_materials`
--

DROP TABLE IF EXISTS `ai_materials`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_materials` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `summary` text,
  `source` varchar(64) DEFAULT NULL,
  `source_date` varchar(10) DEFAULT NULL,
  `board` varchar(32) DEFAULT NULL,
  `status` varchar(16) DEFAULT '待审',
  `discard_reason` text,
  `adopted_to` varchar(128) DEFAULT NULL,
  `created_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_materials`
--

LOCK TABLES `ai_materials` WRITE;
/*!40000 ALTER TABLE `ai_materials` DISABLE KEYS */;
INSERT INTO `ai_materials` VALUES (1,'宁化一中举行建校98周年校庆筹备启动仪式','校庆筹备工作全面启动，数字化校史馆列为重点项目。','学校官网','2026-09-08','timeline','待审',NULL,NULL,'2026-09-08 08:00:00'),(2,'宁化一中3名教师获评福建省特级教师','省教育厅公布名单，我校 3 名教师入选。','地方媒体','2026-09-09','teachers','待审',NULL,NULL,'2026-09-09 09:00:00'),(3,'宁化一中高考成绩再创新高','本科上线率达 92%，创近年新高。','地方媒体','2026-09-10','honors','待审',NULL,NULL,'2026-09-10 10:00:00'),(4,'宁化一中举办第十五届校园文化艺术节','艺术节设合唱、书画、戏剧等专场。','学校官网','2026-09-11','culture','待审',NULL,NULL,'2026-09-11 11:00:00'),(5,'宁化一中78届校友返校捐赠教学设备','校友返校并捐赠多媒体教学设备一批。','公众号','2026-09-12','alumni','待审',NULL,NULL,'2026-09-12 12:00:00'),(6,'宁化一中新教学楼封顶仪式举行','新教学楼主体结构顺利封顶。','学校官网','2026-09-13','events','待审',NULL,NULL,'2026-09-13 13:00:00'),(7,'宁化一中举行2026年秋季开学典礼','开学典礼暨表彰大会在运动场举行。','学校官网','2026-09-07','events','已采用',NULL,'contents(events)','2026-09-07 08:30:00'),(8,'某培训机构借校庆名义发布招生广告','与学校无关的商业信息。','公众号','2026-09-09','culture','已废弃','商业广告，与校史无关',NULL,'2026-09-09 14:00:00'),(9,'校友聚会短视频在网络流传','内容未经核实，来源不明。','地方媒体','2026-09-10','alumni','已废弃','来源不可靠',NULL,'2026-09-10 15:00:00');
/*!40000 ALTER TABLE `ai_materials` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_rules`
--

DROP TABLE IF EXISTS `ai_rules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_rules` (
  `id` int NOT NULL AUTO_INCREMENT,
  `board` varchar(32) DEFAULT NULL,
  `keywords` varchar(255) DEFAULT NULL,
  `source_type` varchar(32) DEFAULT NULL,
  `frequency` varchar(32) DEFAULT NULL,
  `enabled` int DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_rules`
--

LOCK TABLES `ai_rules` WRITE;
/*!40000 ALTER TABLE `ai_rules` DISABLE KEYS */;
INSERT INTO `ai_rules` VALUES (1,'timeline','校史,校庆,百年,校志','学校官网','每日',1),(2,'teachers','教师,名师,教研,教学','公众号','每日',1),(3,'honors','获奖,荣誉,竞赛,达标','地方媒体','每周',1),(4,'culture','校园,文化,艺术节,客家','公众号','每日',1),(5,'alumni','校友,捐赠,返校,奖学金','公众号','每周',1),(6,'events','仪式,落成,开学,现场会','学校官网','每日',1);
/*!40000 ALTER TABLE `ai_rules` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_source`
--

DROP TABLE IF EXISTS `ai_source`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_source` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `section_code` varchar(64) DEFAULT NULL COMMENT '鏉垮潡缂栫爜',
  `source_name` varchar(128) DEFAULT NULL COMMENT '鏉ユ簮鍚嶇О',
  `source_url` varchar(500) DEFAULT NULL COMMENT '鏉ユ簮URL(RSS/Atom)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鍚敤 0鍋滅敤',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_section` (`section_code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI鎺㈡煡鏉ユ簮(RSS)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_source`
--

LOCK TABLES `ai_source` WRITE;
/*!40000 ALTER TABLE `ai_source` DISABLE KEYS */;
INSERT INTO `ai_source` VALUES (1,'ACHIEVEMENT','宁化县政府·宁化要闻','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/',1,'2026-12-01 13:23:01','2026-12-01 13:23:01',0),(2,'CULTURE','宁化县政府·政务公开','http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/',1,'2026-12-01 13:23:01','2026-12-01 13:58:27',0);
/*!40000 ALTER TABLE `ai_source` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `announcements`
--

DROP TABLE IF EXISTS `announcements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `announcements` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `content` text,
  `collect_type` varchar(64) DEFAULT NULL,
  `start_date` varchar(10) DEFAULT NULL,
  `end_date` varchar(10) DEFAULT NULL,
  `is_open` int DEFAULT '1',
  `created_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `announcements`
--

LOCK TABLES `announcements` WRITE;
/*!40000 ALTER TABLE `announcements` DISABLE KEYS */;
INSERT INTO `announcements` VALUES (1,'宁化一中百年校史史料征集公告','为筹建数字化校史馆，面向海内外校友及社会各界征集校史资料：各历史时期的照片、影像、毕业证书、奖状、教材教具、回忆录等。凡提供珍贵史料者，将在校史馆捐赠墙署名致谢。','综合征集','2026-04-01','2026-12-31',1,'2026-09-14 11:50:45'),(2,'「老照片·老物件」专题征集','专题征集 2000 年以前的老照片与老物件，包括校园风貌、师生合影、课堂场景、文体活动等影像资料。','老照片','2026-05-01','2026-11-30',1,'2026-09-14 11:50:45');
/*!40000 ALTER TABLE `announcements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `backup_record`
--

DROP TABLE IF EXISTS `backup_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `backup_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `file_name` varchar(255) DEFAULT NULL COMMENT '澶囦唤鏂囦欢鍚�',
  `file_path` varchar(500) DEFAULT NULL COMMENT '澶囦唤鏂囦欢璺緞',
  `file_size` bigint DEFAULT NULL COMMENT '鏂囦欢澶у皬(瀛楄妭)',
  `backup_type` varchar(16) DEFAULT NULL COMMENT '澶囦唤绫诲瀷: DAILY鏃�/MONTHLY鏈�/MANUAL鎵嬪姩',
  `status` varchar(16) DEFAULT NULL COMMENT '鐘舵��: SUCCESS/FAIL',
  `message` varchar(500) DEFAULT NULL COMMENT '澶囨敞/閿欒淇℃伅',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='澶囦唤璁板綍';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `backup_record`
--

LOCK TABLES `backup_record` WRITE;
/*!40000 ALTER TABLE `backup_record` DISABLE KEYS */;
INSERT INTO `backup_record` VALUES (1,'xsg_20261021_121339.sql','F:\\planb\\校史馆\\xsg-server\\.\\backups\\xsg_20261021_121339.sql',96993,'MANUAL','SUCCESS','备份成功','2026-10-21 12:13:39'),(2,'xsg_20261123_032000.sql','F:\\planb\\校史馆\\xsg-server\\.\\backups\\xsg_20261123_032000.sql',113483,'DAILY','SUCCESS','备份成功','2026-11-23 03:20:00');
/*!40000 ALTER TABLE `backup_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `budgets`
--

DROP TABLE IF EXISTS `budgets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `budgets` (
  `id` int NOT NULL AUTO_INCREMENT,
  `category` varchar(64) DEFAULT NULL,
  `amount` double DEFAULT '0',
  `used` double DEFAULT '0',
  `reserved` double DEFAULT '0',
  `note` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `budgets`
--

LOCK TABLES `budgets` WRITE;
/*!40000 ALTER TABLE `budgets` DISABLE KEYS */;
INSERT INTO `budgets` VALUES (1,'软件开发',280000,120000,40000,'平台前后端开发与接口联调'),(2,'硬件采购',150000,90000,30000,'服务器、触摸一体机、扫描设备'),(3,'史料数字化',80000,25000,10000,'老照片与档案扫描修复外包'),(4,'展陈设计',60000,0,20000,'线下展馆与线上展厅视觉设计'),(5,'宣传推广',30000,5000,0,'征集公告投放与校庆宣传'),(6,'不可预见费',20000,0,0,'机动预留');
/*!40000 ALTER TABLE `budgets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `col_campaign`
--

DROP TABLE IF EXISTS `col_campaign`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `col_campaign` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `title` varchar(255) NOT NULL COMMENT '娲诲姩鏍囬',
  `content` text COMMENT '娲诲姩璇存槑',
  `cover_file_id` bigint DEFAULT NULL COMMENT '灏侀潰鏂囦欢ID',
  `start_time` datetime DEFAULT NULL COMMENT '寮�濮嬫椂闂�',
  `end_time` datetime DEFAULT NULL COMMENT '缁撴潫鏃堕棿',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '鐘舵��',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '娴忚娆℃暟',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='寰侀泦娲诲姩琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `col_campaign`
--

LOCK TABLES `col_campaign` WRITE;
/*!40000 ALTER TABLE `col_campaign` DISABLE KEYS */;
INSERT INTO `col_campaign` VALUES (2,'校史资料有奖征集','面向全校师生、离退休教师、海内外校友征集老照片、老证件、校史故事等珍贵资料。',NULL,'2026-01-01 00:00:00','2027-12-31 23:59:59','PUBLISHED',9,'2026-10-21 11:56:15','2026-10-21 11:56:15',0),(3,'QWQW','21121',NULL,'2026-11-30 00:00:00','2026-12-01 00:00:00','PUBLISHED',0,'2026-11-30 16:34:46','2026-12-01 12:47:39',1),(4,'1','1',NULL,'2027-01-04 00:00:00','2027-01-05 00:00:00','PUBLISHED',4,'2026-12-01 12:54:53','2026-12-01 13:15:26',1);
/*!40000 ALTER TABLE `col_campaign` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `col_submission`
--

DROP TABLE IF EXISTS `col_submission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `col_submission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `campaign_id` bigint NOT NULL COMMENT '寰侀泦娲诲姩ID',
  `contributor_name` varchar(64) DEFAULT NULL COMMENT '鎶曠浜哄鍚�',
  `contact` varchar(128) DEFAULT NULL COMMENT '鑱旂郴鏂瑰紡',
  `is_anonymous` tinyint NOT NULL DEFAULT '0' COMMENT '鏄惁鍖垮悕: 1鏄� 0鍚�',
  `material_type` varchar(32) DEFAULT NULL COMMENT '璧勬枡绫诲瀷',
  `title` varchar(255) DEFAULT NULL COMMENT '璧勬枡鏍囬',
  `description` text COMMENT '璧勬枡鎻忚堪',
  `era` varchar(64) DEFAULT NULL COMMENT '鎵�灞炲勾浠�',
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT '鐘舵��: PENDING寰呭/APPROVED閫氳繃/REJECTED椹冲洖',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '瀹℃牳鎰忚',
  `donor_info` varchar(500) DEFAULT NULL COMMENT '鎹愯禒浜轰俊鎭�',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_campaign` (`campaign_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎶曠琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `col_submission`
--

LOCK TABLES `col_submission` WRITE;
/*!40000 ALTER TABLE `col_submission` DISABLE KEYS */;
INSERT INTO `col_submission` VALUES (3,2,'王德发老师',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','王德发老师','2026-10-21 11:56:15','2026-12-01 12:47:39',1),(4,2,'1985届校友陈明远',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','1985届校友陈明远','2026-10-21 11:56:15','2026-12-01 12:47:39',1),(5,2,'退休教师林秀兰',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','退休教师林秀兰','2026-10-21 11:56:15','2026-12-01 12:47:39',1),(6,4,'2','1',0,'TEXT','1','1','2','APPROVED','','2','2026-12-01 12:55:20','2026-12-01 13:04:17',1),(7,4,'验证教师',NULL,0,'TEXT','1985年教学楼落成','见证教学楼落成典礼','1985','APPROVED','史料属实',NULL,'2026-12-01 13:01:04','2026-12-01 13:01:04',1),(8,2,'12','12',0,'TEXT','12','12','12','PENDING',NULL,NULL,'2026-12-01 13:04:37','2026-12-01 14:47:14',1),(9,2,'4','6',0,'IMAGE','1','3','2','PENDING',NULL,NULL,'2026-12-01 14:46:43','2026-12-01 14:47:12',1);
/*!40000 ALTER TABLE `col_submission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `col_submission_file`
--

DROP TABLE IF EXISTS `col_submission_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `col_submission_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `submission_id` bigint NOT NULL COMMENT '鎶曠ID',
  `file_id` bigint NOT NULL COMMENT '鏂囦欢ID(sys_file)',
  PRIMARY KEY (`id`),
  KEY `idx_submission` (`submission_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎶曠闄勪欢琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `col_submission_file`
--

LOCK TABLES `col_submission_file` WRITE;
/*!40000 ALTER TABLE `col_submission_file` DISABLE KEYS */;
/*!40000 ALTER TABLE `col_submission_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `collections`
--

DROP TABLE IF EXISTS `collections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collections` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(64) DEFAULT NULL,
  `contact` varchar(128) DEFAULT NULL,
  `type` varchar(16) DEFAULT NULL,
  `era` varchar(32) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `file_path` varchar(255) DEFAULT NULL,
  `file_type` varchar(16) DEFAULT NULL,
  `board` varchar(32) DEFAULT NULL,
  `announcement_id` int DEFAULT NULL,
  `status` varchar(16) DEFAULT '待初审',
  `reject_reason` text,
  `created_at` varchar(19) DEFAULT NULL,
  `review1_by` varchar(64) DEFAULT NULL,
  `review1_at` varchar(19) DEFAULT NULL,
  `review2_by` varchar(64) DEFAULT NULL,
  `review2_at` varchar(19) DEFAULT NULL,
  `review3_by` varchar(64) DEFAULT NULL,
  `review3_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collections`
--

LOCK TABLES `collections` WRITE;
/*!40000 ALTER TABLE `collections` DISABLE KEYS */;
INSERT INTO `collections` VALUES (1,'陈国栋','0598-6800001','图片','1950年代','1956年全体师生合影','黑白照片，摄于老校区礼堂前，画面清晰。',NULL,NULL,'timeline',1,'已通过',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45','admin','2026-09-14 11:50:45'),(2,'匿名',NULL,'文档','1980年代','1983年高考录取喜报底稿','油印底稿一份，记录了当年录取去向。',NULL,NULL,'events',1,'已通过',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45','admin','2026-09-14 11:50:45'),(3,'刘婉清','liuwq@example.com','图片','1990年代','1992年校运动会开幕式','彩色照片一组，含入场式与比赛场景。',NULL,NULL,'culture',2,'已通过',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45','admin','2026-09-14 11:50:45'),(4,'黄文彬','13800000002','实物','1970年代','1975年校办工厂生产的教具','木质几何教具一套，保存完好。',NULL,NULL,'honors',1,'已通过',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45','admin','2026-09-14 11:50:45'),(5,'吴建华','13800000003','视频','2000年代','2003年新校区落成典礼录像','DV 拍摄，时长约 40 分钟。',NULL,NULL,'events',1,'待终审',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45',NULL,NULL),(6,'校友','alumni85@example.com','图片','1980年代','85届高三(2)班毕业照','含班主任与任课教师 8 人。',NULL,NULL,'alumni',2,'待终审',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45',NULL,NULL),(7,'罗春花','13800000005','图片','1960年代','1964年劳动课场景照片','学生在学农基地劳动。',NULL,NULL,'culture',1,'待复审',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45',NULL,NULL,NULL,NULL),(8,'匿名',NULL,'文档','民国','1930年代校长手书信函','毛笔信函两页，涉及学校筹款事宜。',NULL,NULL,'timeline',1,'待复审',NULL,'2026-09-14 11:50:45','editor','2026-09-14 11:50:45',NULL,NULL,NULL,NULL),(9,'张小峰','13800000007','图片','2010年代','2015年百年银杏秋景','校园古银杏秋季全景航拍。',NULL,NULL,'culture',2,'待初审',NULL,'2026-09-14 11:50:45',NULL,NULL,NULL,NULL,NULL,NULL),(10,'林一鸣','linym@example.com','文档','1990年代','1996年校庆文艺演出节目单','铅印节目单一份。',NULL,NULL,'events',1,'待初审',NULL,'2026-09-14 11:50:45',NULL,NULL,NULL,NULL,NULL,NULL),(11,'周某人','13800000009','图片','2010年代','某商业活动现场照片','与校史无关。',NULL,NULL,'culture',1,'已驳回','内容与校史征集主题无关','2026-09-14 11:50:45','editor','2026-09-14 11:50:45',NULL,NULL,NULL,NULL),(12,'郑某人',NULL,'文档','2000年代','个人随笔一篇','个人回忆随笔，史实无法核实。',NULL,NULL,'alumni',1,'已驳回','所述史实缺乏佐证，建议补充材料后再投','2026-09-14 11:50:45','editor','2026-09-14 11:50:45','reviewer','2026-09-14 11:50:45',NULL,NULL);
/*!40000 ALTER TABLE `collections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `content_versions`
--

DROP TABLE IF EXISTS `content_versions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `content_versions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `content_id` int DEFAULT NULL,
  `version` int DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `year` varchar(16) DEFAULT NULL,
  `summary` text,
  `body` text,
  `image` varchar(255) DEFAULT NULL,
  `sort` int DEFAULT NULL,
  `published` int DEFAULT NULL,
  `saved_at` varchar(19) DEFAULT NULL,
  `saved_by` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `content_versions`
--

LOCK TABLES `content_versions` WRITE;
/*!40000 ALTER TABLE `content_versions` DISABLE KEYS */;
/*!40000 ALTER TABLE `content_versions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contents`
--

DROP TABLE IF EXISTS `contents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contents` (
  `id` int NOT NULL AUTO_INCREMENT,
  `board` varchar(32) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `year` varchar(16) DEFAULT NULL,
  `summary` text,
  `body` text,
  `image` varchar(255) DEFAULT NULL,
  `sort` int DEFAULT '0',
  `published` int DEFAULT '1',
  `created_at` varchar(19) DEFAULT NULL,
  `updated_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contents`
--

LOCK TABLES `contents` WRITE;
/*!40000 ALTER TABLE `contents` DISABLE KEYS */;
INSERT INTO `contents` VALUES (1,'timeline','创校之初（1927）','1927','宁化县立初级中学创立，首届招生两班，开启了宁化现代中等教育的篇章。','宁化县立初级中学创立，首届招生两班，开启了宁化现代中等教育的篇章。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(2,'timeline','抗战烽火中的坚守（1938）','1938','抗战时期学校坚持办学，师生在艰苦条件下弦歌不辍。','抗战时期学校坚持办学，师生在艰苦条件下弦歌不辍。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(3,'timeline','更名宁化县第一中学（1956）','1956','学校扩办高中，正式定名为福建省宁化第一中学。','学校扩办高中，正式定名为福建省宁化第一中学。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(4,'timeline','迁建新校区（2003）','2003','占地 200 余亩的新校区落成启用，办学条件实现跨越式提升。','占地 200 余亩的新校区落成启用，办学条件实现跨越式提升。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(5,'timeline','创建省一级达标高中（2011）','2011','学校通过福建省一级达标高中评估验收。','学校通过福建省一级达标高中评估验收。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(6,'timeline','迈向百年（2026）','2026','启动数字化校史馆建设，迎接建校百年华诞。','启动数字化校史馆建设，迎接建校百年华诞。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(7,'teachers','特级教师 张世荣','2024','福建省特级教师，从教 32 年，主持省级课题 3 项。','福建省特级教师，从教 32 年，主持省级课题 3 项。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(8,'teachers','语文教研组','2023','市级优秀教研组，形成『读写共生』教学特色。','市级优秀教研组，形成『读写共生』教学特色。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(9,'teachers','青年教师 吴晓芸','2025','获省青年教师教学技能大赛一等奖。','获省青年教师教学技能大赛一等奖。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(10,'teachers','名班主任 李国华','2022','三明市名班主任工作室领衔人，所带班级多次获评省级先进班集体。','三明市名班主任工作室领衔人，所带班级多次获评省级先进班集体。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(11,'teachers','数学名师工作室','2024','名师工作室落户我校，辐射全县数学教学。','名师工作室落户我校，辐射全县数学教学。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(12,'teachers','外教交流项目','2021','与海外友好学校互派教师，拓宽国际视野。','与海外友好学校互派教师，拓宽国际视野。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(13,'honors','福建省文明校园','2023','学校获评第二届福建省文明校园。','学校获评第二届福建省文明校园。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(14,'honors','全国青少年校园足球特色学校','2019','入选全国青少年校园足球特色学校名单。','入选全国青少年校园足球特色学校名单。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(15,'honors','省一级达标高中','2011','通过福建省一级达标高中评估。','通过福建省一级达标高中评估。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(16,'honors','物理竞赛省一等奖','2025','学子获全国中学生物理竞赛省级一等奖。','学子获全国中学生物理竞赛省级一等奖。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(17,'honors','市田径运动会团体第一','2024','获市中小学生田径运动会高中组团体总分第一名。','获市中小学生田径运动会高中组团体总分第一名。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(18,'honors','省课改基地校','2022','入选省级基础教育课程改革基地校。','入选省级基础教育课程改革基地校。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(19,'culture','校训：崇德 博学 笃行 创新','—','八字校训激励一代代宁一学子立德立行、追求卓越。','八字校训激励一代代宁一学子立德立行、追求卓越。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(20,'culture','校歌《翠江之畔》','1998','校歌传唱近三十年，每逢重大活动师生齐唱。','校歌传唱近三十年，每逢重大活动师生齐唱。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(21,'culture','百年银杏','—','校园古银杏树龄逾百年，是宁一人的精神地标。','校园古银杏树龄逾百年，是宁一人的精神地标。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(22,'culture','校园文化艺术节','2025','第十五届校园文化艺术节举办，涵盖合唱、书画、戏剧等专场。','第十五届校园文化艺术节举办，涵盖合唱、书画、戏剧等专场。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(23,'culture','客家文化进校园','2024','客家山歌、木偶戏等非遗项目走进课堂。','客家山歌、木偶戏等非遗项目走进课堂。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(24,'culture','成人礼','2025','高三学子在银杏树下举行十八岁成人礼。','高三学子在银杏树下举行十八岁成人礼。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(25,'alumni','78届校友返校捐赠','2023','78届校友集体返校，向母校捐赠多媒体教学设备一批。','78届校友集体返校，向母校捐赠多媒体教学设备一批。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(26,'alumni','青年科学家 陈立群','2024','85届校友，中科院研究员，在材料科学领域成果卓著。','85届校友，中科院研究员，在材料科学领域成果卓著。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(27,'alumni','上海校友会成立','2022','宁化一中上海校友会成立，凝聚在沪校友力量。','宁化一中上海校友会成立，凝聚在沪校友力量。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(28,'alumni','『翠江奖学金』设立','2021','由校友捐资设立，每年奖励品学兼优学子。','由校友捐资设立，每年奖励品学兼优学子。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(29,'alumni','三代同堂校友家庭','2025','一个家庭三代人均毕业于宁化一中，回访母校共话变迁。','一个家庭三代人均毕业于宁化一中，回访母校共话变迁。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(30,'alumni','杰出校友励志报告会','2024','多位杰出校友回母校为高三学子作励志报告。','多位杰出校友回母校为高三学子作励志报告。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(31,'events','1927年 学校创立','1927','宁化县立初级中学成立。','宁化县立初级中学成立。（正文详见校史馆展陈。）',NULL,1,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(32,'events','1956年 定名宁化一中','1956','扩办高中，定名福建省宁化第一中学。','扩办高中，定名福建省宁化第一中学。（正文详见校史馆展陈。）',NULL,2,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(33,'events','1985年 首栋教学楼落成','1985','老校区首栋四层教学楼建成投用。','老校区首栋四层教学楼建成投用。（正文详见校史馆展陈。）',NULL,3,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(34,'events','2003年 新校区启用','2003','整体迁入翠江镇新校区。','整体迁入翠江镇新校区。（正文详见校史馆展陈。）',NULL,4,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(35,'events','2011年 通过省一级达标评估','2011','跻身省一级达标高中行列。','跻身省一级达标高中行列。（正文详见校史馆展陈。）',NULL,5,1,'2026-09-14 11:50:45','2026-09-14 11:50:45'),(36,'events','2026年 数字化校史馆启动','2026','数字化校史馆平台建设项目立项启动。','数字化校史馆平台建设项目立项启动。（正文详见校史馆展陈。）',NULL,6,1,'2026-09-14 11:50:45','2026-09-14 11:50:45');
/*!40000 ALTER TABLE `contents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lib_material`
--

DROP TABLE IF EXISTS `lib_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lib_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `category` varchar(32) NOT NULL COMMENT '鍒嗙被(鍥剧墖/瑙嗛/鏂囨。/鑽ｈ獕/浜虹墿/娲诲姩/澶т簨璁�/妗堜緥/鏍″簡)',
  `title` varchar(255) NOT NULL COMMENT '鏍囬',
  `description` text COMMENT '鎻忚堪',
  `file_id` bigint DEFAULT NULL COMMENT '鏂囦欢ID(sys_file)',
  `tags` varchar(500) DEFAULT NULL COMMENT '鏍囩(閫楀彿鍒嗛殧)',
  `year` varchar(16) DEFAULT NULL COMMENT '鎵�灞炲勾浠�/骞翠唬',
  `source` varchar(255) DEFAULT NULL COMMENT '鏉ユ簮',
  `source_type` varchar(32) DEFAULT NULL COMMENT '鏉ユ簮绫诲瀷(AI閲囬泦/浜哄伐涓婁紶/寰侀泦)',
  `status` varchar(32) NOT NULL DEFAULT 'ENABLED' COMMENT '鐘舵��',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='璧勬枡搴撹〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lib_material`
--

LOCK TABLES `lib_material` WRITE;
/*!40000 ALTER TABLE `lib_material` DISABLE KEYS */;
INSERT INTO `lib_material` VALUES (5,'大事记','1939年 学校创办','宁化县立初级中学成立，首届招生120人。',NULL,'建校,大事','1939','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:47:39',1),(6,'大事记','2005年 新校区落成','占地180亩的新校区正式启用，办学条件实现跨越式提升。',NULL,'新校区','2005','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:47:39',1),(7,'荣誉','福建省一级达标中学','2006年通过福建省一级达标中学评估验收。',NULL,'省级荣誉','2006','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:39:17',1),(8,'荣誉','全国校园足球特色学校','2018年获评全国青少年校园足球特色学校。',NULL,'国家级','2018','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:39:17',1),(9,'人物','张慧敏 特级教师','省级特级教师，全国优秀教师，从教32年，培养清华北大学生11人。',NULL,'名师,特级','1968','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:47:39',1),(10,'人物','李国强 杰出校友','1978届校友，中科院院士，材料科学领域著名专家。',NULL,'校友,院士','1956','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-12-01 12:47:39',1),(11,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','退休教师林秀兰','征集','ENABLED','2026-10-21 11:56:16','2026-12-01 12:47:39',1),(12,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','1985届校友陈明远','征集','ENABLED','2026-10-21 11:56:16','2026-12-01 12:47:39',1),(13,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','王德发老师','征集','ENABLED','2026-10-21 11:56:16','2026-12-01 12:47:39',1),(14,'大事记','1927年 连冈中学创办','宁化一中前身连冈中学创办，开启宁化现代中学教育先河。',NULL,'校史,建校','1927','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(15,'大事记','1957年 定名福建省宁化第一中学','历经宁明清三县联立初级中学、宁化县立初级中学、福建省立宁化中学等名称，1957年正式定名为\"福建省宁化第一中学\"。',NULL,'校史,更名','1957','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(16,'大事记','2024年 高考成绩喜报','2024年高考600分以上物理类149人、历史类12人，郑路、黄鑫预录取清华大学。',NULL,'高考,喜报','2024','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(17,'荣誉','福建省一级达标中学','学校通过福建省一级达标中学评估，办学水平获省级认定。',NULL,'省级荣誉','','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 12:39:17',1),(18,'人物','雷霁霖 中国工程院院士','1935—2015，宁化一中校友，海水鱼类养殖专家，中国工程院院士，被誉为\"中国海水鱼类养殖之父\"。',NULL,'校友,院士','1935','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(19,'人物','陈忠表 中远集团前总裁','1937年生，宁化一中校友，高级经济师，曾任中国远洋运输（集团）总公司总裁。',NULL,'校友,企业家','1937','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(20,'人物','范必勤 生物学家','1931年生，宁化一中校友，著名生物学家。',NULL,'校友,科学家','1931','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(21,'人物','张启舜 水利高级工程师','1937年生，宁化一中校友，教授级水利高级工程师、水电专家。',NULL,'校友,工程师','1937','公开网络资料','人工上传','ENABLED','2026-12-01 11:33:32','2026-12-01 11:33:32',0),(22,'荣誉','福建省一级达标高中','1996年通过省\"二级达标学校\"复查验收；2011年6月被福建省教育厅确认为\"一级达标高中\"；2018年调整为省\"二级达标学校\"；2022年重新评定为\"一级达标高中\"。',NULL,'省级,达标','2011','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(23,'荣誉','福建省文明校园','学校蝉联福建省第八至第十二届\"文明学校\"称号，并获评福建省第一、二届\"文明校园\"。',NULL,'省级,文明校园','','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(24,'荣誉','福建省\"五一劳动奖状\"','2016年获福建省\"五一劳动奖状\"。',NULL,'省级,劳动奖状','2016','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(25,'荣誉','福建省先进基层党组织','2021年，学校党总支获福建省先进基层党组织称号。',NULL,'党建,省级','2021','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(26,'荣誉','全国国防教育示范学校','2023年获评全国国防教育示范学校。',NULL,'国家级','2023','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(27,'荣誉','省绿色学校/篮球特色学校/航天特色学校','学校还先后获得省\"绿色学校\"、省\"篮球特色学校\"、省\"航天特色学校\"、市\"素质教育先进学校\"等省市级荣誉30余项。',NULL,'特色学校','','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(28,'大事记','2011年 获评省一级达标高中','2011年6月，学校被福建省教育厅确认为\"一级达标高中\"；同年高考章元珏、吴俊杰两名同学被清华大学录取。',NULL,'荣誉,达标','2011','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(29,'大事记','2017年 6名学子录取清华北大','2017年高考，宁化一中6名学生被清华北大录取（5人北京大学、1人清华大学）。',NULL,'高考,清北','2017','公开网络资料','人工上传','ENABLED','2026-12-01 12:39:17','2026-12-01 12:39:17',0),(30,'文档','1','1',NULL,NULL,'2','2','征集','ENABLED','2026-12-01 12:55:27','2026-12-01 12:55:27',0),(31,'大事记','1985年教学楼落成','见证教学楼落成典礼',NULL,NULL,'1985','验证教师','征集','ENABLED','2026-12-01 13:01:04','2026-12-01 13:01:04',1);
/*!40000 ALTER TABLE `lib_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `library`
--

DROP TABLE IF EXISTS `library`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `library` (
  `id` int NOT NULL AUTO_INCREMENT,
  `category` varchar(32) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `year` varchar(16) DEFAULT NULL,
  `tags` varchar(255) DEFAULT NULL,
  `source` varchar(128) DEFAULT NULL,
  `file_path` varchar(255) DEFAULT NULL,
  `created_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `library`
--

LOCK TABLES `library` WRITE;
/*!40000 ALTER TABLE `library` DISABLE KEYS */;
INSERT INTO `library` VALUES (1,'图片','1956年全体师生合影','1956','合影,老校区','征集-陈国栋',NULL,'2026-09-14 11:50:45'),(2,'图片','1964年劳动课场景','1964','劳动课,学农','征集-罗春花',NULL,'2026-09-14 11:50:45'),(3,'图片','1992年校运动会开幕式','1992','运动会,开幕式','征集-刘婉清',NULL,'2026-09-14 11:50:45'),(4,'图片','老校区礼堂旧影','1962','建筑,礼堂','校档案室',NULL,'2026-09-14 11:50:45'),(5,'图片','2003年新校区全景','2003','新校区,航拍','校办公室',NULL,'2026-09-14 11:50:45'),(6,'视频','2003年新校区落成典礼录像','2003','典礼,录像','征集-吴建华',NULL,'2026-09-14 11:50:45'),(7,'视频','2015年校园艺术节汇演','2015','艺术节,汇演','校团委',NULL,'2026-09-14 11:50:45'),(8,'文字档案','1983年高考录取喜报底稿','1983','高考,喜报','征集-匿名',NULL,'2026-09-14 11:50:45'),(9,'文字档案','1930年代校长手书信函','1935','信函,校史','征集-匿名',NULL,'2026-09-14 11:50:45'),(10,'文字档案','1956年定名批复文件','1956','文件,定名','县档案馆',NULL,'2026-09-14 11:50:45'),(11,'文字档案','《宁化一中校志（初稿）》','2018','校志,编纂','校志办',NULL,'2026-09-14 11:50:45'),(12,'荣誉','福建省文明校园牌匾照片','2023','文明校园,省级','校办公室',NULL,'2026-09-14 11:50:45'),(13,'荣誉','省一级达标高中评估证书','2011','达标高中,省级','教务处',NULL,'2026-09-14 11:50:45'),(14,'荣誉','1975年校办工厂教具','1975','教具,实物','征集-黄文彬',NULL,'2026-09-14 11:50:45'),(15,'荣誉','物理竞赛省一等奖奖状','2025','竞赛,物理','教务处',NULL,'2026-09-14 11:50:45'),(16,'人物','特级教师张世荣事迹材料','2024','特级教师','教研室',NULL,'2026-09-14 11:50:45'),(17,'人物','老校长回忆录节选','1998','回忆录','校志办',NULL,'2026-09-14 11:50:45'),(18,'人物','校友陈立群简介','2024','校友,科学家','校友会',NULL,'2026-09-14 11:50:45'),(19,'大事记','1927年建校纪事','1927','建校','县志办',NULL,'2026-09-14 11:50:45'),(20,'大事记','2003年迁校纪事','2003','迁校','校办公室',NULL,'2026-09-14 11:50:45'),(21,'大事记','2011年达标评估纪事','2011','评估','教务处',NULL,'2026-09-14 11:50:45');
/*!40000 ALTER TABLE `library` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logs`
--

DROP TABLE IF EXISTS `logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `logs` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ts` varchar(19) DEFAULT NULL,
  `username` varchar(64) DEFAULT NULL,
  `role` varchar(16) DEFAULT NULL,
  `action` varchar(64) DEFAULT NULL,
  `detail` text,
  `ip` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logs`
--

LOCK TABLES `logs` WRITE;
/*!40000 ALTER TABLE `logs` DISABLE KEYS */;
INSERT INTO `logs` VALUES (1,'2026-09-14 11:50:45','admin','admin','系统初始化','数据库初始化，写入种子数据','127.0.0.1'),(2,'2026-09-14 11:50:45','admin','admin','创建任务','派发任务：平台后端接口开发','127.0.0.1'),(3,'2026-09-14 11:50:45','editor','editor','征集初审','初审通过：1956年全体师生合影','127.0.0.1'),(4,'2026-09-14 11:50:45','reviewer','reviewer','征集复审','复审通过：1956年全体师生合影','127.0.0.1'),(5,'2026-09-14 11:50:45','admin','admin','征集终审','终审通过：1956年全体师生合影，已自动入资料库','127.0.0.1'),(6,'2026-09-14 11:51:07','admin','admin','登录','登录成功','127.0.0.1'),(7,'2026-09-14 11:51:22','admin','admin','登录','登录成功','127.0.0.1'),(8,'2026-09-14 11:51:22','admin','admin','登录','登录成功','127.0.0.1');
/*!40000 ALTER TABLE `logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_budget_file`
--

DROP TABLE IF EXISTS `pm_budget_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_budget_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `project_id` bigint NOT NULL COMMENT '椤圭洰ID',
  `item_id` bigint DEFAULT NULL COMMENT '棰勭畻绉戠洰ID',
  `file_id` bigint NOT NULL COMMENT '鏂囦欢ID(sys_file)',
  `file_kind` varchar(32) DEFAULT NULL COMMENT '鏂囦欢绫诲埆(鍑瘉/鍚堝悓/鍙戠エ绛�)',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_item` (`item_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='棰勭畻褰掓。鏂囦欢琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_budget_file`
--

LOCK TABLES `pm_budget_file` WRITE;
/*!40000 ALTER TABLE `pm_budget_file` DISABLE KEYS */;
/*!40000 ALTER TABLE `pm_budget_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_budget_item`
--

DROP TABLE IF EXISTS `pm_budget_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_budget_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `project_id` bigint NOT NULL COMMENT '椤圭洰ID',
  `parent_id` bigint DEFAULT NULL COMMENT '鐖剁鐩甀D',
  `item_name` varchar(128) NOT NULL COMMENT '绉戠洰鍚嶇О',
  `amount` decimal(14,2) NOT NULL DEFAULT '0.00' COMMENT '棰勭畻閲戦',
  `used_amount` decimal(14,2) NOT NULL DEFAULT '0.00' COMMENT '宸茬敤閲戦',
  `reserved_amount` decimal(14,2) NOT NULL DEFAULT '0.00' COMMENT '閿佸畾閲戦',
  `purpose` varchar(500) DEFAULT NULL COMMENT '鐢ㄩ�旇鏄�',
  `sort` int NOT NULL DEFAULT '0' COMMENT '鎺掑簭',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='棰勭畻绉戠洰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_budget_item`
--

LOCK TABLES `pm_budget_item` WRITE;
/*!40000 ALTER TABLE `pm_budget_item` DISABLE KEYS */;
INSERT INTO `pm_budget_item` VALUES (5,2,NULL,'VR设备',300000.00,0.00,0.00,NULL,0,'2026-11-30 17:20:04','2026-12-01 12:47:39',1),(6,3,NULL,'3123',3000.00,0.00,0.00,'123',0,'2026-12-01 15:44:41','2026-12-01 15:44:41',0);
/*!40000 ALTER TABLE `pm_budget_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_outline_doc`
--

DROP TABLE IF EXISTS `pm_outline_doc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_outline_doc` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `project_id` bigint NOT NULL COMMENT '椤圭洰ID',
  `doc_type` varchar(32) NOT NULL COMMENT '鏂囨。绫诲瀷(绾茶/璁捐鏂瑰悜)',
  `title` varchar(255) DEFAULT NULL COMMENT '鏍囬',
  `content` longtext COMMENT '鍐呭',
  `version_no` int NOT NULL DEFAULT '1' COMMENT '鐗堟湰鍙�',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '鐘舵��',
  `remark` varchar(500) DEFAULT NULL COMMENT '澶囨敞',
  `creator_id` bigint DEFAULT NULL COMMENT '鍒涘缓浜篒D',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='绾茶/璁捐鏂瑰悜鐗堟湰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_outline_doc`
--

LOCK TABLES `pm_outline_doc` WRITE;
/*!40000 ALTER TABLE `pm_outline_doc` DISABLE KEYS */;
INSERT INTO `pm_outline_doc` VALUES (3,3,'OUTLINE','123','213123',1,'DRAFT','213',1,'2026-12-01 15:44:49'),(4,3,'DESIGN','123','213',1,'DRAFT','123',1,'2026-12-01 15:44:55');
/*!40000 ALTER TABLE `pm_outline_doc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_project`
--

DROP TABLE IF EXISTS `pm_project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_project` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `name` varchar(128) NOT NULL COMMENT '椤圭洰鍚嶇О',
  `intro` text COMMENT '椤圭洰绠�浠�',
  `start_date` date DEFAULT NULL COMMENT '寮�濮嬫棩鏈�',
  `end_date` date DEFAULT NULL COMMENT '缁撴潫鏃ユ湡',
  `status` varchar(32) NOT NULL DEFAULT 'PLANNING' COMMENT '椤圭洰鐘舵��',
  `budget_total` decimal(14,2) DEFAULT NULL COMMENT '棰勭畻鎬婚',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='椤圭洰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_project`
--

LOCK TABLES `pm_project` WRITE;
/*!40000 ALTER TABLE `pm_project` DISABLE KEYS */;
INSERT INTO `pm_project` VALUES (1,'宁化一中数字化校史馆建设项目','宁化一中数字化校史馆平台建设项目','2026-03-01','2026-12-31','IN_PROGRESS',100000.00,'2026-10-20 15:35:00','2026-10-20 15:35:45',0),(2,'校史馆二期-VR全景展厅','二期建设','2026-11-01','2027-06-30','PLANNING',500000.00,'2026-11-30 17:20:04','2026-12-01 12:47:39',1),(3,'12312','1231','2026-12-09','2027-01-19','PLANNING',30000.00,'2026-12-01 15:44:26','2026-12-01 15:44:26',0);
/*!40000 ALTER TABLE `pm_project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_task`
--

DROP TABLE IF EXISTS `pm_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `project_id` bigint NOT NULL COMMENT '椤圭洰ID',
  `section_code` varchar(64) DEFAULT NULL COMMENT '鍏宠仈鏉垮潡缂栫爜',
  `task_name` varchar(255) NOT NULL COMMENT '浠诲姟鍚嶇О',
  `assignee_id` bigint DEFAULT NULL COMMENT '璐熻矗浜篒D',
  `start_date` date DEFAULT NULL COMMENT '寮�濮嬫棩鏈�',
  `end_date` date DEFAULT NULL COMMENT '缁撴潫鏃ユ湡',
  `progress` int NOT NULL DEFAULT '0' COMMENT '杩涘害(0-100)',
  `status` varchar(32) NOT NULL DEFAULT 'TODO' COMMENT '鐘舵��',
  `accept_standard` varchar(500) DEFAULT NULL COMMENT '楠屾敹鏍囧噯',
  `parent_id` bigint DEFAULT NULL COMMENT '鐖朵换鍔D',
  `sort` int NOT NULL DEFAULT '0' COMMENT '鎺掑簭',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='浠诲姟/Gantt琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_task`
--

LOCK TABLES `pm_task` WRITE;
/*!40000 ALTER TABLE `pm_task` DISABLE KEYS */;
INSERT INTO `pm_task` VALUES (4,1,'HISTORY','1',1,'2026-11-10','2026-11-25',0,'TODO','rrr',NULL,1,'2026-10-21 15:23:36','2026-12-01 12:47:39',1),(5,2,'FUTURE','VR设备采购',NULL,'2026-11-01','2026-12-31',0,'TODO',NULL,NULL,0,'2026-11-30 17:20:04','2026-12-01 12:47:39',1),(6,3,'HISTORY','123',2,'2026-12-10','2027-01-19',0,'TODO','23132',NULL,2,'2026-12-01 15:45:11','2026-12-01 15:45:11',0);
/*!40000 ALTER TABLE `pm_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pm_work_log`
--

DROP TABLE IF EXISTS `pm_work_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pm_work_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `task_id` bigint NOT NULL COMMENT '浠诲姟ID',
  `user_id` bigint NOT NULL COMMENT '濉啓浜篒D',
  `content` text COMMENT '宸ヤ綔鍐呭',
  `problem` text COMMENT '閬囧埌鐨勯棶棰�',
  `result` text COMMENT '缁撴灉/浜у嚭',
  `log_date` date DEFAULT NULL COMMENT '鏃ュ織鏃ユ湡',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_task` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='宸ヤ綔鏃ュ織琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_work_log`
--

LOCK TABLES `pm_work_log` WRITE;
/*!40000 ALTER TABLE `pm_work_log` DISABLE KEYS */;
INSERT INTO `pm_work_log` VALUES (3,6,1,'123','312','213','2026-12-01','2026-12-01 15:45:20');
/*!40000 ALTER TABLE `pm_work_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `portal_setting`
--

DROP TABLE IF EXISTS `portal_setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `portal_setting` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `setting_key` varchar(64) NOT NULL COMMENT '璁剧疆閿�',
  `setting_value` varchar(2000) DEFAULT NULL COMMENT '璁剧疆鍊�',
  `remark` varchar(255) DEFAULT NULL COMMENT '澶囨敞',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_setting_key` (`setting_key`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='闂ㄦ埛璁剧疆';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `portal_setting`
--

LOCK TABLES `portal_setting` WRITE;
/*!40000 ALTER TABLE `portal_setting` DISABLE KEYS */;
INSERT INTO `portal_setting` VALUES (1,'siteName','宁化一中数字化校史馆','站点名称','2026-10-21 11:36:41'),(2,'motto','明德 笃学 健体 报国','校训','2026-10-21 11:36:41'),(3,'slogan','百年学府 · 薪火相传','展厅标语','2026-10-21 11:36:41'),(4,'theme','red','主题: red经典红/blue藏青蓝/green墨绿','2026-10-21 11:36:41');
/*!40000 ALTER TABLE `portal_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `project`
--

DROP TABLE IF EXISTS `project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `project` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `description` text,
  `start_date` varchar(10) DEFAULT NULL,
  `end_date` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `project`
--

LOCK TABLES `project` WRITE;
/*!40000 ALTER TABLE `project` DISABLE KEYS */;
INSERT INTO `project` VALUES (1,'宁化一中数字化校史馆平台建设项目','为迎接百年校庆，建设集史料征集、数字化管理、前台展示与后台全流程管理于一体的数字化校史馆平台。','2026-03-01','2026-12-31');
/*!40000 ALTER TABLE `project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sec_content`
--

DROP TABLE IF EXISTS `sec_content`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sec_content` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `section_id` bigint NOT NULL COMMENT '鏉垮潡ID',
  `title` varchar(255) NOT NULL COMMENT '鏍囬',
  `content` longtext COMMENT '姝ｆ枃',
  `content_type` varchar(32) DEFAULT NULL COMMENT '鍐呭绫诲瀷',
  `cover_file_id` bigint DEFAULT NULL COMMENT '灏侀潰鏂囦欢ID',
  `is_top` tinyint NOT NULL DEFAULT '0' COMMENT '鏄惁缃《: 1鏄� 0鍚�',
  `publish_time` datetime DEFAULT NULL COMMENT '鍙戝竷鏃堕棿',
  `status` varchar(32) NOT NULL DEFAULT 'DRAFT' COMMENT '鐘舵��: DRAFT鑽夌/PENDING寰呭/PUBLISHED宸插彂甯�/OFFLINE涓嬫灦',
  `creator_id` bigint DEFAULT NULL COMMENT '鍒涘缓浜篒D',
  `auditor_id` bigint DEFAULT NULL COMMENT '瀹℃牳浜篒D',
  `audit_remark` varchar(500) DEFAULT NULL COMMENT '瀹℃牳鎰忚',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎',
  PRIMARY KEY (`id`),
  KEY `idx_section` (`section_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏉垮潡鍐呭琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sec_content`
--

LOCK TABLES `sec_content` WRITE;
/*!40000 ALTER TABLE `sec_content` DISABLE KEYS */;
INSERT INTO `sec_content` VALUES (7,1,'宁化一中建校八十载','学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\"明德 笃学 健体 报国\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。','ARTICLE',NULL,1,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-12-01 12:47:39',1),(8,2,'省级名师工作室落户我校','2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-12-01 12:47:39',1),(9,4,'2025届高考再创佳绩','2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。','ARTICLE',NULL,1,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-12-01 12:47:39',1),(10,5,'第十八届校园文化艺术节落幕','为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-12-01 12:47:39',1),(11,6,'校友陈明远捐资百万设立奖学基金','1985届校友陈明远先生回校捐资100万元设立\"明远奖学金\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-12-01 12:47:39',1),(12,1,'学校沿革：从连冈中学到福建省宁化第一中学','福建省宁化第一中学创办于1927年，前身为连冈中学，是一所具有悠久办学历史和光荣革命传统的省、市、县重点中学。\n\n近百年来，学校几经易名：先后改称\"宁明清三县联立初级中学\"、\"宁化县立初级中学\"、\"福建省立宁化中学\"。1957年，学校正式定名为\"福建省宁化第一中学\"；1959至1961年间曾短暂更名为\"清宁一中\"，1961年后恢复现名并沿用至今。\n\n学校坐落于宁化县城关北山南麓（翠江镇红色巷130号），占地约72443平方米，绿树成荫，素有\"园林式学校\"之称，现为福建省一级达标中学。\n\n\"连冈壁立千重秀，翠水长流一脉清。\"建校近百年来，学校秉承优良办学传统，培养了数以万计的优秀学子，是闽西北基础教育的一面旗帜。','ARTICLE',NULL,1,'2026-12-01 11:33:32','PUBLISHED',1,1,'资料来源于公开网络，内容属实，同意发布','2026-12-01 11:33:31','2026-12-01 12:51:52',0),(13,6,'杰出校友：从宁化一中走出的栋梁之才','宁化一中建校近百年来，英才辈出，校友遍布海内外，在各行各业熠熠生辉。以下为部分杰出校友：\n\n雷霁霖（1935—2015）：中国工程院院士，著名海水鱼类养殖专家，被誉为\"中国海水鱼类养殖之父\"，为我国水产事业作出卓越贡献。\n\n陈忠表（1937— ）：高级经济师，曾任中国远洋运输（集团）总公司总裁，是我国远洋航运事业的领军人物之一。\n\n范必勤（1931— ）：著名生物学家，长期深耕生命科学领域，科研成果丰硕。\n\n张启舜（1937— ）：教授级水利高级工程师，水电专家，参与多项国家重大水利工程建设。\n\n此外，学校还培养了李家荣、邱晓华、洪万进等一批在各自领域卓有成就的校友。他们以实际行动诠释了宁化一中的育人初心，是全校师生学习的榜样。','ARTICLE',NULL,0,'2026-12-01 11:33:32','PUBLISHED',1,1,'资料来源于公开网络，内容属实，同意发布','2026-12-01 11:33:31','2026-12-01 12:51:52',0),(14,4,'2024年高考再创佳绩：两名学子预录取清华大学','2024年高考成绩放榜，宁化一中成绩喜人：\n\n全校600分以上考生物理类149人、历史类12人；其中物理类660分以上达13人。郑路、黄鑫两名同学预录取清华大学。\n\n优异成绩的取得，是学校长期坚持高质量办学、师生共同拼搏的结果。近年来，宁化一中本科上线率持续攀升，尖子生培养屡有突破，办学实力位居三明市前列，成为宁化县\"教育名片\"的有力支撑。','ARTICLE',NULL,0,'2026-12-01 11:33:32','PUBLISHED',1,1,'资料来源于公开网络，内容属实，同意发布','2026-12-01 11:33:31','2026-12-01 12:51:52',0),(15,5,'校园文化：连冈壁立千重秀，翠水长流一脉清','宁化一中坐落于城关北山南麓，校园依山傍水、绿树成荫，素有\"园林式学校\"美誉。\"连冈壁立千重秀，业崇广大远赓祖武；翠水长流一脉清，学致精微丕振斯文\"的楹联，镌刻着学校的文化基因与精神追求。\n\n学校高度重视校园文化建设与师生激励机制。2024年1月，宁化一中教育发展基金会隆重举行2023—2024学年奖教奖学颁奖典礼，表彰教育教学中成绩显著的教师与品学兼优的学生，典礼由校长赖国强主持，全校师生共同参与。\n\n奖教奖学、崇文重教的优良传统，与红色苏区的革命精神交相辉映，构成了宁化一中独特的校园文化气质，激励着一代又一代学子奋发向上。','ARTICLE',NULL,0,'2026-12-01 11:33:32','PUBLISHED',1,1,'资料来源于公开网络，内容属实，同意发布','2026-12-01 11:33:31','2026-12-01 12:51:52',0);
/*!40000 ALTER TABLE `sec_content` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sec_content_version`
--

DROP TABLE IF EXISTS `sec_content_version`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sec_content_version` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `content_id` bigint NOT NULL COMMENT '鍐呭ID',
  `version_no` int NOT NULL COMMENT '鐗堟湰鍙�',
  `title` varchar(255) DEFAULT NULL COMMENT '鏍囬',
  `content` longtext COMMENT '鍐呭',
  `remark` varchar(500) DEFAULT NULL COMMENT '鐗堟湰澶囨敞',
  `operator_id` bigint DEFAULT NULL COMMENT '鎿嶄綔浜篒D',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_content` (`content_id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏉垮潡鍐呭鐗堟湰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sec_content_version`
--

LOCK TABLES `sec_content_version` WRITE;
/*!40000 ALTER TABLE `sec_content_version` DISABLE KEYS */;
INSERT INTO `sec_content_version` VALUES (10,7,1,'宁化一中建校八十载','学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\"明德 笃学 健体 报国\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。','创建',1,'2026-10-21 11:53:46'),(11,8,1,'省级名师工作室落户我校','2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。','创建',1,'2026-10-21 11:53:46'),(12,9,1,'2025届高考再创佳绩','2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。','创建',1,'2026-10-21 11:53:46'),(13,10,1,'第十八届校园文化艺术节落幕','为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。','创建',1,'2026-10-21 11:53:46'),(14,11,1,'校友陈明远捐资百万设立奖学基金','1985届校友陈明远先生回校捐资100万元设立\"明远奖学金\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。','创建',1,'2026-10-21 11:53:46'),(15,12,1,'学校沿革：从连冈中学到福建省宁化第一中学','福建省宁化第一中学创办于1927年，前身为连冈中学，是一所具有悠久办学历史和光荣革命传统的省、市、县重点中学。\n\n近百年来，学校几经易名：先后改称\"宁明清三县联立初级中学\"、\"宁化县立初级中学\"、\"福建省立宁化中学\"。1957年，学校正式定名为\"福建省宁化第一中学\"；1959至1961年间曾短暂更名为\"清宁一中\"，1961年后恢复现名并沿用至今。\n\n学校坐落于宁化县城关北山南麓（翠江镇红色巷130号），占地约72443平方米，绿树成荫，素有\"园林式学校\"之称，现为福建省一级达标中学。\n\n\"连冈壁立千重秀，翠水长流一脉清。\"建校近百年来，学校秉承优良办学传统，培养了数以万计的优秀学子，是闽西北基础教育的一面旗帜。\n\n（资料来源：公开网络资料整理）','创建',1,'2026-12-01 11:33:31'),(16,13,1,'杰出校友：从宁化一中走出的栋梁之才','宁化一中建校近百年来，英才辈出，校友遍布海内外，在各行各业熠熠生辉。以下为部分杰出校友（据公开资料整理）：\n\n雷霁霖（1935—2015）：中国工程院院士，著名海水鱼类养殖专家，被誉为\"中国海水鱼类养殖之父\"，为我国水产事业作出卓越贡献。\n\n陈忠表（1937— ）：高级经济师，曾任中国远洋运输（集团）总公司总裁，是我国远洋航运事业的领军人物之一。\n\n范必勤（1931— ）：著名生物学家，长期深耕生命科学领域，科研成果丰硕。\n\n张启舜（1937— ）：教授级水利高级工程师，水电专家，参与多项国家重大水利工程建设。\n\n此外，学校还培养了李家荣、邱晓华、洪万进等一批在各自领域卓有成就的校友。他们以实际行动诠释了宁化一中的育人初心，是全校师生学习的榜样。\n\n（资料来源：公开网络资料整理）','创建',1,'2026-12-01 11:33:31'),(17,14,1,'2024年高考再创佳绩：两名学子预录取清华大学','据宁化县人民政府门户网站报道，2024年高考成绩放榜，宁化一中成绩喜人：\n\n据不完全统计，全校600分以上考生物理类149人、历史类12人；其中物理类660分以上达13人。郑路、黄鑫两名同学预录取清华大学。\n\n优异成绩的取得，是学校长期坚持高质量办学、师生共同拼搏的结果。近年来，宁化一中本科上线率持续攀升，尖子生培养屡有突破，办学实力位居三明市前列，成为宁化县\"教育名片\"的有力支撑。\n\n（资料来源：宁化县人民政府门户网站《宁化2024年高考成绩喜人》）','创建',1,'2026-12-01 11:33:31'),(18,15,1,'校园文化：连冈壁立千重秀，翠水长流一脉清','宁化一中坐落于城关北山南麓，校园依山傍水、绿树成荫，素有\"园林式学校\"美誉。\"连冈壁立千重秀，业崇广大远赓祖武；翠水长流一脉清，学致精微丕振斯文\"的楹联，镌刻着学校的文化基因与精神追求。\n\n学校高度重视校园文化建设与师生激励机制。2024年1月，宁化一中教育发展基金会隆重举行2023—2024学年奖教奖学颁奖典礼，表彰教育教学中成绩显著的教师与品学兼优的学生，典礼由校长赖国强主持，全校师生共同参与。\n\n奖教奖学、崇文重教的优良传统，与红色苏区的革命精神交相辉映，构成了宁化一中独特的校园文化气质，激励着一代又一代学子奋发向上。\n\n（资料来源：公开网络资料整理）','创建',1,'2026-12-01 11:33:31'),(19,12,2,'学校沿革：从连冈中学到福建省宁化第一中学','福建省宁化第一中学创办于1927年，前身为连冈中学，是一所具有悠久办学历史和光荣革命传统的省、市、县重点中学。\n\n近百年来，学校几经易名：先后改称\"宁明清三县联立初级中学\"、\"宁化县立初级中学\"、\"福建省立宁化中学\"。1957年，学校正式定名为\"福建省宁化第一中学\"；1959至1961年间曾短暂更名为\"清宁一中\"，1961年后恢复现名并沿用至今。\n\n学校坐落于宁化县城关北山南麓（翠江镇红色巷130号），占地约72443平方米，绿树成荫，素有\"园林式学校\"之称，现为福建省一级达标中学。\n\n\"连冈壁立千重秀，翠水长流一脉清。\"建校近百年来，学校秉承优良办学传统，培养了数以万计的优秀学子，是闽西北基础教育的一面旗帜。','编辑测试',1,'2026-12-01 13:01:04');
/*!40000 ALTER TABLE `sec_content_version` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sec_section`
--

DROP TABLE IF EXISTS `sec_section`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sec_section` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `code` varchar(64) NOT NULL COMMENT '鏉垮潡缂栫爜(鍞竴)',
  `name` varchar(64) NOT NULL COMMENT '鏉垮潡鍚嶇О',
  `sort` int NOT NULL DEFAULT '0' COMMENT '鎺掑簭',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鍚敤 0鍋滅敤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏉垮潡琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sec_section`
--

LOCK TABLES `sec_section` WRITE;
/*!40000 ALTER TABLE `sec_section` DISABLE KEYS */;
INSERT INTO `sec_section` VALUES (1,'HISTORY','历史沿革',1,1),(2,'TEACHER','师资队伍',2,1),(3,'MORAL','德育党建',3,1),(4,'ACHIEVEMENT','办学成果',4,1),(5,'CULTURE','校园文化',5,1),(6,'ALUMNI','校友风采',6,1),(7,'FUTURE','未来规划',7,1);
/*!40000 ALTER TABLE `sec_section` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sessions`
--

DROP TABLE IF EXISTS `sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sessions` (
  `token` varchar(64) NOT NULL,
  `user_id` int NOT NULL,
  `created_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sessions`
--

LOCK TABLES `sessions` WRITE;
/*!40000 ALTER TABLE `sessions` DISABLE KEYS */;
INSERT INTO `sessions` VALUES ('53301c4735ae45e9bcd9f132face4e20',1,'2026-09-14 11:51:06'),('579f8b7dc0bc44bca5edffc79cc7c2a0',1,'2026-09-14 11:51:22'),('e3c732e5a908470795c927dd5090985d',1,'2026-09-14 11:51:22');
/*!40000 ALTER TABLE `sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stages`
--

DROP TABLE IF EXISTS `stages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stages` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(128) DEFAULT NULL,
  `start_date` varchar(10) DEFAULT NULL,
  `end_date` varchar(10) DEFAULT NULL,
  `progress` int DEFAULT '0',
  `status` varchar(16) DEFAULT '未开始',
  `sort` int DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stages`
--

LOCK TABLES `stages` WRITE;
/*!40000 ALTER TABLE `stages` DISABLE KEYS */;
INSERT INTO `stages` VALUES (1,'需求调研与方案设计','2026-03-01','2026-04-15',100,'已完成',1),(2,'前期设备采购','2026-03-10','2026-05-31',70,'逾期',2),(3,'史料征集与数字化','2026-04-01','2026-08-31',60,'进行中',3),(4,'平台开发','2026-04-20','2026-09-30',45,'进行中',4),(5,'内容建设与录入','2026-07-01','2026-10-31',10,'进行中',5),(6,'测试与试运行','2026-11-01','2026-11-30',0,'未开始',6);
/*!40000 ALTER TABLE `stages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_file`
--

DROP TABLE IF EXISTS `sys_file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `original_name` varchar(255) DEFAULT NULL COMMENT '鍘熷鏂囦欢鍚�',
  `file_name` varchar(255) DEFAULT NULL COMMENT '瀛樺偍鏂囦欢鍚�',
  `file_path` varchar(500) DEFAULT NULL COMMENT '纾佺洏瀛樺偍璺緞',
  `file_url` varchar(500) DEFAULT NULL COMMENT '璁块棶URL',
  `file_size` bigint DEFAULT NULL COMMENT '鏂囦欢澶у皬(瀛楄妭)',
  `content_type` varchar(128) DEFAULT NULL COMMENT 'MIME绫诲瀷',
  `biz_type` varchar(64) DEFAULT NULL COMMENT '涓氬姟绫诲瀷',
  `uploader_id` bigint DEFAULT NULL COMMENT '涓婁紶浜篒D',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏂囦欢琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_file`
--

LOCK TABLES `sys_file` WRITE;
/*!40000 ALTER TABLE `sys_file` DISABLE KEYS */;
INSERT INTO `sys_file` VALUES (1,'invoice.txt','74cbea65f8de48429dd1d94fc4a14628.txt','F:\\planb\\校史馆\\xsg-server\\.\\uploads\\202610\\74cbea65f8de48429dd1d94fc4a14628.txt','/files/202610/74cbea65f8de48429dd1d94fc4a14628.txt',16,'text/plain','budget',1,'2026-10-20 15:37:50'),(2,'photo.jpg','184eaf5e725d4974b5334d8846a76657.jpg','F:\\planb\\校史馆\\xsg-server\\.\\uploads\\202610\\184eaf5e725d4974b5334d8846a76657.jpg','/files/202610/184eaf5e725d4974b5334d8846a76657.jpg',10,'image/jpeg','collect',NULL,'2026-10-20 18:46:03');
/*!40000 ALTER TABLE `sys_file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_operation_log`
--

DROP TABLE IF EXISTS `sys_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `user_id` bigint DEFAULT NULL COMMENT '鎿嶄綔鐢ㄦ埛ID',
  `username` varchar(64) DEFAULT NULL COMMENT '鎿嶄綔鐢ㄦ埛鍚�',
  `module` varchar(64) DEFAULT NULL COMMENT '鎵�灞炴ā鍧�',
  `description` varchar(255) DEFAULT NULL COMMENT '鎿嶄綔鎻忚堪',
  `method` varchar(255) DEFAULT NULL COMMENT '鏂规硶绛惧悕',
  `request_url` varchar(255) DEFAULT NULL COMMENT '璇锋眰URL',
  `request_ip` varchar(64) DEFAULT NULL COMMENT '璇锋眰IP',
  `params` varchar(2000) DEFAULT NULL COMMENT '璇锋眰鍙傛暟',
  `cost_ms` bigint DEFAULT NULL COMMENT '鑰楁椂(姣)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鎴愬姛 0澶辫触',
  `error_msg` varchar(2000) DEFAULT NULL COMMENT '寮傚父淇℃伅',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_module` (`module`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=292 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎿嶄綔鏃ュ織琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_operation_log`
--

LOCK TABLES `sys_operation_log` WRITE;
/*!40000 ALTER TABLE `sys_operation_log` DISABLE KEYS */;
INSERT INTO `sys_operation_log` VALUES (2,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',273,1,NULL,'2026-10-20 15:15:23'),(3,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',166,1,NULL,'2026-10-20 15:35:31'),(25,1,'admin','文件管理','上传文件','FileController.upload','POST /api/file/upload','0:0:0:0:0:0:0:1','[\"[StandardMultipartFile]\",\"budget\"]',9,1,NULL,'2026-10-20 15:37:50'),(28,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',67,1,NULL,'2026-10-20 17:27:40'),(29,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',214,1,NULL,'2026-10-20 18:19:16'),(32,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',167,1,NULL,'2026-10-20 18:46:03'),(33,1,'admin','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"校史资料征集\",\"content\":\"collecting\",\"coverFileId\":null,\"startTime\":\"2026-10-01T00:00:00\",\"endTime\":\"2026-12-31T23:59:59\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-10-20 18:46:03'),(34,1,'admin','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/1/status','0:0:0:0:0:0:0:1','[1,{\"status\":\"PUBLISHED\"}]',12,1,NULL,'2026-10-20 18:46:03'),(35,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',72,1,NULL,'2026-10-20 18:46:23'),(36,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/1/audit','0:0:0:0:0:0:0:1','[1,{\"status\":\"APPROVED\",\"auditRemark\":null,\"donorInfo\":null}]',16,1,NULL,'2026-10-20 18:46:23'),(37,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',84,1,NULL,'2026-10-20 20:40:41'),(38,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/2/audit','0:0:0:0:0:0:0:1','[2,{\"status\":\"APPROVED\",\"auditRemark\":\"ok\",\"donorInfo\":\"TestAlumni\"}]',17,1,NULL,'2026-10-20 20:40:41'),(39,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',236,1,NULL,'2026-10-21 00:45:28'),(49,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',75,1,NULL,'2026-10-21 02:41:16'),(50,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',69,1,NULL,'2026-10-21 02:41:53'),(52,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',76,1,NULL,'2026-10-21 02:42:15'),(54,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',67,1,NULL,'2026-10-21 02:42:42'),(61,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',202,1,NULL,'2026-10-21 02:45:23'),(72,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',81,1,NULL,'2026-10-21 02:46:08'),(77,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',249,1,NULL,'2026-10-21 11:27:40'),(82,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',78,1,NULL,'2026-10-21 11:28:07'),(85,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',263,1,NULL,'2026-10-21 11:52:53'),(86,1,'admin','门户设置','更新门户设置','PortalSettingController.update','PUT /api/portal/setting','0:0:0:0:0:0:0:1','[{\"settingKey\":\"theme\",\"settingValue\":\"blue\"}]',16,1,NULL,'2026-10-21 11:52:53'),(87,1,'admin','门户设置','更新门户设置','PortalSettingController.update','PUT /api/portal/setting','0:0:0:0:0:0:0:1','[{\"settingKey\":\"theme\",\"settingValue\":\"red\"}]',13,1,NULL,'2026-10-21 11:52:53'),(88,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',82,1,NULL,'2026-10-21 11:53:46'),(89,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":1,\"title\":\"宁化一中建校八十载\",\"content\":\"学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\\\"明德 笃学 健体 报国\\\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null}]',16,1,NULL,'2026-10-21 11:53:46'),(90,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":2,\"title\":\"省级名师工作室落户我校\",\"content\":\"2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',12,1,NULL,'2026-10-21 11:53:46'),(91,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":4,\"title\":\"2025届高考再创佳绩\",\"content\":\"2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null}]',13,1,NULL,'2026-10-21 11:53:46'),(92,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":5,\"title\":\"第十八届校园文化艺术节落幕\",\"content\":\"为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',44,1,NULL,'2026-10-21 11:53:46'),(93,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":6,\"title\":\"校友陈明远捐资百万设立奖学基金\",\"content\":\"1985届校友陈明远先生回校捐资100万元设立\\\"明远奖学金\\\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',11,1,NULL,'2026-10-21 11:53:46'),(94,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/9/submit','0:0:0:0:0:0:0:1','[9]',15,1,NULL,'2026-10-21 11:53:46'),(95,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',11,1,NULL,'2026-10-21 11:53:46'),(96,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',11,1,NULL,'2026-10-21 11:53:46'),(97,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',12,1,NULL,'2026-10-21 11:53:46'),(98,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/7/submit','0:0:0:0:0:0:0:1','[7]',10,1,NULL,'2026-10-21 11:53:46'),(99,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',13,1,NULL,'2026-10-21 11:53:46'),(100,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:46'),(101,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',10,1,NULL,'2026-10-21 11:53:46'),(102,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/11/submit','0:0:0:0:0:0:0:1','[11]',8,1,NULL,'2026-10-21 11:53:46'),(103,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',8,1,NULL,'2026-10-21 11:53:46'),(104,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',12,1,NULL,'2026-10-21 11:53:47'),(105,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(106,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/10/submit','0:0:0:0:0:0:0:1','[10]',11,1,NULL,'2026-10-21 11:53:47'),(107,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',8,1,NULL,'2026-10-21 11:53:47'),(108,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',7,1,NULL,'2026-10-21 11:53:47'),(109,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(110,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/8/submit','0:0:0:0:0:0:0:1','[8]',7,1,NULL,'2026-10-21 11:53:47'),(111,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(112,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(113,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(114,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"1939年 学校创办\",\"description\":\"宁化县立初级中学成立，首届招生120人。\",\"fileId\":null,\"tags\":\"建校,大事\",\"year\":\"1939\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',12,1,NULL,'2026-10-21 11:53:47'),(115,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"2005年 新校区落成\",\"description\":\"占地180亩的新校区正式启用，办学条件实现跨越式提升。\",\"fileId\":null,\"tags\":\"新校区\",\"year\":\"2005\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-10-21 11:53:47'),(116,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省一级达标中学\",\"description\":\"2006年通过福建省一级达标中学评估验收。\",\"fileId\":null,\"tags\":\"省级荣誉\",\"year\":\"2006\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-10-21 11:53:47'),(117,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"全国校园足球特色学校\",\"description\":\"2018年获评全国青少年校园足球特色学校。\",\"fileId\":null,\"tags\":\"国家级\",\"year\":\"2018\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',9,1,NULL,'2026-10-21 11:53:47'),(118,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"张慧敏 特级教师\",\"description\":\"省级特级教师，全国优秀教师，从教32年，培养清华北大学生11人。\",\"fileId\":null,\"tags\":\"名师,特级\",\"year\":\"1968\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',6,1,NULL,'2026-10-21 11:53:47'),(119,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"李国强 杰出校友\",\"description\":\"1978届校友，中科院院士，材料科学领域著名专家。\",\"fileId\":null,\"tags\":\"校友,院士\",\"year\":\"1956\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-10-21 11:53:47'),(120,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',71,1,NULL,'2026-10-21 11:54:00'),(121,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',81,1,NULL,'2026-10-21 11:54:17'),(122,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',274,1,NULL,'2026-10-21 11:56:15'),(123,1,'admin','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"校史资料有奖征集\",\"content\":\"面向全校师生、离退休教师、海内外校友征集老照片、老证件、校史故事等珍贵资料。\",\"coverFileId\":null,\"startTime\":\"2026-01-01T00:00:00\",\"endTime\":\"2027-12-31T23:59:59\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',12,1,NULL,'2026-10-21 11:56:15'),(124,1,'admin','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/2/status','0:0:0:0:0:0:0:1','[2,{\"status\":\"PUBLISHED\"}]',14,1,NULL,'2026-10-21 11:56:15'),(125,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/5/audit','0:0:0:0:0:0:0:1','[5,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"退休教师林秀兰\"}]',23,1,NULL,'2026-10-21 11:56:16'),(126,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/4/audit','0:0:0:0:0:0:0:1','[4,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"1985届校友陈明远\"}]',19,1,NULL,'2026-10-21 11:56:16'),(127,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/3/audit','0:0:0:0:0:0:0:1','[3,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"王德发老师\"}]',20,1,NULL,'2026-10-21 11:56:16'),(128,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',266,1,NULL,'2026-10-21 12:13:39'),(129,1,'admin','数据备份','手动备份数据库','BackupController.run','POST /api/backup/run','0:0:0:0:0:0:0:1',NULL,621,1,NULL,'2026-10-21 12:13:39'),(130,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',258,1,NULL,'2026-10-21 12:15:15'),(131,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',291,1,NULL,'2026-10-21 12:16:29'),(132,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',83,0,'用户名或密码错误','2026-10-21 15:16:44'),(133,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',75,1,NULL,'2026-10-21 15:16:47'),(134,1,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',84,1,NULL,'2026-10-21 15:17:04'),(135,1,'admin','任务督办','新增任务','PmTaskController.create','POST /api/pm/task','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":1,\"sectionCode\":\"HISTORY\",\"taskName\":\"1\",\"assigneeId\":1,\"startDate\":\"2026-11-10\",\"endDate\":\"2026-11-25\",\"progress\":null,\"status\":null,\"acceptStandard\":\"rrr\",\"parentId\":null,\"sort\":1,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',11,1,NULL,'2026-10-21 15:23:36'),(136,1,'admin','任务督办','填写工作日志','PmWorkLogController.create','POST /api/pm/work-log','0:0:0:0:0:0:0:1','[{\"taskId\":4,\"content\":\"6\",\"problem\":\"6\",\"result\":\"6\",\"logDate\":\"2026-10-21\"}]',22,1,NULL,'2026-10-21 15:23:47'),(137,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',295,1,NULL,'2026-10-21 15:29:36'),(138,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',236,1,NULL,'2026-10-29 12:53:12'),(139,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',123,0,'用户名或密码错误','2026-11-19 13:57:26'),(140,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',93,1,NULL,'2026-11-19 13:57:46'),(141,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',132,1,NULL,'2026-11-22 11:37:22'),(142,1,'admin','认证','用户登出','AuthController.logout','POST /api/auth/logout','0:0:0:0:0:0:0:1',NULL,0,1,NULL,'2026-11-22 11:39:02'),(143,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',74,1,NULL,'2026-11-22 11:39:13'),(144,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',143,1,NULL,'2026-11-24 14:25:35'),(145,1,'admin','认证','用户登出','AuthController.logout','POST /api/auth/logout','0:0:0:0:0:0:0:1',NULL,0,1,NULL,'2026-11-24 14:40:52'),(146,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',148,1,NULL,'2026-11-24 15:38:09'),(147,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',142,1,NULL,'2026-11-26 18:17:19'),(148,1,'admin','认证','用户登出','AuthController.logout','POST /api/auth/logout','0:0:0:0:0:0:0:1',NULL,0,1,NULL,'2026-11-26 18:17:22'),(149,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',74,1,NULL,'2026-11-26 18:17:32'),(150,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',150,1,NULL,'2026-11-27 17:21:24'),(151,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',143,1,NULL,'2026-11-30 16:23:07'),(152,1,'admin','用户管理','新增用户','UserController.create','POST /api/system/user','0:0:0:0:0:0:0:1','[{\"id\":null,\"username\":\"admin\",\"password\":\"******\",\"nickname\":\"213\",\"avatar\":null,\"phone\":\"19907532971\",\"email\":\"3064391340@qq.com\",\"status\":1,\"roleIds\":[1]}]',5,0,'用户名已存在','2026-11-30 16:23:30'),(153,1,'admin','用户管理','新增用户','UserController.create','POST /api/system/user','0:0:0:0:0:0:0:1','[{\"id\":null,\"username\":\"admin\",\"password\":\"******\",\"nickname\":\"213\",\"avatar\":null,\"phone\":\"19907532971\",\"email\":\"3064391340@qq.com\",\"status\":1,\"roleIds\":[1]}]',2,0,'用户名已存在','2026-11-30 16:23:31'),(154,1,'admin','用户管理','新增用户','UserController.create','POST /api/system/user','0:0:0:0:0:0:0:1','[{\"id\":null,\"username\":\"admin\",\"password\":\"******\",\"nickname\":\"213\",\"avatar\":null,\"phone\":\"19907532971\",\"email\":\"3064391340@qq.com\",\"status\":1,\"roleIds\":[1]}]',3,0,'用户名已存在','2026-11-30 16:23:31'),(155,1,'admin','用户管理','新增用户','UserController.create','POST /api/system/user','0:0:0:0:0:0:0:1','[{\"id\":null,\"username\":\"admin\",\"password\":\"******\",\"nickname\":\"213\",\"avatar\":null,\"phone\":\"19907532971\",\"email\":\"3064391340@qq.com\",\"status\":1,\"roleIds\":[1]}]',2,0,'用户名已存在','2026-11-30 16:23:32'),(156,1,'admin','用户管理','新增用户','UserController.create','POST /api/system/user','0:0:0:0:0:0:0:1','[{\"id\":null,\"username\":\"AdminMax\",\"password\":\"******\",\"nickname\":\"213\",\"avatar\":null,\"phone\":\"19907532971\",\"email\":\"3064391340@qq.com\",\"status\":1,\"roleIds\":[1]}]',75,1,NULL,'2026-11-30 16:23:54'),(157,1,'admin','认证','用户登出','AuthController.logout','POST /api/auth/logout','0:0:0:0:0:0:0:1',NULL,0,1,NULL,'2026-11-30 16:24:23'),(158,NULL,'AdminMax','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"AdminMax\",\"password\":\"******\"}]',75,1,NULL,'2026-11-30 16:24:32'),(159,2,'AdminMax','角色管理','新增角色','RoleController.create','POST /api/system/role','0:0:0:0:0:0:0:1','[{\"id\":null,\"code\":\"XIAOZHANG\",\"name\":\"校长\",\"description\":\"\",\"status\":1,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',11,1,NULL,'2026-11-30 16:25:18'),(160,2,'AdminMax','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"QWQW\",\"content\":\"21121\",\"coverFileId\":null,\"startTime\":\"2026-11-30T00:00:00\",\"endTime\":\"2026-12-01T00:00:00\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-11-30 16:34:46'),(161,2,'AdminMax','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/3/status','0:0:0:0:0:0:0:1','[3,{\"status\":\"PUBLISHED\"}]',10,1,NULL,'2026-11-30 16:34:53'),(162,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',274,1,NULL,'2026-11-30 17:20:04'),(163,1,'admin','项目管理','创建项目','PmProjectController.create','POST /api/pm/project','0:0:0:0:0:0:0:1','[{\"id\":null,\"name\":\"校史馆二期-VR全景展厅\",\"intro\":\"二期建设\",\"startDate\":\"2026-11-01\",\"endDate\":\"2027-06-30\",\"status\":\"PLANNING\",\"budgetTotal\":500000,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',18,1,NULL,'2026-11-30 17:20:04'),(164,1,'admin','任务督办','新增任务','PmTaskController.create','POST /api/pm/task','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":2,\"sectionCode\":\"FUTURE\",\"taskName\":\"VR设备采购\",\"assigneeId\":null,\"startDate\":\"2026-11-01\",\"endDate\":\"2026-12-31\",\"progress\":null,\"status\":null,\"acceptStandard\":null,\"parentId\":null,\"sort\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',12,1,NULL,'2026-11-30 17:20:04'),(165,1,'admin','预算管理','新增预算科目','PmBudgetController.create','POST /api/pm/budget','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":2,\"parentId\":null,\"itemName\":\"VR设备\",\"amount\":300000,\"usedAmount\":null,\"reservedAmount\":null,\"purpose\":null,\"sort\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',11,1,NULL,'2026-11-30 17:20:04'),(166,1,'admin','项目管理','删除项目','PmProjectController.delete','DELETE /api/pm/project/2','0:0:0:0:0:0:0:1','[2]',9,0,'该项目下存在预算科目, 请先清理子数据后再删除','2026-11-30 17:20:04'),(167,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',208,1,NULL,'2026-12-01 11:33:31'),(168,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":1,\"title\":\"学校沿革：从连冈中学到福建省宁化第一中学\",\"content\":\"福建省宁化第一中学创办于1927年，前身为连冈中学，是一所具有悠久办学历史和光荣革命传统的省、市、县重点中学。\\n\\n近百年来，学校几经易名：先后改称\\\"宁明清三县联立初级中学\\\"、\\\"宁化县立初级中学\\\"、\\\"福建省立宁化中学\\\"。1957年，学校正式定名为\\\"福建省宁化第一中学\\\"；1959至1961年间曾短暂更名为\\\"清宁一中\\\"，1961年后恢复现名并沿用至今。\\n\\n学校坐落于宁化县城关北山南麓（翠江镇红色巷130号），占地约72443平方米，绿树成荫，素有\\\"园林式学校\\\"之称，现为福建省一级达标中学。\\n\\n\\\"连冈壁立千重秀，翠水长流一脉清。\\\"建校近百年来，学校秉承优良办学传统，培养了数以万计的优秀学子，是闽西北基础教育的一面旗帜。\\n\\n（资料来源：公开网络资料整理）\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null}]',26,1,NULL,'2026-12-01 11:33:31'),(169,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":6,\"title\":\"杰出校友：从宁化一中走出的栋梁之才\",\"content\":\"宁化一中建校近百年来，英才辈出，校友遍布海内外，在各行各业熠熠生辉。以下为部分杰出校友（据公开资料整理）：\\n\\n雷霁霖（1935—2015）：中国工程院院士，著名海水鱼类养殖专家，被誉为\\\"中国海水鱼类养殖之父\\\"，为我国水产事业作出卓越贡献。\\n\\n陈忠表（1937— ）：高级经济师，曾任中国远洋运输（集团）总公司总裁，是我国远洋航运事业的领军人物之一。\\n\\n范必勤（1931— ）：著名生物学家，长期深耕生命科学领域，科研成果丰硕。\\n\\n张启舜（1937— ）：教授级水利高级工程师，水电专家，参与多项国家重大水利工程建设。\\n\\n此外，学校还培养了李家荣、邱晓华、洪万进等一批在各自领域卓有成就的校友。他们以实际行动诠释了宁化一中的育人初心，是全校师生学习的榜样。\\n\\n（资料来源：公开网络资料整理）\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',12,1,NULL,'2026-12-01 11:33:31'),(170,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":4,\"title\":\"2024年高考再创佳绩：两名学子预录取清华大学\",\"content\":\"据宁化县人民政府门户网站报道，2024年高考成绩放榜，宁化一中成绩喜人：\\n\\n据不完全统计，全校600分以上考生物理类149人、历史类12人；其中物理类660分以上达13人。郑路、黄鑫两名同学预录取清华大学。\\n\\n优异成绩的取得，是学校长期坚持高质量办学、师生共同拼搏的结果。近年来，宁化一中本科上线率持续攀升，尖子生培养屡有突破，办学实力位居三明市前列，成为宁化县\\\"教育名片\\\"的有力支撑。\\n\\n（资料来源：宁化县人民政府门户网站《宁化2024年高考成绩喜人》）\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',12,1,NULL,'2026-12-01 11:33:31'),(171,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":5,\"title\":\"校园文化：连冈壁立千重秀，翠水长流一脉清\",\"content\":\"宁化一中坐落于城关北山南麓，校园依山傍水、绿树成荫，素有\\\"园林式学校\\\"美誉。\\\"连冈壁立千重秀，业崇广大远赓祖武；翠水长流一脉清，学致精微丕振斯文\\\"的楹联，镌刻着学校的文化基因与精神追求。\\n\\n学校高度重视校园文化建设与师生激励机制。2024年1月，宁化一中教育发展基金会隆重举行2023—2024学年奖教奖学颁奖典礼，表彰教育教学中成绩显著的教师与品学兼优的学生，典礼由校长赖国强主持，全校师生共同参与。\\n\\n奖教奖学、崇文重教的优良传统，与红色苏区的革命精神交相辉映，构成了宁化一中独特的校园文化气质，激励着一代又一代学子奋发向上。\\n\\n（资料来源：公开网络资料整理）\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',12,1,NULL,'2026-12-01 11:33:31'),(172,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/12/submit','0:0:0:0:0:0:0:1','[12]',13,1,NULL,'2026-12-01 11:33:31'),(173,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/12/audit','0:0:0:0:0:0:0:1','[12,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',11,1,NULL,'2026-12-01 11:33:31'),(174,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/12/audit','0:0:0:0:0:0:0:1','[12,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',10,1,NULL,'2026-12-01 11:33:31'),(175,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/12/audit','0:0:0:0:0:0:0:1','[12,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',11,1,NULL,'2026-12-01 11:33:31'),(176,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/15/submit','0:0:0:0:0:0:0:1','[15]',11,1,NULL,'2026-12-01 11:33:31'),(177,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/15/audit','0:0:0:0:0:0:0:1','[15,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',9,1,NULL,'2026-12-01 11:33:31'),(178,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/15/audit','0:0:0:0:0:0:0:1','[15,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',11,1,NULL,'2026-12-01 11:33:31'),(179,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/15/audit','0:0:0:0:0:0:0:1','[15,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',12,1,NULL,'2026-12-01 11:33:31'),(180,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/14/submit','0:0:0:0:0:0:0:1','[14]',9,1,NULL,'2026-12-01 11:33:31'),(181,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/14/audit','0:0:0:0:0:0:0:1','[14,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',10,1,NULL,'2026-12-01 11:33:31'),(182,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/14/audit','0:0:0:0:0:0:0:1','[14,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',8,1,NULL,'2026-12-01 11:33:31'),(183,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/14/audit','0:0:0:0:0:0:0:1','[14,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',11,1,NULL,'2026-12-01 11:33:32'),(184,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/13/submit','0:0:0:0:0:0:0:1','[13]',8,1,NULL,'2026-12-01 11:33:32'),(185,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/13/audit','0:0:0:0:0:0:0:1','[13,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',8,1,NULL,'2026-12-01 11:33:32'),(186,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/13/audit','0:0:0:0:0:0:0:1','[13,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',10,1,NULL,'2026-12-01 11:33:32'),(187,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/13/audit','0:0:0:0:0:0:0:1','[13,{\"approved\":true,\"auditRemark\":\"资料来源于公开网络，内容属实，同意发布\"}]',8,1,NULL,'2026-12-01 11:33:32'),(188,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"1927年 连冈中学创办\",\"description\":\"宁化一中前身连冈中学创办，开启宁化现代中学教育先河。\",\"fileId\":null,\"tags\":\"校史,建校\",\"year\":\"1927\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',18,1,NULL,'2026-12-01 11:33:32'),(189,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"1957年 定名福建省宁化第一中学\",\"description\":\"历经宁明清三县联立初级中学、宁化县立初级中学、福建省立宁化中学等名称，1957年正式定名为\\\"福建省宁化第一中学\\\"。\",\"fileId\":null,\"tags\":\"校史,更名\",\"year\":\"1957\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 11:33:32'),(190,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"2024年 高考成绩喜报\",\"description\":\"2024年高考600分以上物理类149人、历史类12人，郑路、黄鑫预录取清华大学。\",\"fileId\":null,\"tags\":\"高考,喜报\",\"year\":\"2024\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 11:33:32'),(191,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省一级达标中学\",\"description\":\"学校通过福建省一级达标中学评估，办学水平获省级认定。\",\"fileId\":null,\"tags\":\"省级荣誉\",\"year\":\"\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 11:33:32'),(192,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"雷霁霖 中国工程院院士\",\"description\":\"1935—2015，宁化一中校友，海水鱼类养殖专家，中国工程院院士，被誉为\\\"中国海水鱼类养殖之父\\\"。\",\"fileId\":null,\"tags\":\"校友,院士\",\"year\":\"1935\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 11:33:32'),(193,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"陈忠表 中远集团前总裁\",\"description\":\"1937年生，宁化一中校友，高级经济师，曾任中国远洋运输（集团）总公司总裁。\",\"fileId\":null,\"tags\":\"校友,企业家\",\"year\":\"1937\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 11:33:32'),(194,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"范必勤 生物学家\",\"description\":\"1931年生，宁化一中校友，著名生物学家。\",\"fileId\":null,\"tags\":\"校友,科学家\",\"year\":\"1931\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 11:33:32'),(195,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"张启舜 水利高级工程师\",\"description\":\"1937年生，宁化一中校友，教授级水利高级工程师、水电专家。\",\"fileId\":null,\"tags\":\"校友,工程师\",\"year\":\"1937\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 11:33:32'),(196,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',91,1,NULL,'2026-12-01 12:39:05'),(197,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',65,1,NULL,'2026-12-01 12:39:17'),(198,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/17','0:0:0:0:0:0:0:1','[17]',21,1,NULL,'2026-12-01 12:39:17'),(199,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/8','0:0:0:0:0:0:0:1','[8]',8,1,NULL,'2026-12-01 12:39:17'),(200,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/7','0:0:0:0:0:0:0:1','[7]',7,1,NULL,'2026-12-01 12:39:17'),(201,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省一级达标高中\",\"description\":\"1996年通过省\\\"二级达标学校\\\"复查验收；2011年6月被福建省教育厅确认为\\\"一级达标高中\\\"；2018年调整为省\\\"二级达标学校\\\"；2022年重新评定为\\\"一级达标高中\\\"。\",\"fileId\":null,\"tags\":\"省级,达标\",\"year\":\"2011\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',9,1,NULL,'2026-12-01 12:39:17'),(202,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省文明校园\",\"description\":\"学校蝉联福建省第八至第十二届\\\"文明学校\\\"称号，并获评福建省第一、二届\\\"文明校园\\\"。\",\"fileId\":null,\"tags\":\"省级,文明校园\",\"year\":\"\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 12:39:17'),(203,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省\\\"五一劳动奖状\\\"\",\"description\":\"2016年获福建省\\\"五一劳动奖状\\\"。\",\"fileId\":null,\"tags\":\"省级,劳动奖状\",\"year\":\"2016\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',5,1,NULL,'2026-12-01 12:39:17'),(204,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省先进基层党组织\",\"description\":\"2021年，学校党总支获福建省先进基层党组织称号。\",\"fileId\":null,\"tags\":\"党建,省级\",\"year\":\"2021\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 12:39:17'),(205,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"全国国防教育示范学校\",\"description\":\"2023年获评全国国防教育示范学校。\",\"fileId\":null,\"tags\":\"国家级\",\"year\":\"2023\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',6,1,NULL,'2026-12-01 12:39:17'),(206,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"省绿色学校/篮球特色学校/航天特色学校\",\"description\":\"学校还先后获得省\\\"绿色学校\\\"、省\\\"篮球特色学校\\\"、省\\\"航天特色学校\\\"、市\\\"素质教育先进学校\\\"等省市级荣誉30余项。\",\"fileId\":null,\"tags\":\"特色学校\",\"year\":\"\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',5,1,NULL,'2026-12-01 12:39:17'),(207,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"2011年 获评省一级达标高中\",\"description\":\"2011年6月，学校被福建省教育厅确认为\\\"一级达标高中\\\"；同年高考章元珏、吴俊杰两名同学被清华大学录取。\",\"fileId\":null,\"tags\":\"荣誉,达标\",\"year\":\"2011\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',6,1,NULL,'2026-12-01 12:39:17'),(208,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"2017年 6名学子录取清华北大\",\"description\":\"2017年高考，宁化一中6名学生被清华北大录取（5人北京大学、1人清华大学）。\",\"fileId\":null,\"tags\":\"高考,清北\",\"year\":\"2017\",\"source\":\"公开网络资料\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-12-01 12:39:17'),(209,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',61,1,NULL,'2026-12-01 12:47:39'),(210,1,'admin','内容管理','删除内容','SecContentController.delete','DELETE /api/sec/content/7','0:0:0:0:0:0:0:1','[7]',8,1,NULL,'2026-12-01 12:47:39'),(211,1,'admin','内容管理','删除内容','SecContentController.delete','DELETE /api/sec/content/8','0:0:0:0:0:0:0:1','[8]',6,1,NULL,'2026-12-01 12:47:39'),(212,1,'admin','内容管理','删除内容','SecContentController.delete','DELETE /api/sec/content/9','0:0:0:0:0:0:0:1','[9]',6,1,NULL,'2026-12-01 12:47:39'),(213,1,'admin','内容管理','删除内容','SecContentController.delete','DELETE /api/sec/content/10','0:0:0:0:0:0:0:1','[10]',6,1,NULL,'2026-12-01 12:47:39'),(214,1,'admin','内容管理','删除内容','SecContentController.delete','DELETE /api/sec/content/11','0:0:0:0:0:0:0:1','[11]',7,1,NULL,'2026-12-01 12:47:39'),(215,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/5','0:0:0:0:0:0:0:1','[5]',6,1,NULL,'2026-12-01 12:47:39'),(216,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/6','0:0:0:0:0:0:0:1','[6]',6,1,NULL,'2026-12-01 12:47:39'),(217,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/7','0:0:0:0:0:0:0:1','[7]',4,0,'资料不存在','2026-12-01 12:47:39'),(218,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/8','0:0:0:0:0:0:0:1','[8]',1,0,'资料不存在','2026-12-01 12:47:39'),(219,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/9','0:0:0:0:0:0:0:1','[9]',12,1,NULL,'2026-12-01 12:47:39'),(220,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/10','0:0:0:0:0:0:0:1','[10]',5,1,NULL,'2026-12-01 12:47:39'),(221,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/11','0:0:0:0:0:0:0:1','[11]',8,1,NULL,'2026-12-01 12:47:39'),(222,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/12','0:0:0:0:0:0:0:1','[12]',6,1,NULL,'2026-12-01 12:47:39'),(223,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/13','0:0:0:0:0:0:0:1','[13]',5,1,NULL,'2026-12-01 12:47:39'),(224,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/3','0:0:0:0:0:0:0:1','[3]',24,1,NULL,'2026-12-01 12:47:39'),(225,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/4','0:0:0:0:0:0:0:1','[4]',8,1,NULL,'2026-12-01 12:47:39'),(226,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/5','0:0:0:0:0:0:0:1','[5]',7,1,NULL,'2026-12-01 12:47:39'),(227,1,'admin','征集管理','删除征集活动','ColCampaignController.delete','DELETE /api/col/campaign/3','0:0:0:0:0:0:0:1','[3]',14,1,NULL,'2026-12-01 12:47:39'),(228,1,'admin','任务督办','删除任务','PmTaskController.delete','DELETE /api/pm/task/5','0:0:0:0:0:0:0:1','[5]',12,1,NULL,'2026-12-01 12:47:39'),(229,1,'admin','预算管理','删除预算科目','PmBudgetController.delete','DELETE /api/pm/budget/5','0:0:0:0:0:0:0:1','[5]',20,1,NULL,'2026-12-01 12:47:39'),(230,1,'admin','项目管理','删除项目','PmProjectController.delete','DELETE /api/pm/project/2','0:0:0:0:0:0:0:1','[2]',25,1,NULL,'2026-12-01 12:47:39'),(231,1,'admin','任务督办','删除任务','PmTaskController.delete','DELETE /api/pm/task/4','0:0:0:0:0:0:0:1','[4]',8,1,NULL,'2026-12-01 12:47:39'),(232,1,'admin','任务督办','删除工作日志','PmWorkLogController.delete','DELETE /api/pm/work-log/2','0:0:0:0:0:0:0:1','[2]',2,0,'工作日志不存在','2026-12-01 12:47:40'),(233,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',63,1,NULL,'2026-12-01 12:53:50'),(234,1,'admin','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"1\",\"content\":\"1\",\"coverFileId\":null,\"startTime\":\"2027-01-04T00:00:00\",\"endTime\":\"2027-01-05T00:00:00\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 12:54:53'),(235,1,'admin','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/4/status','0:0:0:0:0:0:0:1','[4,{\"status\":\"PUBLISHED\"}]',11,1,NULL,'2026-12-01 12:54:56'),(236,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/6/audit','0:0:0:0:0:0:0:1','[6,{\"status\":\"APPROVED\",\"auditRemark\":\"\",\"donorInfo\":\"2\"}]',15,1,NULL,'2026-12-01 12:55:27'),(237,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',189,1,NULL,'2026-12-01 13:01:04'),(238,1,'admin','内容管理','修改内容','SecContentController.update','PUT /api/sec/content','0:0:0:0:0:0:0:1','[{\"id\":12,\"title\":\"学校沿革：从连冈中学到福建省宁化第一中学\",\"content\":\"福建省宁化第一中学创办于1927年，前身为连冈中学，是一所具有悠久办学历史和光荣革命传统的省、市、县重点中学。\\n\\n近百年来，学校几经易名：先后改称\\\"宁明清三县联立初级中学\\\"、\\\"宁化县立初级中学\\\"、\\\"福建省立宁化中学\\\"。1957年，学校正式定名为\\\"福建省宁化第一中学\\\"；1959至1961年间曾短暂更名为\\\"清宁一中\\\"，1961年后恢复现名并沿用至今。\\n\\n学校坐落于宁化县城关北山南麓（翠江镇红色巷130号），占地约72443平方米，绿树成荫，素有\\\"园林式学校\\\"之称，现为福建省一级达标中学。\\n\\n\\\"连冈壁立千重秀，翠水长流一脉清。\\\"建校近百年来，学校秉承优良办学传统，培养了数以万计的优秀学子，是闽西北基础教育的一面旗帜。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null,\"remark\":\"编辑测试\"}]',16,1,NULL,'2026-12-01 13:01:04'),(239,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/7/audit','0:0:0:0:0:0:0:1','[7,{\"status\":\"APPROVED\",\"auditRemark\":\"史料属实\",\"donorInfo\":null,\"category\":\"大事记\"}]',16,1,NULL,'2026-12-01 13:01:04'),(240,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/7','0:0:0:0:0:0:0:1','[7]',14,1,NULL,'2026-12-01 13:01:04'),(241,1,'admin','资料库','删除资料','LibMaterialController.delete','DELETE /api/lib/material/31','0:0:0:0:0:0:0:1','[31]',11,1,NULL,'2026-12-01 13:01:04'),(242,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/6','0:0:0:0:0:0:0:1','[6]',8,1,NULL,'2026-12-01 13:04:17'),(243,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',167,1,NULL,'2026-12-01 13:11:22'),(244,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',60,1,NULL,'2026-12-01 13:11:36'),(245,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',71,1,NULL,'2026-12-01 13:15:20'),(246,1,'admin','征集管理','删除征集活动','ColCampaignController.delete','DELETE /api/col/campaign/4','0:0:0:0:0:0:0:1','[4]',11,1,NULL,'2026-12-01 13:15:26'),(247,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',170,1,NULL,'2026-12-01 13:53:51'),(248,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"ACHIEVEMENT\"}]',346,1,NULL,'2026-12-01 13:53:52'),(249,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"CULTURE\"}]',197,1,NULL,'2026-12-01 13:53:52'),(250,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',205,1,NULL,'2026-12-01 13:55:49'),(251,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"ACHIEVEMENT\"}]',211,1,NULL,'2026-12-01 13:55:49'),(252,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"CULTURE\"}]',127,1,NULL,'2026-12-01 13:55:49'),(253,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"MORAL\"}]',12,1,NULL,'2026-12-01 13:55:49'),(254,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',64,1,NULL,'2026-12-01 13:58:27'),(255,1,'admin','AI探查','修改探查来源','AiSourceController.update','PUT /api/ai/source/1','0:0:0:0:0:0:0:1','[1,{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"sourceName\":\"宁化县政府·宁化要闻\",\"sourceUrl\":\"http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/\",\"status\":1,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',5,1,NULL,'2026-12-01 13:58:27'),(256,1,'admin','AI探查','修改探查来源','AiSourceController.update','PUT /api/ai/source/2','0:0:0:0:0:0:0:1','[2,{\"id\":null,\"sectionCode\":\"CULTURE\",\"sourceName\":\"宁化县政府·政务公开\",\"sourceUrl\":\"http://www.fjnh.gov.cn/xxgk/gzdt/nhyw/\",\"status\":1,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 13:58:27'),(257,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"keyword\":\"教育\",\"status\":null}]',10,1,NULL,'2026-12-01 13:58:27'),(258,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"keyword\":\"学校\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:27'),(259,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"keyword\":\"学生\",\"status\":null}]',7,1,NULL,'2026-12-01 13:58:27'),(260,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"keyword\":\"校园\",\"status\":null}]',9,1,NULL,'2026-12-01 13:58:27'),(261,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ACHIEVEMENT\",\"keyword\":\"一中\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:27'),(262,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"MORAL\",\"keyword\":\"文明实践\",\"status\":null}]',21,1,NULL,'2026-12-01 13:58:27'),(263,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"MORAL\",\"keyword\":\"宣讲\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(264,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"MORAL\",\"keyword\":\"全会\",\"status\":null}]',6,1,NULL,'2026-12-01 13:58:28'),(265,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"MORAL\",\"keyword\":\"爱国主义\",\"status\":null}]',7,1,NULL,'2026-12-01 13:58:28'),(266,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"HISTORY\",\"keyword\":\"红军\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(267,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"HISTORY\",\"keyword\":\"长征\",\"status\":null}]',7,1,NULL,'2026-12-01 13:58:28'),(268,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"HISTORY\",\"keyword\":\"爱国主义\",\"status\":null}]',6,1,NULL,'2026-12-01 13:58:28'),(269,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"HISTORY\",\"keyword\":\"革命\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(270,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"TEACHER\",\"keyword\":\"教研\",\"status\":null}]',1,0,'该板块下关键词已存在','2026-12-01 13:58:28'),(271,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"TEACHER\",\"keyword\":\"培训班\",\"status\":null}]',5,1,NULL,'2026-12-01 13:58:28'),(272,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"TEACHER\",\"keyword\":\"教学\",\"status\":null}]',9,1,NULL,'2026-12-01 13:58:28'),(273,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"FUTURE\",\"keyword\":\"项目\",\"status\":null}]',9,1,NULL,'2026-12-01 13:58:28'),(274,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"FUTURE\",\"keyword\":\"建设\",\"status\":null}]',3,0,'该板块下关键词已存在','2026-12-01 13:58:28'),(275,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ALUMNI\",\"keyword\":\"台胞\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(276,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ALUMNI\",\"keyword\":\"祖地\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(277,1,'admin','AI探查','新增探查关键词','AiKeywordController.create','POST /api/ai/keyword','0:0:0:0:0:0:0:1','[{\"id\":null,\"sectionCode\":\"ALUMNI\",\"keyword\":\"爱心\",\"status\":null}]',8,1,NULL,'2026-12-01 13:58:28'),(278,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',70,1,NULL,'2026-12-01 13:58:45'),(279,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"ACHIEVEMENT\"}]',223,1,NULL,'2026-12-01 13:58:45'),(280,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"CULTURE\"}]',160,1,NULL,'2026-12-01 13:58:45'),(281,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"MORAL\"}]',14,1,NULL,'2026-12-01 13:58:45'),(282,1,'admin','AI探查','手动触发AI采集','AiCollectController.trigger','POST /api/ai/collect/trigger','0:0:0:0:0:0:0:1','[{\"sectionCode\":\"HISTORY\"}]',11,1,NULL,'2026-12-01 13:58:45'),(283,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/9','0:0:0:0:0:0:0:1','[9]',22,1,NULL,'2026-12-01 14:47:12'),(284,1,'admin','征集管理','删除投稿','ColSubmissionController.delete','DELETE /api/col/submission/8','0:0:0:0:0:0:0:1','[8]',8,1,NULL,'2026-12-01 14:47:14'),(285,1,'admin','角色管理','删除角色','RoleController.delete','DELETE /api/system/role/5','0:0:0:0:0:0:0:1','[5]',13,1,NULL,'2026-12-01 15:33:30'),(286,1,'admin','项目管理','创建项目','PmProjectController.create','POST /api/pm/project','0:0:0:0:0:0:0:1','[{\"id\":null,\"name\":\"12312\",\"intro\":\"1231\",\"startDate\":\"2026-12-09\",\"endDate\":\"2027-01-19\",\"status\":\"PLANNING\",\"budgetTotal\":30000,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',16,1,NULL,'2026-12-01 15:44:26'),(287,1,'admin','预算管理','新增预算科目','PmBudgetController.create','POST /api/pm/budget','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":3,\"parentId\":null,\"itemName\":\"3123\",\"amount\":3000,\"usedAmount\":null,\"reservedAmount\":null,\"purpose\":\"123\",\"sort\":0,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 15:44:41'),(288,1,'admin','纲要管理','保存纲要新版本','PmOutlineController.create','POST /api/pm/outline','0:0:0:0:0:0:0:1','[{\"projectId\":3,\"docType\":\"OUTLINE\",\"title\":\"123\",\"content\":\"213123\",\"remark\":\"213\"}]',9,1,NULL,'2026-12-01 15:44:49'),(289,1,'admin','纲要管理','保存纲要新版本','PmOutlineController.create','POST /api/pm/outline','0:0:0:0:0:0:0:1','[{\"projectId\":3,\"docType\":\"DESIGN\",\"title\":\"123\",\"content\":\"213\",\"remark\":\"123\"}]',8,1,NULL,'2026-12-01 15:44:55'),(290,1,'admin','任务督办','新增任务','PmTaskController.create','POST /api/pm/task','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":3,\"sectionCode\":\"HISTORY\",\"taskName\":\"123\",\"assigneeId\":2,\"startDate\":\"2026-12-10\",\"endDate\":\"2027-01-19\",\"progress\":null,\"status\":null,\"acceptStandard\":\"23132\",\"parentId\":null,\"sort\":2,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-12-01 15:45:11'),(291,1,'admin','任务督办','填写工作日志','PmWorkLogController.create','POST /api/pm/work-log','0:0:0:0:0:0:0:1','[{\"taskId\":6,\"content\":\"123\",\"problem\":\"312\",\"result\":\"213\",\"logDate\":\"2026-12-01\"}]',7,1,NULL,'2026-12-01 15:45:20');
/*!40000 ALTER TABLE `sys_operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `code` varchar(64) NOT NULL COMMENT '瑙掕壊缂栫爜(鍞竴)',
  `name` varchar(64) NOT NULL COMMENT '瑙掕壊鍚嶇О',
  `description` varchar(255) DEFAULT NULL COMMENT '瑙掕壊鎻忚堪',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鍚敤 0鍋滅敤',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎: 1宸插垹闄� 0姝ｅ父',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='瑙掕壊琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'ADMIN','超级管理员','拥有系统全部权限',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(2,'AUDITOR','审核管理员','负责内容审核',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(3,'EDITOR','板块编辑员','负责板块内容编辑',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(4,'VIEWER','只读观察员','仅可查看',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(5,'XIAOZHANG','校长','',1,'2026-11-30 16:25:18','2026-12-01 15:33:30',1);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `username` varchar(64) NOT NULL COMMENT '鐧诲綍璐﹀彿',
  `password` varchar(128) NOT NULL COMMENT '瀵嗙爜(BCrypt)',
  `nickname` varchar(64) DEFAULT NULL COMMENT '鏄电О/濮撳悕',
  `avatar` varchar(255) DEFAULT NULL COMMENT '澶村儚URL',
  `phone` varchar(32) DEFAULT NULL COMMENT '鎵嬫満鍙�',
  `email` varchar(128) DEFAULT NULL COMMENT '閭',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '鐘舵��: 1鍚敤 0鍋滅敤',
  `last_login_time` datetime DEFAULT NULL COMMENT '鏈�鍚庣櫥褰曟椂闂�',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '閫昏緫鍒犻櫎: 1宸插垹闄� 0姝ｅ父',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鐢ㄦ埛琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$fcqx6U5yohZkD0ZAZMZV4OZFd5MbzlQ9ccPhYnQAEQtzeFDp5XPFC','系统管理员',NULL,NULL,NULL,1,'2026-12-01 13:58:45','2026-10-20 15:12:23','2026-12-01 13:58:45',0),(2,'AdminMax','$2a$10$xTSm9PULaBR5uOKlpUym9u7tpqzT2xdcFRCVt8/gNYqRCq6quydVu','213',NULL,'19907532971','3064391340@qq.com',1,'2026-11-30 16:24:33','2026-11-30 16:23:54','2026-11-30 16:24:32',0);
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `role_id` bigint NOT NULL COMMENT '瑙掕壊ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鐢ㄦ埛瑙掕壊鍏宠仈琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1),(2,2,1);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tasks`
--

DROP TABLE IF EXISTS `tasks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tasks` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `assignee` varchar(64) DEFAULT NULL,
  `board` varchar(32) DEFAULT NULL,
  `deadline` varchar(10) DEFAULT NULL,
  `acceptance` text,
  `status` varchar(16) DEFAULT '未开始',
  `created_by` varchar(64) DEFAULT NULL,
  `created_at` varchar(19) DEFAULT NULL,
  `done_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tasks`
--

LOCK TABLES `tasks` WRITE;
/*!40000 ALTER TABLE `tasks` DISABLE KEYS */;
INSERT INTO `tasks` VALUES (1,'平台后端接口开发','张明','timeline','2026-09-30','接口文档齐全、通过联调','进行中','admin','2026-09-14 11:50:45',NULL),(2,'前台展示页面联调','李华','timeline','2026-10-10','六板块页面与接口对接完成','进行中','admin','2026-09-14 11:50:45',NULL),(3,'老照片数字化扫描（第一批）','陈静','timeline','2026-08-15','500 张老照片完成扫描建档','已完成','admin','2026-09-14 11:50:45','2026-08-12 16:00:00'),(4,'校友风采板块素材整理','林编辑','alumni','2026-09-20','不少于 30 位校友条目入库','进行中','admin','2026-09-14 11:50:45',NULL),(5,'大事记 1927-2000 年条目校对','王复审','events','2026-08-31','史实核对无误并签字确认','进行中','admin','2026-09-14 11:50:45',NULL),(6,'荣誉奖状高清翻拍','陈静','honors','2026-10-15','省级以上荣誉全部翻拍入库','未开始','admin','2026-09-14 11:50:45',NULL),(7,'校园文化板块文案撰写','林编辑','culture','2026-09-25','校训、校歌、校园景观文案定稿','进行中','admin','2026-09-14 11:50:45',NULL),(8,'师资队伍信息采集','黄敏','teachers','2026-10-20','在职高级教师信息完整率 100%','未开始','admin','2026-09-14 11:50:45',NULL),(9,'平台安全与权限测试','张明','timeline','2026-11-10','四级角色权限用例全部通过','未开始','admin','2026-09-14 11:50:45',NULL);
/*!40000 ALTER TABLE `tasks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL,
  `password` varchar(128) NOT NULL,
  `display_name` varchar(64) DEFAULT NULL,
  `role` varchar(16) NOT NULL,
  `section` varchar(32) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','demo123','系统管理员','admin',NULL),(2,'reviewer','demo123','王复审','reviewer',NULL),(3,'editor','demo123','林编辑','editor','alumni'),(4,'viewer','demo123','访客账号','viewer',NULL);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `visit_log`
--

DROP TABLE IF EXISTS `visit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `visit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '涓婚敭',
  `page` varchar(128) DEFAULT NULL COMMENT '璁块棶椤甸潰',
  `section_code` varchar(64) DEFAULT NULL COMMENT '鏉垮潡缂栫爜',
  `ip` varchar(64) DEFAULT NULL COMMENT '璁块棶IP',
  `user_agent` varchar(500) DEFAULT NULL COMMENT 'User-Agent',
  `visit_date` date DEFAULT NULL COMMENT '璁块棶鏃ユ湡',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`),
  KEY `idx_visit_date` (`visit_date`),
  KEY `idx_section` (`section_code`)
) ENGINE=InnoDB AUTO_INCREMENT=228 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='璁块棶缁熻琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `visit_log`
--

LOCK TABLES `visit_log` WRITE;
/*!40000 ALTER TABLE `visit_log` DISABLE KEYS */;
INSERT INTO `visit_log` VALUES (1,'/',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 11:52:53'),(2,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 11:58:23'),(3,'/',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(4,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(5,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(6,'/honor',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(7,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:31'),(8,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:33'),(9,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:34'),(10,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:35'),(11,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:36'),(12,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:36'),(13,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:37'),(14,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:37'),(15,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:38'),(16,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:38'),(17,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:39'),(18,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:43'),(19,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:43'),(20,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(21,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(22,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(23,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(24,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(25,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(26,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:46'),(27,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:46'),(28,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:47'),(29,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:49'),(30,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 13:58:26'),(31,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:31'),(32,'/content/8','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:32'),(33,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:36'),(34,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:36'),(35,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 17:19:16'),(36,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:37:53'),(37,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:23'),(38,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:23'),(39,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:24'),(40,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:24'),(41,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:25'),(42,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:25'),(43,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:26'),(44,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:27'),(45,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:25'),(46,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:26'),(47,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:27'),(48,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:29'),(49,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:32'),(50,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:33'),(51,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:35'),(52,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:36'),(53,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:38'),(54,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:38'),(55,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:43'),(56,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:46'),(57,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:46'),(58,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:48'),(59,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:49'),(60,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:50'),(61,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:50'),(62,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:01'),(63,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:01'),(64,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:03'),(65,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:05'),(66,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:06'),(67,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 21:38:33'),(68,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 21:56:03'),(69,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-23','2026-11-23 09:11:26'),(70,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 13:46:38'),(71,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:01'),(72,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:01'),(73,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:01'),(74,'/content/9','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:02'),(75,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:04'),(76,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:04'),(77,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:05'),(78,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-24','2026-11-24 15:38:06'),(79,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:26'),(80,'/content/7','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:33'),(81,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:46'),(82,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:56'),(83,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:56'),(84,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:56'),(85,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:57'),(86,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:58'),(87,'/content/7','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:19:58'),(88,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:00'),(89,'/content/8','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:00'),(90,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:01'),(91,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:03'),(92,'/content/9','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:03'),(93,'/content/9','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:03'),(94,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:04'),(95,'/content/10','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:05'),(96,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:06'),(97,'/content/9','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:07'),(98,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:07'),(99,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:09'),(100,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:11'),(101,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:20:11'),(102,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:21:03'),(103,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:21:04'),(104,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-26','2026-11-26 18:57:14'),(105,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:28'),(106,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:28'),(107,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:29'),(108,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:37'),(109,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:38'),(110,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:39'),(111,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:39'),(112,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:39'),(113,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:39'),(114,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:40'),(115,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:41'),(116,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:41'),(117,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:41'),(118,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:42'),(119,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:42'),(120,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:52'),(121,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-27','2026-11-27 17:20:52'),(122,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:44:55'),(123,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:44:58'),(124,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:44:59'),(125,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:00'),(126,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:00'),(127,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:01'),(128,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:01'),(129,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:02'),(130,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:02'),(131,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:03'),(132,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:03'),(133,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:04'),(134,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-30','2026-11-30 16:45:05'),(135,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:34:00'),(136,'pages/timeline/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:34:44'),(137,'pages/honor/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:34:54'),(138,'pages/timeline/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:34:55'),(139,'pages/honor/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:35:46'),(140,'pages/people/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:38:31'),(141,'pages/timeline/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:44:18'),(142,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:44:20'),(143,'pages/donor/donor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:44:24'),(144,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:38'),(145,'pages/donor/donor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:40'),(146,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:43'),(147,'pages/honor/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:44'),(148,'pages/people/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:45'),(149,'pages/timeline/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:45:50'),(150,'pages/honor/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:48:44'),(151,'pages/people/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:48:44'),(152,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:48:59'),(153,'pages/people/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:00'),(154,'pages/honor/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:07'),(155,'pages/timeline/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:19'),(156,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:23'),(157,'pages/section/section','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:27'),(158,'pages/content/content','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s1 winId/s1 token/d88edb6db8cd0b9d487144083550913e','2026-12-01','2026-12-01 12:49:30'),(159,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:50:11'),(160,'/content/12','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:50:14'),(161,'/content/12','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:38'),(162,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:40'),(163,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:41'),(164,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:42'),(165,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:43'),(166,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:44'),(167,'/content/14','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:45'),(168,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:49'),(169,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:49'),(170,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:50'),(171,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:50'),(172,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:50'),(173,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:51'),(174,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:51'),(175,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:55'),(176,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:56'),(177,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:57'),(178,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:57'),(179,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:57'),(180,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:58'),(181,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:58'),(182,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:58'),(183,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:59'),(184,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:52:59'),(185,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:54:07'),(186,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:54:13'),(187,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:33'),(188,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:34'),(189,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:35'),(190,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:36'),(191,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:36'),(192,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:36'),(193,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:37'),(194,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:37'),(195,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:37'),(196,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:38'),(197,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:38'),(198,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:39'),(199,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:39'),(200,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:40'),(201,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:40'),(202,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:41'),(203,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:41'),(204,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:42'),(205,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 12:55:42'),(206,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:00:06'),(207,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:00:07'),(208,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:00:07'),(209,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:00:08'),(210,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:00:08'),(211,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:01:45'),(212,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:01:49'),(213,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 13:01:50'),(214,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:01:47'),(215,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:46:33'),(216,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:46:35'),(217,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:47:23'),(218,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:47:24'),(219,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:47:25'),(220,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 14:47:25'),(221,'pages/home/home','','0:0:0:0:0:0:0:1','Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.02.2608080 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/76157306 sid/s0 winId/s0 token/b276b2817714004879b7408f2ba5f436','2026-12-01','2026-12-01 15:02:58'),(222,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:10:31'),(223,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:10:37'),(224,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:30:42'),(225,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:30:44'),(226,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:30:54'),(227,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-12-01','2026-12-01 15:31:03');
/*!40000 ALTER TABLE `visit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `visits`
--

DROP TABLE IF EXISTS `visits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `visits` (
  `id` int NOT NULL AUTO_INCREMENT,
  `page` varchar(255) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `ts` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `visits`
--

LOCK TABLES `visits` WRITE;
/*!40000 ALTER TABLE `visits` DISABLE KEYS */;
INSERT INTO `visits` VALUES (1,'/','127.0.0.1','2026-09-08 10:00:00'),(2,'/','127.0.0.1','2026-09-08 11:01:00'),(3,'/','127.0.0.1','2026-09-08 12:02:00'),(4,'/','127.0.0.1','2026-09-09 10:00:00'),(5,'/','127.0.0.1','2026-09-09 11:01:00'),(6,'/','127.0.0.1','2026-09-09 12:02:00'),(7,'/','127.0.0.1','2026-09-09 13:03:00'),(8,'/','127.0.0.1','2026-09-10 10:00:00'),(9,'/','127.0.0.1','2026-09-10 11:01:00'),(10,'/','127.0.0.1','2026-09-10 12:02:00'),(11,'/','127.0.0.1','2026-09-10 13:03:00'),(12,'/','127.0.0.1','2026-09-10 14:04:00'),(13,'/','127.0.0.1','2026-09-11 10:00:00'),(14,'/','127.0.0.1','2026-09-11 11:01:00'),(15,'/','127.0.0.1','2026-09-11 12:02:00'),(16,'/','127.0.0.1','2026-09-11 13:03:00'),(17,'/','127.0.0.1','2026-09-11 14:04:00'),(18,'/','127.0.0.1','2026-09-11 15:05:00'),(19,'/','127.0.0.1','2026-09-12 10:00:00'),(20,'/','127.0.0.1','2026-09-12 11:01:00'),(21,'/','127.0.0.1','2026-09-12 12:02:00'),(22,'/','127.0.0.1','2026-09-12 13:03:00'),(23,'/','127.0.0.1','2026-09-12 14:04:00'),(24,'/','127.0.0.1','2026-09-12 15:05:00'),(25,'/','127.0.0.1','2026-09-12 16:00:00'),(26,'/','127.0.0.1','2026-09-13 10:00:00'),(27,'/','127.0.0.1','2026-09-13 11:01:00'),(28,'/','127.0.0.1','2026-09-13 12:02:00'),(29,'/','127.0.0.1','2026-09-13 13:03:00'),(30,'/','127.0.0.1','2026-09-13 14:04:00'),(31,'/','127.0.0.1','2026-09-13 15:05:00'),(32,'/','127.0.0.1','2026-09-13 16:00:00'),(33,'/','127.0.0.1','2026-09-13 17:01:00'),(34,'/','127.0.0.1','2026-09-14 10:00:00'),(35,'/','127.0.0.1','2026-09-14 11:01:00'),(36,'/','127.0.0.1','2026-09-14 12:02:00'),(37,'/','127.0.0.1','2026-09-14 13:03:00'),(38,'/','127.0.0.1','2026-09-14 14:04:00'),(39,'/','127.0.0.1','2026-09-14 15:05:00'),(40,'/','127.0.0.1','2026-09-14 16:00:00'),(41,'/','127.0.0.1','2026-09-14 17:01:00'),(42,'/','127.0.0.1','2026-09-14 18:02:00'),(43,'/','127.0.0.1','2026-09-14 12:03:42'),(44,'/','127.0.0.1','2026-09-14 12:03:42'),(45,'/','127.0.0.1','2026-09-14 12:03:42');
/*!40000 ALTER TABLE `visits` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `work_logs`
--

DROP TABLE IF EXISTS `work_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `work_logs` (
  `id` int NOT NULL AUTO_INCREMENT,
  `task_id` int DEFAULT NULL,
  `author` varchar(64) DEFAULT NULL,
  `content` text,
  `created_at` varchar(19) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `work_logs`
--

LOCK TABLES `work_logs` WRITE;
/*!40000 ALTER TABLE `work_logs` DISABLE KEYS */;
INSERT INTO `work_logs` VALUES (1,1,'张明','完成登录鉴权与项目管理接口开发，明日开始征集审核流。','2026-09-11 10:20:00'),(2,1,'张明','接口联调中发现分页参数需统一，已与前端确认 page/per_page 规范。','2026-09-13 15:40:00'),(3,4,'林编辑','已整理 78 届、85 届校友素材 18 条，部分照片年代待与校友核实。','2026-09-12 09:15:00'),(4,5,'王复审','1927-1960 年大事记条目已核对 40 条，发现 3 处年份存疑，待查县志。','2026-09-13 11:05:00');
/*!40000 ALTER TABLE `work_logs` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-01 15:49:19
