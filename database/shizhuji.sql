DROP DATABASE IF EXISTS shizhuji;
CREATE DATABASE shizhuji DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE shizhuji;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
    avatar VARCHAR(500) DEFAULT '' COMMENT '头像',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: USER/ADMIN',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    points INT DEFAULT 0 COMMENT '积分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='用户表';

CREATE TABLE product_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(500) DEFAULT '' COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='商品分类表';

CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) DEFAULT 0 COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存',
    sales INT DEFAULT 0 COMMENT '销量',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    brand VARCHAR(100) DEFAULT '' COMMENT '品牌',
    origin VARCHAR(100) DEFAULT '' COMMENT '产地',
    material VARCHAR(100) DEFAULT '' COMMENT '材质',
    specification VARCHAR(200) DEFAULT '' COMMENT '规格',
    story TEXT COMMENT '产品故事',
    main_image VARCHAR(500) DEFAULT '' COMMENT '主图',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='商品表';

CREATE TABLE product_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片地址',
    sort_order INT DEFAULT 0 COMMENT '排序'
) COMMENT='商品图片表';

CREATE TABLE cart_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 1 COMMENT '数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中: 0-否 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='购物车表';

CREATE TABLE user_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver_name VARCHAR(50) NOT NULL COMMENT '收货人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(50) DEFAULT '' COMMENT '省',
    city VARCHAR(50) DEFAULT '' COMMENT '市',
    district VARCHAR(50) DEFAULT '' COMMENT '区',
    detail_address VARCHAR(200) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='用户地址表';

CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '商品总额',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    freight_amount DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    discount_amount DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待付款 1-待发货 2-待收货 3-已完成 4-已取消 5-退款中',
    pay_time DATETIME COMMENT '支付时间',
    ship_time DATETIME COMMENT '发货时间',
    receive_time DATETIME COMMENT '收货时间',
    receiver_name VARCHAR(50) DEFAULT '' COMMENT '收货人',
    receiver_phone VARCHAR(20) DEFAULT '' COMMENT '收货电话',
    receiver_address VARCHAR(500) DEFAULT '' COMMENT '收货地址',
    remark VARCHAR(500) DEFAULT '' COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='订单表';

CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) DEFAULT '' COMMENT '商品名称',
    product_image VARCHAR(500) DEFAULT '' COMMENT '商品图片',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计'
) COMMENT='订单明细表';

CREATE TABLE product_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    order_id BIGINT COMMENT '订单ID',
    rating INT DEFAULT 5 COMMENT '评分(1-5)',
    content TEXT COMMENT '评价内容',
    images VARCHAR(2000) DEFAULT '' COMMENT '评价图片(逗号分隔)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='商品评价表';

CREATE TABLE user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_product (user_id, product_id)
) COMMENT='用户收藏表';

CREATE TABLE banner (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) DEFAULT '' COMMENT '标题',
    image_url VARCHAR(500) NOT NULL COMMENT '图片地址',
    link_url VARCHAR(500) DEFAULT '' COMMENT '链接地址',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='轮播图表';

-- 测试数据
INSERT INTO sys_user (username, password, nickname, avatar, role, phone, status, points) VALUES
('admin', '123456', '系统管理员', '', 'ADMIN', '13800000000', 1, 0),
('zhangsan', '123456', '张三', '', 'USER', '13800000001', 1, 1280),
('lisi', '123456', '李四', '', 'USER', '13800000002', 1, 860),
('wangwu', '123456', '王五', '', 'USER', '13800000003', 1, 500),
('zhaoliu', '123456', '赵六', '', 'USER', '13800000004', 1, 320),
('sunqi', '123456', '孙七', '', 'USER', '13800000005', 1, 150),
('zhouba', '123456', '周八', '', 'USER', '13800000006', 1, 2100),
('wujiu', '123456', '吴九', '', 'USER', '13800000007', 1, 780),
('zhengshi', '123456', '郑十', '', 'USER', '13800000008', 1, 430),
('test1', '123456', '文玩爱好者', '', 'USER', '13800000009', 1, 1500);

INSERT INTO product_category (name, icon, sort_order, status) VALUES
('和田玉','',1,1),('紫砂','',2,1),('木质','',3,1),('禅意','',4,1),
('琥珀蜜蜡','',5,1),('翡翠','',6,1),('水晶','',7,1),('菩提','',8,1);

INSERT INTO product (category_id,name,description,price,original_price,stock,sales,status,brand,origin,material,specification,story,main_image) VALUES
(1,'羊脂白玉观音挂件','精选和田羊脂白玉，温润细腻',1280.00,1580.00,50,328,1,'玉缘阁','新疆和田','和田羊脂白玉','45*30*12mm','此件观音挂件选用新疆和田地区优质羊脂白玉',''),
(1,'和田玉籽料平安扣','天然和田玉籽料，皮色自然',2680.00,3200.00,30,156,1,'玉缘阁','新疆和田','和田玉籽料','直径35mm','平安扣寓意平安吉祥',''),
(1,'碧玉菠菜绿手镯','俄碧菠菜绿，色泽浓郁均匀',3580.00,4200.00,20,89,1,'翠韵堂','俄罗斯','碧玉','内径56-58mm','碧玉手镯色泽浓郁如菠菜绿',''),
(2,'紫砂佛珠手串18粒','宜兴原矿紫砂，高温烧制',368.00,480.00,100,567,1,'紫韵轩','江苏宜兴','原矿紫砂','珠径12mm 18粒','选用宜兴原矿紫砂泥料',''),
(2,'紫砂莲花手把件','纯手工捏制莲花造型',580.00,780.00,45,234,1,'紫韵轩','江苏宜兴','原矿紫砂','60*45*35mm','莲花象征高洁',''),
(3,'小叶紫檀佛珠手串','印度老料小叶紫檀',1680.00,2000.00,60,892,1,'檀韵坊','印度','小叶紫檀','珠径15mm 15粒','选用印度老料小叶紫檀',''),
(3,'崖柏陈化料手串','太行山崖柏陈化料',860.00,1200.00,35,445,1,'柏韵堂','山西太行','崖柏','珠径20mm 12粒','太行山崖柏陈化千年',''),
(3,'金丝楠木水波纹手串','四川金丝楠木水波纹',1280.00,1500.00,25,312,1,'楠韵斋','四川','金丝楠木','珠径18mm 13粒','金丝楠木自古为皇家御用',''),
(4,'星月菩提正月高密手串','海南元宝籽星月菩提',280.00,380.00,200,1563,1,'菩提缘','海南','星月菩提','8*10mm 108粒','星月菩提为佛教七宝之一',''),
(4,'沉香手串16mm','越南芽庄沉香',5800.00,6800.00,10,67,1,'香韵阁','越南芽庄','沉香','珠径16mm 14粒','沉香被誉为众香之首',''),
(5,'天然琥珀血珀手串','缅甸天然血珀',2380.00,2800.00,28,178,1,'珀韵轩','缅甸','天然血珀','珠径10mm 19粒','缅甸天然血珀',''),
(5,'蜜蜡鸡油黄圆珠手串','波罗的海蜜蜡',1880.00,2200.00,40,289,1,'珀韵轩','波罗的海','天然蜜蜡','珠径12mm 17粒','波罗的海蜜蜡',''),
(6,'冰糯种飘花翡翠手镯','缅甸A货翡翠',8800.00,12000.00,8,45,1,'翠韵堂','缅甸','天然翡翠','内径54-58mm','缅甸天然A货翡翠手镯',''),
(6,'满绿翡翠平安扣吊坠','冰种满绿翡翠',15800.00,18000.00,5,23,1,'翠韵堂','缅甸','天然翡翠','直径28mm','冰种满绿翡翠',''),
(7,'天然紫水晶手串','巴西天然紫水晶',380.00,520.00,80,678,1,'晶灵阁','巴西','天然紫水晶','珠径10mm 19粒','巴西天然紫水晶',''),
(7,'草莓晶招桃花手链','莫桑比克草莓晶',268.00,380.00,120,945,1,'晶灵阁','莫桑比克','天然草莓晶','珠径8mm 22粒','草莓晶被誉为爱情之石',''),
(8,'金刚菩提五瓣手串','尼泊尔大金刚菩提',580.00,780.00,55,723,1,'菩提缘','尼泊尔','金刚菩提','22-24mm 6粒','尼泊尔大金刚菩提',''),
(8,'凤眼菩提108颗佛珠','尼泊尔小凤眼菩提',480.00,680.00,70,534,1,'菩提缘','尼泊尔','凤眼菩提','13-14mm 108粒','凤眼菩提为藏传佛教圣物',''),
(1,'和田玉青花籽料山水牌','黑白分明的青花料',4680.00,5500.00,15,67,1,'玉缘阁','新疆和田','和田玉青花籽料','55*38*10mm','青花籽料黑白分明',''),
(3,'海南黄花梨手串','海南黄花梨老料',3880.00,4500.00,12,156,1,'檀韵坊','海南','海南黄花梨','珠径20mm 12粒','海南黄花梨为国家一级保护植物','');

INSERT INTO product_image (product_id,image_url,sort_order) VALUES
(1,'',1),(1,'',2),(2,'',1),(3,'',1),(4,'',1),(5,'',1),(6,'',1),(7,'',1),(8,'',1),(9,'',1),
(10,'',1),(11,'',1),(12,'',1),(13,'',1),(14,'',1),(15,'',1),(16,'',1),(17,'',1),(18,'',1),(19,'',1),(20,'',1);

INSERT INTO user_address (user_id,receiver_name,phone,province,city,district,detail_address,is_default) VALUES
(2,'张三','13800000001','北京市','北京市','朝阳区','建国路93号万达广场A座1201',1),
(2,'张三','13800000001','上海市','上海市','浦东新区','陆家嘴环路1000号恒生大厦',0),
(3,'李四','13800000002','广东省','深圳市','南山区','科技园南路18号',1),
(4,'王五','13800000003','浙江省','杭州市','西湖区','文三路90号东部软件园',1),
(5,'赵六','13800000004','江苏省','南京市','鼓楼区','中山路55号新华大厦',1),
(6,'孙七','13800000005','四川省','成都市','锦江区','红星路三段99号',1),
(7,'周八','13800000006','湖北省','武汉市','武昌区','中南路99号保利广场',1),
(8,'吴九','13800000007','河南省','郑州市','金水区','花园路39号国贸中心',1);

INSERT INTO orders (order_no,user_id,total_amount,pay_amount,freight_amount,discount_amount,status,pay_time,ship_time,receive_time,receiver_name,receiver_phone,receiver_address,remark,create_time) VALUES
('SZJ20260101001',2,1280.00,1280.00,0,0,3,'2026-01-01 10:30:00','2026-01-02 09:00:00','2026-01-05 14:00:00','张三','13800000001','北京市朝阳区建国路93号','','2026-01-01 10:00:00'),
('SZJ20260105002',2,2680.00,2680.00,0,0,3,'2026-01-05 14:20:00','2026-01-06 08:30:00','2026-01-09 16:00:00','张三','13800000001','北京市朝阳区建国路93号','请小心包装','2026-01-05 14:00:00'),
('SZJ20260110003',3,368.00,368.00,0,0,3,'2026-01-10 16:45:00','2026-01-11 09:00:00','2026-01-14 11:00:00','李四','13800000002','广东省深圳市南山区科技园','','2026-01-10 16:30:00'),
('SZJ20260115004',3,1680.00,1680.00,0,0,2,'2026-01-15 09:10:00','2026-01-16 10:00:00',NULL,'李四','13800000002','广东省深圳市南山区科技园','','2026-01-15 09:00:00'),
('SZJ20260120005',4,860.00,860.00,0,0,1,'2026-01-20 20:30:00',NULL,NULL,'王五','13800000003','浙江省杭州市西湖区文三路','','2026-01-20 20:00:00'),
('SZJ20260125006',5,5800.00,5800.00,0,0,0,NULL,NULL,NULL,'赵六','13800000004','江苏省南京市鼓楼区中山路','送礼用','2026-01-25 11:00:00'),
('SZJ20260130007',6,280.00,280.00,0,0,3,'2026-01-30 15:20:00','2026-01-31 09:00:00','2026-02-03 10:00:00','孙七','13800000005','四川省成都市锦江区红星路','','2026-01-30 15:00:00'),
('SZJ20260201008',7,3580.00,3580.00,0,0,3,'2026-02-01 19:40:00','2026-02-02 08:00:00','2026-02-06 15:00:00','周八','13800000006','湖北省武汉市武昌区中南路','','2026-02-01 19:30:00'),
('SZJ20260205009',2,580.00,580.00,0,0,3,'2026-02-05 10:15:00','2026-02-06 09:00:00','2026-02-09 12:00:00','张三','13800000001','北京市朝阳区建国路93号','','2026-02-05 10:00:00'),
('SZJ20260210010',8,1880.00,1880.00,0,0,4,NULL,NULL,NULL,'吴九','13800000007','河南省郑州市金水区花园路','','2026-02-10 08:30:00'),
('SZJ20260212011',3,2380.00,2380.00,0,0,3,'2026-02-12 13:00:00','2026-02-13 09:00:00','2026-02-16 17:00:00','李四','13800000002','广东省深圳市南山区科技园','','2026-02-12 12:45:00'),
('SZJ20260215012',4,480.00,480.00,0,0,1,'2026-02-15 17:30:00',NULL,NULL,'王五','13800000003','浙江省杭州市西湖区文三路','','2026-02-15 17:00:00'),
('SZJ20260218013',7,15800.00,15800.00,0,0,3,'2026-02-18 09:00:00','2026-02-18 14:00:00','2026-02-20 10:00:00','周八','13800000006','湖北省武汉市武昌区中南路','贵重物品请保价','2026-02-18 08:50:00'),
('SZJ20260220014',5,268.00,268.00,0,0,0,NULL,NULL,NULL,'赵六','13800000004','江苏省南京市鼓楼区中山路','','2026-02-20 22:00:00'),
('SZJ20260221015',6,3880.00,3880.00,0,0,2,'2026-02-21 08:10:00','2026-02-21 14:00:00',NULL,'孙七','13800000005','四川省成都市锦江区红星路','','2026-02-21 08:00:00');

INSERT INTO order_item (order_id,product_id,product_name,product_image,price,quantity,total_price) VALUES
(1,1,'羊脂白玉观音挂件','',1280.00,1,1280.00),(2,2,'和田玉籽料平安扣','',2680.00,1,2680.00),
(3,4,'紫砂佛珠手串18粒','',368.00,1,368.00),(4,6,'小叶紫檀佛珠手串','',1680.00,1,1680.00),
(5,7,'崖柏陈化料手串','',860.00,1,860.00),(6,10,'沉香手串16mm','',5800.00,1,5800.00),
(7,9,'星月菩提正月高密手串','',280.00,1,280.00),(8,3,'碧玉菠菜绿手镯','',3580.00,1,3580.00),
(9,5,'紫砂莲花手把件','',580.00,1,580.00),(10,12,'蜜蜡鸡油黄圆珠手串','',1880.00,1,1880.00),
(11,11,'天然琥珀血珀手串','',2380.00,1,2380.00),(12,18,'凤眼菩提108颗佛珠','',480.00,1,480.00),
(13,14,'满绿翡翠平安扣吊坠','',15800.00,1,15800.00),(14,16,'草莓晶招桃花手链','',268.00,1,268.00),
(15,20,'海南黄花梨手串','',3880.00,1,3880.00);

INSERT INTO product_review (user_id,product_id,order_id,rating,content,images,create_time) VALUES
(2,1,1,5,'玉质非常温润，雕工精细，非常满意！','','2026-01-06 10:00:00'),
(2,2,2,5,'籽料皮色自然，油性很好','','2026-01-10 15:00:00'),
(3,4,3,4,'紫砂手串很有质感，整体还不错','','2026-01-15 09:00:00'),
(6,9,7,5,'菩提子很正，性价比非常高','','2026-02-04 11:00:00'),
(7,3,8,5,'碧玉手镯颜色太美了','','2026-02-07 16:00:00'),
(2,5,9,4,'莲花造型很精致','','2026-02-10 14:00:00'),
(3,11,11,5,'血珀颜色好看，通透度高','','2026-02-17 10:00:00'),
(7,14,13,5,'翡翠品质超出预期','','2026-02-21 11:00:00');

INSERT INTO user_favorite (user_id,product_id,create_time) VALUES
(2,3,'2026-01-01 08:00:00'),(2,6,'2026-01-03 10:00:00'),(2,10,'2026-01-05 15:00:00'),
(3,1,'2026-01-08 09:00:00'),(3,8,'2026-01-10 14:00:00'),(4,2,'2026-01-12 11:00:00'),
(4,14,'2026-01-15 16:00:00'),(5,6,'2026-01-18 10:00:00'),(5,9,'2026-01-20 13:00:00'),
(6,7,'2026-01-22 09:00:00'),(7,1,'2026-01-25 14:00:00'),(7,10,'2026-01-28 11:00:00');

INSERT INTO cart_item (user_id,product_id,quantity,selected) VALUES
(2,8,1,1),(2,15,2,1),(3,7,1,1),(3,16,1,0),(4,9,1,1),(5,1,1,1),(5,4,2,1);

INSERT INTO banner (title,image_url,link_url,sort_order,status) VALUES
('传承文化 品味生活','','/store/product/1',1,1),
('和田玉专场','','/store/product?category=1',2,1),
('新品上市 小叶紫檀','','/store/product/6',3,1),
('菩提盛宴','','/store/product?category=4',4,1);
