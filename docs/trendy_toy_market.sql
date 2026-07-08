create table algo_item_similarity
(
    item_id         bigint   null,
    similar_item_id bigint   null,
    score           double   null,
    update_time     datetime null
);

create index idx_item_id
    on algo_item_similarity (item_id);

create index idx_score
    on algo_item_similarity (score);

create table biz_cart
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null comment '买家ID',
    item_id     bigint                             not null comment '商品ID',
    quantity    int      default 1                 not null comment '购买数量',
    create_time datetime default CURRENT_TIMESTAMP null
)
    comment '购物车表' charset = utf8mb4;

create table biz_order
(
    id           bigint auto_increment
        primary key,
    order_no     varchar(64)                        not null comment '订单流水号(如: ORD20240501xxx)',
    user_id      bigint                             not null comment '买家ID',
    total_amount decimal(10, 2)                     not null comment '订单总金额',
    status       int      default 0                 not null comment '状态: 0待付款, 1已付款, 2已发货, 3已完成',
    create_time  datetime default CURRENT_TIMESTAMP null,
    pay_time     datetime                           null comment '支付时间',
    constraint uk_order_no
        unique (order_no)
)
    comment '订单主表' charset = utf8mb4;

create table biz_order_item
(
    id         bigint auto_increment
        primary key,
    order_id   bigint         not null comment '归属订单ID',
    item_id    bigint         not null comment '商品ID',
    item_name  varchar(255)   not null comment '商品名称(快照)',
    item_price decimal(10, 2) not null comment '购买时的单价(快照)',
    quantity   int            not null comment '购买数量',
    item_image varchar(500)   null comment '商品图片'
)
    comment '订单商品明细表' charset = utf8mb4;

create table biz_toy_comment
(
    id           bigint auto_increment
        primary key,
    item_id      bigint   not null comment '关联商品ID',
    user_id      bigint   not null comment '关联用户ID',
    rating       int      null comment '星级评分(1-5)',
    review_text  text     null comment '真实英文长文本评论',
    comment_time datetime null comment '评论时间'
)
    comment '真实买家评价表' charset = utf8mb4;

create index idx_item_id
    on biz_toy_comment (item_id);

create table biz_toy_item
(
    id            bigint auto_increment comment '商品ID'
        primary key,
    name          varchar(100)                       not null comment '商品名称',
    ip_series     varchar(50)                        not null comment 'IP系列(如Labubu, 泡泡玛特, 高达)',
    issue_price   decimal(10, 2)                     not null comment '官方发售价',
    current_price decimal(10, 2)                     not null comment '当前二手挂牌价',
    status        tinyint  default 1                 null comment '状态(1:在售, 0:已售出)',
    create_time   datetime default CURRENT_TIMESTAMP null comment '上架时间',
    image_url     varchar(1000)                      null comment '亚马逊高清主图',
    description   text                               null comment '商品详细图文描述'
)
    comment '潮玩商品表' charset = utf8mb4;

create index idx_ip_series
    on biz_toy_item (ip_series);

create table data_recommend_list
(
    id                bigint auto_increment comment '主键'
        primary key,
    user_id           bigint                             not null comment '用户ID',
    recommend_item_id bigint                             not null comment '推荐商品ID',
    match_score       decimal(5, 4)                      not null comment '算法匹配度得分',
    reason            varchar(100)                       null comment '推荐理由',
    create_time       datetime default CURRENT_TIMESTAMP null comment '生成时间'
)
    comment '个性化推荐列表' charset = utf8mb4;

create index idx_user_score
    on data_recommend_list (user_id, match_score);

create table data_user_profile
(
    user_id           bigint                             not null comment '用户ID'
        primary key,
    prefer_ip         varchar(50)                        null comment '最偏好IP系列',
    price_sensitivity decimal(3, 2)                      null comment '价格敏感度得分(0.00-1.00)',
    update_time       datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '画像最后更新时间'
)
    comment '用户画像分析结果表' charset = utf8mb4;

create table log_user_behavior
(
    id            bigint auto_increment comment '日志ID'
        primary key,
    user_id       bigint                             not null comment '用户ID',
    item_id       bigint                             not null comment '商品ID',
    behavior_type tinyint                            not null comment '行为类型(1:浏览, 2:收藏, 3:出价, 4:购买)',
    duration      int      default 0                 null comment '停留时长(秒)',
    create_time   datetime default CURRENT_TIMESTAMP null comment '行为发生时间'
)
    comment '用户行为日志表' charset = utf8mb4;

create index idx_user_behavior
    on log_user_behavior (user_id, behavior_type);

create table sys_user
(
    id            bigint auto_increment comment '主键ID'
        primary key,
    username      varchar(50)                           not null comment '用户名',
    password      varchar(100)                          not null comment '加密密码',
    budget_level  int         default 1                 null comment '消费层级评估(1-低, 2-中, 3-高)',
    register_time datetime    default CURRENT_TIMESTAMP null comment '注册时间',
    role          varchar(20) default 'USER'            null comment '用户角色(USER/ADMIN)',
    create_time   datetime                              null comment '注册时间'
)
    comment '系统用户表' charset = utf8mb4;

create table user_favorite
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null comment '用户ID',
    item_id     bigint                             not null comment '商品ID',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint uk_user_item
        unique (user_id, item_id)
)
    comment '用户收藏表' charset = utf8mb4;

