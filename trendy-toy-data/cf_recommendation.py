import pandas as pd
import numpy as np
from sqlalchemy import create_engine, text
from sklearn.metrics.pairwise import cosine_similarity
import datetime

# 数据库连接配置 (请确保与之前一致)
DB_URL = "mysql+pymysql://root:123456@localhost:3306/trendy_toy_market?charset=utf8mb4"
engine = create_engine(DB_URL)

def train_item_cf_model():
    print("🚀 [1/4] 启动大数据推荐引擎：正在从 MySQL 抽取 60000 条真实行为流水...")
    
    # 1. 读取行为流水
    query = "SELECT user_id, item_id, behavior_type FROM log_user_behavior"
    df_logs = pd.read_sql(query, engine)
    print(f"  -> 成功加载日志: {len(df_logs)} 条。")
    
    if len(df_logs) == 0:
        print("❌ 行为日志为空，无法进行模型训练！")
        return

    print("🧠 [2/4] 正在构建高维用户-商品交互矩阵 (User-Item Matrix)...")
    # 🌟 特征工程：给不同行为赋予不同权重 (深度浏览=1分，收藏/高星评价=3分)
    df_logs['score'] = df_logs['behavior_type'].apply(lambda x: 3 if x == 2 else 1)
    
    # 🌟 矩阵降维与透视：行是商品(Item)，列是用户(User)，值是评分权重
    # 采用 pandas 的 pivot_table 生成稀疏矩阵
    item_user_matrix = df_logs.pivot_table(index='item_id', columns='user_id', values='score', fill_value=0)
    print(f"  -> 矩阵构建完毕！当前矩阵维度: {item_user_matrix.shape[0]} 个商品 x {item_user_matrix.shape[1]} 个活跃用户。")

    print("🌌 [3/4] 启动余弦相似度 (Cosine Similarity) 核心运算...")
    start_calc = datetime.datetime.now()
    
    # 🌟 核心算法：计算商品与商品之间的余弦相似度
    item_sim_matrix = cosine_similarity(item_user_matrix)
    
    # 将 NumPy 的二维数组转换回带有真实 item_id 索引的 DataFrame
    item_sim_df = pd.DataFrame(item_sim_matrix, index=item_user_matrix.index, columns=item_user_matrix.index)
    
    end_calc = datetime.datetime.now()
    print(f"  -> 矩阵运算完成！耗时: {(end_calc - start_calc).seconds} 秒。")

    print("💾 [4/4] 正在提取 Top-K 相似商品并回写 MySQL 知识图谱...")
    similarity_records = []
    
    # 遍历每一个商品，找出与它最相似的前 12 个商品（排除自己）
    for item_id in item_sim_df.index:
        # 获取该商品的相似度列，降序排列，取前 13 个（包含自己）
        top_similar = item_sim_df[item_id].sort_values(ascending=False).head(13)
        
        for sim_item_id, score in top_similar.items():
            if item_id != sim_item_id and score > 0: # 排除自己，且只存有相似度的
                similarity_records.append({
                    'item_id': item_id,
                    'similar_item_id': sim_item_id,
                    'score': round(float(score), 4),
                    'update_time': datetime.datetime.now()
                })

    df_result = pd.DataFrame(similarity_records)
    
    print(f"  -> 成功提取出 {len(df_result)} 条强关联推荐规则！正在执行物理入库...")
    
    # 自动建表/覆盖表，将运算结果打入 algo_item_similarity 表
    df_result.to_sql(name='algo_item_similarity', con=engine, if_exists='replace', index=False)
    
    # 为了后续查询极速响应，使用原生 SQL 为新表建立索引
    with engine.begin() as conn:
        try:
            conn.execute(text("ALTER TABLE algo_item_similarity ADD INDEX idx_item_id (item_id)"))
            conn.execute(text("ALTER TABLE algo_item_similarity ADD INDEX idx_score (score)"))
        except Exception as e:
            pass # 如果索引已存在则忽略
            
    print("🎉 🎉 🎉 全局协同过滤训练圆满成功！推荐知识库已部署完毕！")

if __name__ == "__main__":
    train_item_cf_model()