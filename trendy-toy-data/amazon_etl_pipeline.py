import json
import pandas as pd
from sqlalchemy import create_engine, text
import datetime
import time

# ==========================================
# 1. 核心配置区
# ==========================================
META_FILE = 'meta_Toys_and_Games.jsonl'
BEHAVIOR_FILE = 'Toys_and_Games.jsonl'
DB_URL = "mysql+pymysql://root:123456@localhost:3306/trendy_toy_market?charset=utf8mb4"
engine = create_engine(DB_URL)

# 全局内存映射字典
item_mapping = {}
user_mapping = {}

# ==========================================
# 2. 清洗维度表：商品元数据 (带大图与长文本简介)
# ==========================================
def etl_dimension_toys(file_path, max_items=15000):
    print("🧹 [1/3] 启动维度表 ETL：正在清洗亚马逊原始商品元数据...")
    
    with engine.begin() as conn:
        conn.execute(text("TRUNCATE TABLE biz_toy_item"))

    cleaned_toys = []
    mysql_item_id = 1
    
    with open(file_path, 'r', encoding='utf-8') as f:
        for line in f:
            if mysql_item_id > max_items:
                break
            try:
                record = json.loads(line)
                asin = record.get('parent_asin') or record.get('asin')
                title = record.get('title')
                price_val = record.get('price')
                
                if not asin or not title:
                    continue

                # 1. 提取大图
                image_url = ""
                images = record.get('images', [])
                if isinstance(images, list) and len(images) > 0:
                    image_url = images[0].get('large') or images[0].get('hi_res') or ''
                elif record.get('imUrl'):
                    image_url = record.get('imUrl')

                # 2. 提取长文本简介防爆
                description = ""
                desc_list = record.get('description', [])
                if isinstance(desc_list, list) and len(desc_list) > 0:
                    description = desc_list[0]
                if not description:
                    bp_list = record.get('feature', []) or record.get('bullet_point', [])
                    description = " | ".join(bp_list) if isinstance(bp_list, list) else ""
                
                description = description[:1500] + '...' if len(description) > 1500 else description

                # 3. 价格模拟
                try:
                    current_price = float(price_val)
                except:
                    current_price = round(10 + (mysql_item_id % 40) + (mysql_item_id % 100) / 100.0, 2)
                issue_price = round(current_price * 1.5, 2)

                # 4. 🌟 亚马逊真实品类智能映射
                categories_str = str(record.get('categories', [])).lower()
                title_lower = title.lower()
                
                # 优先保留强 IP (为了吸睛)
                if 'lego' in categories_str or 'lego' in title_lower:
                    ip_series = '🧱 乐高积木'
                elif 'gundam' in categories_str or 'bandai' in title_lower:
                    ip_series = '🤖 万代高达'
                elif 'marvel' in categories_str or 'marvel' in title_lower:
                    ip_series = '🦸 漫威英雄'
                elif 'barbie' in categories_str or 'barbie' in title_lower:
                    ip_series = '👗 芭比娃娃'
                # 还原真实的商品大类
                elif 'action figure' in categories_str:
                    ip_series = '🤺 动漫手办/可动人偶'
                elif 'puzzle' in categories_str:
                    ip_series = '🧩 益智拼图'
                elif 'board game' in categories_str or 'card game' in categories_str:
                    ip_series = '🃏 桌游与卡牌'
                elif 'plush' in categories_str:
                    ip_series = '🧸 潮玩毛绒'
                elif 'vehicle' in categories_str or 'car' in title_lower:
                    ip_series = '🏎️ 仿真车模'
                elif 'building' in categories_str:
                    ip_series = '🏰 建筑拼搭'
                else:
                    ip_series = '🎁 国际潮玩盲盒' # 真正的长尾商品

                item_mapping[asin] = mysql_item_id

                cleaned_toys.append({
                    'id': mysql_item_id,
                    'name': title[:90] + '...' if len(title) > 90 else title, 
                    'ip_series': ip_series,
                    'issue_price': issue_price,
                    'current_price': current_price,
                    'image_url': image_url,
                    'description': description,
                    'status': 1,
                    'create_time': datetime.datetime.now()
                })
                mysql_item_id += 1
            except Exception as e:
                continue
                
    print(f"  -> 提纯完毕！洗出优质潮玩物料: {len(cleaned_toys)} 条")
    print("  -> 正在执行 MySQL 批量高速载入...")
    df_toys = pd.DataFrame(cleaned_toys)
    df_toys.to_sql(name='biz_toy_item', con=engine, if_exists='append', index=False)
    print("  -> ✅ 商品维度表物理入库成功！")

# ==========================================
# 3. 清洗事实表：用户行为与真实长文本评论 (终极容错版)
# ==========================================
def etl_fact_behaviors(file_path, max_logs=60000):
    print("\n🧹 [2/3] 启动事实表 ETL：正在流式提纯几百万条用户交互行为...")
    
    with engine.begin() as conn:
        conn.execute(text("TRUNCATE TABLE log_user_behavior"))
        conn.execute(text("TRUNCATE TABLE biz_toy_comment"))
        
    cleaned_logs = []
    cleaned_comments = [] 
    
    mysql_user_id_counter = 1000
    valid_log_count = 0
    
    with open(file_path, 'r', encoding='utf-8') as f:
        for line in f:
            if valid_log_count >= max_logs:
                break
            try:
                record = json.loads(line)
                
                # 🌟 终极容错：兼容所有版本的亚马逊数据集键名
                asin = record.get('asin') or record.get('parent_asin')
                reviewer_id = record.get('reviewerID') or record.get('user_id')
                rating = record.get('overall') or record.get('rating') or 3.0
                review_text = record.get('reviewText') or record.get('text') or record.get('review_text') or ''
                
                if asin in item_mapping and reviewer_id:
                    mysql_item_id = item_mapping[asin]
                    
                    if reviewer_id not in user_mapping:
                        user_mapping[reviewer_id] = mysql_user_id_counter
                        mysql_user_id_counter += 1
                    
                    mysql_user_id = user_mapping[reviewer_id]
                    try:
                        behavior_type = 2 if float(rating) >= 4.0 else 1
                    except:
                        behavior_type = 1
                    
                    # 🌟 终极时间容错：管你是秒、毫秒还是字符串，统统拿下！
                    try:
                        raw_ts = record.get('unixReviewTime') or record.get('timestamp')
                        if raw_ts:
                            if float(raw_ts) > 1e11: # 如果位数太长，说明是毫秒，除以1000
                                action_date = datetime.datetime.fromtimestamp(float(raw_ts) / 1000.0)
                            else:
                                action_date = datetime.datetime.fromtimestamp(float(raw_ts))
                        else:
                            action_date = datetime.datetime.now()
                    except:
                        action_date = datetime.datetime.now()

                    cleaned_logs.append({
                        'user_id': mysql_user_id,
                        'item_id': mysql_item_id,
                        'behavior_type': behavior_type,
                        'create_time': action_date
                    })

                    # 提取有效长文本评论
                    if review_text and len(review_text.strip()) > 5:
                        cleaned_comments.append({
                            'item_id': mysql_item_id,
                            'user_id': mysql_user_id,
                            'rating': int(float(rating)),
                            'review_text': review_text[:1000], 
                            'comment_time': action_date
                        })
                        
                    valid_log_count += 1
            except Exception as e:
                continue

    print(f"  -> 日志提纯完毕！捕获行为流水: {len(cleaned_logs)} 条")
    print(f"  -> 🌟 额外捕获高质量长文本评论: {len(cleaned_comments)} 条")
    print("  -> 正在执行 MySQL 事实表载入...")
    
    df_logs = pd.DataFrame(cleaned_logs)
    df_logs.to_sql(name='log_user_behavior', con=engine, if_exists='append', index=False)
    
    if cleaned_comments:
        df_comments = pd.DataFrame(cleaned_comments)
        df_comments.to_sql(name='biz_toy_comment', con=engine, if_exists='append', index=False)
        
    print("  -> ✅ 事实流水表与评论表双双入库成功！")

# ==========================================
# 4. 同步系统表：注册活跃买家
# ==========================================
def sync_users():
    print("\n👥 [3/3] 正在将行为流中的活跃买家同步注册到系统用户表...")
    with engine.begin() as conn:
        conn.execute(text("TRUNCATE TABLE sys_user"))
        
    users_data = []
    for amazon_id, my_id in user_mapping.items():
        users_data.append({
            'id': my_id,
            'username': f'User_{my_id}',
            'password': '123',
            'role': 'USER',
            'create_time': datetime.datetime.now()
        })
        
    df_users = pd.DataFrame(users_data)
    df_users.to_sql(name='sys_user', con=engine, if_exists='append', index=False)
    print(f"  -> ✅ 成功建立 {len(users_data)} 个买家账户！")

if __name__ == '__main__':
    start_time = time.time()
    etl_dimension_toys(META_FILE, max_items=15000)
    etl_fact_behaviors(BEHAVIOR_FILE, max_logs=60000)
    sync_users()
    end_time = time.time()
    print(f"\n🎉 🎉 🎉 大数据 ETL 增强二期工程圆满成功！总耗时: {int(end_time - start_time)} 秒。")