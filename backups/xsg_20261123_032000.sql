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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI鎺㈡煡璇嶅簱琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_keyword`
--

LOCK TABLES `ai_keyword` WRITE;
/*!40000 ALTER TABLE `ai_keyword` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI绱犳潗姹犺〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_material`
--

LOCK TABLES `ai_material` WRITE;
/*!40000 ALTER TABLE `ai_material` DISABLE KEYS */;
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI鎺㈡煡鏉ユ簮(RSS)';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_source`
--

LOCK TABLES `ai_source` WRITE;
/*!40000 ALTER TABLE `ai_source` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='澶囦唤璁板綍';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `backup_record`
--

LOCK TABLES `backup_record` WRITE;
/*!40000 ALTER TABLE `backup_record` DISABLE KEYS */;
INSERT INTO `backup_record` VALUES (1,'xsg_20261021_121339.sql','F:\\planb\\校史馆\\xsg-server\\.\\backups\\xsg_20261021_121339.sql',96993,'MANUAL','SUCCESS','备份成功','2026-10-21 12:13:39');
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='寰侀泦娲诲姩琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `col_campaign`
--

LOCK TABLES `col_campaign` WRITE;
/*!40000 ALTER TABLE `col_campaign` DISABLE KEYS */;
INSERT INTO `col_campaign` VALUES (2,'校史资料有奖征集','面向全校师生、离退休教师、海内外校友征集老照片、老证件、校史故事等珍贵资料。',NULL,'2026-01-01 00:00:00','2027-12-31 23:59:59','PUBLISHED',0,'2026-10-21 11:56:15','2026-10-21 11:56:15',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎶曠琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `col_submission`
--

LOCK TABLES `col_submission` WRITE;
/*!40000 ALTER TABLE `col_submission` DISABLE KEYS */;
INSERT INTO `col_submission` VALUES (3,2,'王德发老师',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','王德发老师','2026-10-21 11:56:15','2026-10-21 11:56:15',0),(4,2,'1985届校友陈明远',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','1985届校友陈明远','2026-10-21 11:56:15','2026-10-21 11:56:15',0),(5,2,'退休教师林秀兰',NULL,0,'IMAGE','老照片捐赠','珍贵校史照片一组','1980年代','APPROVED','珍贵史料，予以采用','退休教师林秀兰','2026-10-21 11:56:15','2026-10-21 11:56:15',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='璧勬枡搴撹〃';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lib_material`
--

LOCK TABLES `lib_material` WRITE;
/*!40000 ALTER TABLE `lib_material` DISABLE KEYS */;
INSERT INTO `lib_material` VALUES (5,'大事记','1939年 学校创办','宁化县立初级中学成立，首届招生120人。',NULL,'建校,大事','1939','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(6,'大事记','2005年 新校区落成','占地180亩的新校区正式启用，办学条件实现跨越式提升。',NULL,'新校区','2005','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(7,'荣誉','福建省一级达标中学','2006年通过福建省一级达标中学评估验收。',NULL,'省级荣誉','2006','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(8,'荣誉','全国校园足球特色学校','2018年获评全国青少年校园足球特色学校。',NULL,'国家级','2018','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(9,'人物','张慧敏 特级教师','省级特级教师，全国优秀教师，从教32年，培养清华北大学生11人。',NULL,'名师,特级','1968','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(10,'人物','李国强 杰出校友','1978届校友，中科院院士，材料科学领域著名专家。',NULL,'校友,院士','1956','校史档案室','人工上传','ENABLED','2026-10-21 11:53:47','2026-10-21 11:53:47',0),(11,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','退休教师林秀兰','征集','ENABLED','2026-10-21 11:56:16','2026-10-21 11:56:16',0),(12,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','1985届校友陈明远','征集','ENABLED','2026-10-21 11:56:16','2026-10-21 11:56:16',0),(13,'图片','老照片捐赠','珍贵校史照片一组',NULL,NULL,'1980年代','王德发老师','征集','ENABLED','2026-10-21 11:56:16','2026-10-21 11:56:16',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='棰勭畻绉戠洰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_budget_item`
--

LOCK TABLES `pm_budget_item` WRITE;
/*!40000 ALTER TABLE `pm_budget_item` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='绾茶/璁捐鏂瑰悜鐗堟湰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_outline_doc`
--

LOCK TABLES `pm_outline_doc` WRITE;
/*!40000 ALTER TABLE `pm_outline_doc` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='椤圭洰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_project`
--

LOCK TABLES `pm_project` WRITE;
/*!40000 ALTER TABLE `pm_project` DISABLE KEYS */;
INSERT INTO `pm_project` VALUES (1,'宁化一中数字化校史馆建设项目','宁化一中数字化校史馆平台建设项目','2026-03-01','2026-12-31','IN_PROGRESS',100000.00,'2026-10-20 15:35:00','2026-10-20 15:35:45',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='浠诲姟/Gantt琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_task`
--

LOCK TABLES `pm_task` WRITE;
/*!40000 ALTER TABLE `pm_task` DISABLE KEYS */;
INSERT INTO `pm_task` VALUES (4,1,'HISTORY','1',1,'2026-11-10','2026-11-25',0,'TODO','rrr',NULL,1,'2026-10-21 15:23:36','2026-10-21 15:23:36',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='宸ヤ綔鏃ュ織琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pm_work_log`
--

LOCK TABLES `pm_work_log` WRITE;
/*!40000 ALTER TABLE `pm_work_log` DISABLE KEYS */;
INSERT INTO `pm_work_log` VALUES (2,4,1,'6','6','6','2026-10-21','2026-10-21 15:23:47');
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
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏉垮潡鍐呭琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sec_content`
--

LOCK TABLES `sec_content` WRITE;
/*!40000 ALTER TABLE `sec_content` DISABLE KEYS */;
INSERT INTO `sec_content` VALUES (7,1,'宁化一中建校八十载','学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\"明德 笃学 健体 报国\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。','ARTICLE',NULL,1,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-10-21 11:53:46',0),(8,2,'省级名师工作室落户我校','2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-10-21 11:53:46',0),(9,4,'2025届高考再创佳绩','2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。','ARTICLE',NULL,1,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-10-21 11:53:46',0),(10,5,'第十八届校园文化艺术节落幕','为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-10-21 11:53:46',0),(11,6,'校友陈明远捐资百万设立奖学基金','1985届校友陈明远先生回校捐资100万元设立\"明远奖学金\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。','ARTICLE',NULL,0,'2026-10-21 11:53:47','PUBLISHED',1,1,'示例数据快速过审','2026-10-21 11:53:46','2026-10-21 11:53:46',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鏉垮潡鍐呭鐗堟湰琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sec_content_version`
--

LOCK TABLES `sec_content_version` WRITE;
/*!40000 ALTER TABLE `sec_content_version` DISABLE KEYS */;
INSERT INTO `sec_content_version` VALUES (10,7,1,'宁化一中建校八十载','学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\"明德 笃学 健体 报国\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。','创建',1,'2026-10-21 11:53:46'),(11,8,1,'省级名师工作室落户我校','2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。','创建',1,'2026-10-21 11:53:46'),(12,9,1,'2025届高考再创佳绩','2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。','创建',1,'2026-10-21 11:53:46'),(13,10,1,'第十八届校园文化艺术节落幕','为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。','创建',1,'2026-10-21 11:53:46'),(14,11,1,'校友陈明远捐资百万设立奖学基金','1985届校友陈明远先生回校捐资100万元设立\"明远奖学金\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。','创建',1,'2026-10-21 11:53:46');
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
) ENGINE=InnoDB AUTO_INCREMENT=144 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鎿嶄綔鏃ュ織琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_operation_log`
--

LOCK TABLES `sys_operation_log` WRITE;
/*!40000 ALTER TABLE `sys_operation_log` DISABLE KEYS */;
INSERT INTO `sys_operation_log` VALUES (2,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',273,1,NULL,'2026-10-20 15:15:23'),(3,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',166,1,NULL,'2026-10-20 15:35:31'),(25,1,'admin','文件管理','上传文件','FileController.upload','POST /api/file/upload','0:0:0:0:0:0:0:1','[\"[StandardMultipartFile]\",\"budget\"]',9,1,NULL,'2026-10-20 15:37:50'),(28,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',67,1,NULL,'2026-10-20 17:27:40'),(29,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',214,1,NULL,'2026-10-20 18:19:16'),(32,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',167,1,NULL,'2026-10-20 18:46:03'),(33,1,'admin','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"校史资料征集\",\"content\":\"collecting\",\"coverFileId\":null,\"startTime\":\"2026-10-01T00:00:00\",\"endTime\":\"2026-12-31T23:59:59\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-10-20 18:46:03'),(34,1,'admin','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/1/status','0:0:0:0:0:0:0:1','[1,{\"status\":\"PUBLISHED\"}]',12,1,NULL,'2026-10-20 18:46:03'),(35,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',72,1,NULL,'2026-10-20 18:46:23'),(36,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/1/audit','0:0:0:0:0:0:0:1','[1,{\"status\":\"APPROVED\",\"auditRemark\":null,\"donorInfo\":null}]',16,1,NULL,'2026-10-20 18:46:23'),(37,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',84,1,NULL,'2026-10-20 20:40:41'),(38,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/2/audit','0:0:0:0:0:0:0:1','[2,{\"status\":\"APPROVED\",\"auditRemark\":\"ok\",\"donorInfo\":\"TestAlumni\"}]',17,1,NULL,'2026-10-20 20:40:41'),(39,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',236,1,NULL,'2026-10-21 00:45:28'),(49,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',75,1,NULL,'2026-10-21 02:41:16'),(50,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',69,1,NULL,'2026-10-21 02:41:53'),(52,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',76,1,NULL,'2026-10-21 02:42:15'),(54,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',67,1,NULL,'2026-10-21 02:42:42'),(61,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',202,1,NULL,'2026-10-21 02:45:23'),(72,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',81,1,NULL,'2026-10-21 02:46:08'),(77,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',249,1,NULL,'2026-10-21 11:27:40'),(82,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',78,1,NULL,'2026-10-21 11:28:07'),(85,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',263,1,NULL,'2026-10-21 11:52:53'),(86,1,'admin','门户设置','更新门户设置','PortalSettingController.update','PUT /api/portal/setting','0:0:0:0:0:0:0:1','[{\"settingKey\":\"theme\",\"settingValue\":\"blue\"}]',16,1,NULL,'2026-10-21 11:52:53'),(87,1,'admin','门户设置','更新门户设置','PortalSettingController.update','PUT /api/portal/setting','0:0:0:0:0:0:0:1','[{\"settingKey\":\"theme\",\"settingValue\":\"red\"}]',13,1,NULL,'2026-10-21 11:52:53'),(88,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',82,1,NULL,'2026-10-21 11:53:46'),(89,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":1,\"title\":\"宁化一中建校八十载\",\"content\":\"学校创办于1939年，前身为宁化县立初级中学。八十余载春秋，学校秉承\\\"明德 笃学 健体 报国\\\"校训，培养了数万名优秀学子，发展成为福建省知名完全中学。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null}]',16,1,NULL,'2026-10-21 11:53:46'),(90,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":2,\"title\":\"省级名师工作室落户我校\",\"content\":\"2024年，我校语文教研组获评省级名师工作室，现有特级教师3人、省市学科带头人28人，师资力量位居全市前列。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',12,1,NULL,'2026-10-21 11:53:46'),(91,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":4,\"title\":\"2025届高考再创佳绩\",\"content\":\"2025年高考本科上线率达92.6%，600分以上考生58人，2名同学被清华北大录取，学科竞赛获省级以上奖项137人次。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":1,\"publishTime\":null}]',13,1,NULL,'2026-10-21 11:53:46'),(92,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":5,\"title\":\"第十八届校园文化艺术节落幕\",\"content\":\"为期两周的艺术节涵盖合唱比赛、书画展、课本剧展演等12项活动，全校师生全员参与，展现了良好的精神风貌。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',44,1,NULL,'2026-10-21 11:53:46'),(93,1,'admin','内容管理','新增内容','SecContentController.create','POST /api/sec/content','0:0:0:0:0:0:0:1','[{\"sectionId\":6,\"title\":\"校友陈明远捐资百万设立奖学基金\",\"content\":\"1985届校友陈明远先生回校捐资100万元设立\\\"明远奖学金\\\"，用于奖励品学兼优的在校学生，已累计资助学生200余人次。\",\"contentType\":\"ARTICLE\",\"coverFileId\":null,\"isTop\":0,\"publishTime\":null}]',11,1,NULL,'2026-10-21 11:53:46'),(94,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/9/submit','0:0:0:0:0:0:0:1','[9]',15,1,NULL,'2026-10-21 11:53:46'),(95,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',11,1,NULL,'2026-10-21 11:53:46'),(96,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',11,1,NULL,'2026-10-21 11:53:46'),(97,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/9/audit','0:0:0:0:0:0:0:1','[9,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',12,1,NULL,'2026-10-21 11:53:46'),(98,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/7/submit','0:0:0:0:0:0:0:1','[7]',10,1,NULL,'2026-10-21 11:53:46'),(99,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',13,1,NULL,'2026-10-21 11:53:46'),(100,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:46'),(101,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/7/audit','0:0:0:0:0:0:0:1','[7,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',10,1,NULL,'2026-10-21 11:53:46'),(102,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/11/submit','0:0:0:0:0:0:0:1','[11]',8,1,NULL,'2026-10-21 11:53:46'),(103,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',8,1,NULL,'2026-10-21 11:53:46'),(104,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',12,1,NULL,'2026-10-21 11:53:47'),(105,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/11/audit','0:0:0:0:0:0:0:1','[11,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(106,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/10/submit','0:0:0:0:0:0:0:1','[10]',11,1,NULL,'2026-10-21 11:53:47'),(107,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',8,1,NULL,'2026-10-21 11:53:47'),(108,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',7,1,NULL,'2026-10-21 11:53:47'),(109,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/10/audit','0:0:0:0:0:0:0:1','[10,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(110,1,'admin','内容管理','提交审核','SecContentController.submit','PUT /api/sec/content/8/submit','0:0:0:0:0:0:0:1','[8]',7,1,NULL,'2026-10-21 11:53:47'),(111,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(112,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(113,1,'admin','内容管理','内容审核','SecContentController.audit','PUT /api/sec/content/8/audit','0:0:0:0:0:0:0:1','[8,{\"approved\":true,\"auditRemark\":\"示例数据快速过审\"}]',9,1,NULL,'2026-10-21 11:53:47'),(114,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"1939年 学校创办\",\"description\":\"宁化县立初级中学成立，首届招生120人。\",\"fileId\":null,\"tags\":\"建校,大事\",\"year\":\"1939\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',12,1,NULL,'2026-10-21 11:53:47'),(115,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"大事记\",\"title\":\"2005年 新校区落成\",\"description\":\"占地180亩的新校区正式启用，办学条件实现跨越式提升。\",\"fileId\":null,\"tags\":\"新校区\",\"year\":\"2005\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-10-21 11:53:47'),(116,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"福建省一级达标中学\",\"description\":\"2006年通过福建省一级达标中学评估验收。\",\"fileId\":null,\"tags\":\"省级荣誉\",\"year\":\"2006\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',8,1,NULL,'2026-10-21 11:53:47'),(117,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"荣誉\",\"title\":\"全国校园足球特色学校\",\"description\":\"2018年获评全国青少年校园足球特色学校。\",\"fileId\":null,\"tags\":\"国家级\",\"year\":\"2018\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',9,1,NULL,'2026-10-21 11:53:47'),(118,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"张慧敏 特级教师\",\"description\":\"省级特级教师，全国优秀教师，从教32年，培养清华北大学生11人。\",\"fileId\":null,\"tags\":\"名师,特级\",\"year\":\"1968\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',6,1,NULL,'2026-10-21 11:53:47'),(119,1,'admin','资料库','新增资料','LibMaterialController.create','POST /api/lib/material','0:0:0:0:0:0:0:1','[{\"id\":null,\"category\":\"人物\",\"title\":\"李国强 杰出校友\",\"description\":\"1978届校友，中科院院士，材料科学领域著名专家。\",\"fileId\":null,\"tags\":\"校友,院士\",\"year\":\"1956\",\"source\":\"校史档案室\",\"sourceType\":null,\"status\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',7,1,NULL,'2026-10-21 11:53:47'),(120,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',71,1,NULL,'2026-10-21 11:54:00'),(121,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',81,1,NULL,'2026-10-21 11:54:17'),(122,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',274,1,NULL,'2026-10-21 11:56:15'),(123,1,'admin','征集管理','新增征集活动','ColCampaignController.create','POST /api/col/campaign','0:0:0:0:0:0:0:1','[{\"id\":null,\"title\":\"校史资料有奖征集\",\"content\":\"面向全校师生、离退休教师、海内外校友征集老照片、老证件、校史故事等珍贵资料。\",\"coverFileId\":null,\"startTime\":\"2026-01-01T00:00:00\",\"endTime\":\"2027-12-31T23:59:59\",\"status\":null,\"viewCount\":null,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',12,1,NULL,'2026-10-21 11:56:15'),(124,1,'admin','征集管理','征集活动状态切换','ColCampaignController.updateStatus','PUT /api/col/campaign/2/status','0:0:0:0:0:0:0:1','[2,{\"status\":\"PUBLISHED\"}]',14,1,NULL,'2026-10-21 11:56:15'),(125,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/5/audit','0:0:0:0:0:0:0:1','[5,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"退休教师林秀兰\"}]',23,1,NULL,'2026-10-21 11:56:16'),(126,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/4/audit','0:0:0:0:0:0:0:1','[4,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"1985届校友陈明远\"}]',19,1,NULL,'2026-10-21 11:56:16'),(127,1,'admin','征集管理','投稿审核','ColSubmissionController.audit','PUT /api/col/submission/3/audit','0:0:0:0:0:0:0:1','[3,{\"status\":\"APPROVED\",\"auditRemark\":\"珍贵史料，予以采用\",\"donorInfo\":\"王德发老师\"}]',20,1,NULL,'2026-10-21 11:56:16'),(128,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',266,1,NULL,'2026-10-21 12:13:39'),(129,1,'admin','数据备份','手动备份数据库','BackupController.run','POST /api/backup/run','0:0:0:0:0:0:0:1',NULL,621,1,NULL,'2026-10-21 12:13:39'),(130,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',258,1,NULL,'2026-10-21 12:15:15'),(131,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',291,1,NULL,'2026-10-21 12:16:29'),(132,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',83,0,'用户名或密码错误','2026-10-21 15:16:44'),(133,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',75,1,NULL,'2026-10-21 15:16:47'),(134,1,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',84,1,NULL,'2026-10-21 15:17:04'),(135,1,'admin','任务督办','新增任务','PmTaskController.create','POST /api/pm/task','0:0:0:0:0:0:0:1','[{\"id\":null,\"projectId\":1,\"sectionCode\":\"HISTORY\",\"taskName\":\"1\",\"assigneeId\":1,\"startDate\":\"2026-11-10\",\"endDate\":\"2026-11-25\",\"progress\":null,\"status\":null,\"acceptStandard\":\"rrr\",\"parentId\":null,\"sort\":1,\"createTime\":null,\"updateTime\":null,\"deleted\":null}]',11,1,NULL,'2026-10-21 15:23:36'),(136,1,'admin','任务督办','填写工作日志','PmWorkLogController.create','POST /api/pm/work-log','0:0:0:0:0:0:0:1','[{\"taskId\":4,\"content\":\"6\",\"problem\":\"6\",\"result\":\"6\",\"logDate\":\"2026-10-21\"}]',22,1,NULL,'2026-10-21 15:23:47'),(137,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',295,1,NULL,'2026-10-21 15:29:36'),(138,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',236,1,NULL,'2026-10-29 12:53:12'),(139,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',123,0,'用户名或密码错误','2026-11-19 13:57:26'),(140,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',93,1,NULL,'2026-11-19 13:57:46'),(141,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',132,1,NULL,'2026-11-22 11:37:22'),(142,1,'admin','认证','用户登出','AuthController.logout','POST /api/auth/logout','0:0:0:0:0:0:0:1',NULL,0,1,NULL,'2026-11-22 11:39:02'),(143,NULL,'admin','认证','用户登录','AuthController.login','POST /api/auth/login','0:0:0:0:0:0:0:1','[{\"username\":\"admin\",\"password\":\"******\"}]',74,1,NULL,'2026-11-22 11:39:13');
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='瑙掕壊琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'ADMIN','超级管理员','拥有系统全部权限',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(2,'AUDITOR','审核管理员','负责内容审核',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(3,'EDITOR','板块编辑员','负责板块内容编辑',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0),(4,'VIEWER','只读观察员','仅可查看',1,'2026-10-20 15:12:23','2026-10-20 15:12:23',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鐢ㄦ埛琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$fcqx6U5yohZkD0ZAZMZV4OZFd5MbzlQ9ccPhYnQAEQtzeFDp5XPFC','系统管理员',NULL,NULL,NULL,1,'2026-11-22 11:39:14','2026-10-20 15:12:23','2026-11-22 11:39:13',0);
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
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='鐢ㄦ埛瑙掕壊鍏宠仈琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1);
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
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='璁块棶缁熻琛�';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `visit_log`
--

LOCK TABLES `visit_log` WRITE;
/*!40000 ALTER TABLE `visit_log` DISABLE KEYS */;
INSERT INTO `visit_log` VALUES (1,'/',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 11:52:53'),(2,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 11:58:23'),(3,'/',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(4,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(5,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(6,'/honor',NULL,'0:0:0:0:0:0:0:1','Python-urllib/3.10','2026-10-21','2026-10-21 12:13:39'),(7,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:31'),(8,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:33'),(9,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:34'),(10,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:35'),(11,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:36'),(12,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:36'),(13,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:37'),(14,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:37'),(15,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:38'),(16,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:38'),(17,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:39'),(18,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:43'),(19,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:43'),(20,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(21,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(22,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:44'),(23,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(24,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(25,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:45'),(26,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:46'),(27,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:46'),(28,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:47'),(29,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/155.0.0.0 Safari/537.36 Edg/155.0.0.0','2026-10-21','2026-10-21 15:15:49'),(30,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 13:58:26'),(31,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:31'),(32,'/content/8','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:32'),(33,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:36'),(34,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 14:14:36'),(35,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0','2026-11-19','2026-11-19 17:19:16'),(36,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:37:53'),(37,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:23'),(38,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:23'),(39,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:24'),(40,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:24'),(41,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:25'),(42,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:25'),(43,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:26'),(44,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:38:27'),(45,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:25'),(46,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:26'),(47,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:27'),(48,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:29'),(49,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:32'),(50,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:33'),(51,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:35'),(52,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:36'),(53,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:38'),(54,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:38'),(55,'/honor','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:43'),(56,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:46'),(57,'/people','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:46'),(58,'/','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:48'),(59,'/section/HISTORY','HISTORY','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:49'),(60,'/section/MORAL','MORAL','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:50'),(61,'/section/TEACHER','TEACHER','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:39:50'),(62,'/section/CULTURE','CULTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:01'),(63,'/section/ACHIEVEMENT','ACHIEVEMENT','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:01'),(64,'/section/ALUMNI','ALUMNI','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:03'),(65,'/section/FUTURE','FUTURE','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:05'),(66,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 11:40:06'),(67,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 21:38:33'),(68,'/timeline','','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36 Edg/158.0.0.0','2026-11-22','2026-11-22 21:56:03');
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

-- Dump completed on 2026-11-23  3:20:00
