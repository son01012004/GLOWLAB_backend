import pandas as pd
import uuid
import glob
import os

# ================= CẤU HÌNH =================
PRODUCT_FILE = 'product_info.csv'
REVIEW_FILES_PATTERN = 'reviews_*.csv' # Tự động tìm tất cả file review
OUTPUT_SQL = 'insert_full_sephora.sql'
# ============================================

def escape_sql(val):
    if pd.isna(val): return "NULL"
    val_str = str(val).replace("'", "''").replace("%", "%%")
    return f"'{val_str}'"

sql_statements = []
unique_ingredients = set()
csv_id_to_db_uuid = {} # Map: ID trong CSV -> UUID mới trong DB
product_ingredient_map = [] 

print("🚀 BẮT ĐẦU QUÁ TRÌNH IMPORT DỮ LIỆU SEPHORA...")

# ---------------------------------------------------------
# BƯỚC 1: TẠO USER ẢO (Để đứng tên các review)
# ---------------------------------------------------------
sephora_user_id = str(uuid.uuid4())
print(f"🤖 Tạo User ảo ID: {sephora_user_id}")
sql_statements.append(f"INSERT INTO users (id, email, password_hash, role, status, created_at) VALUES ('{sephora_user_id}', 'sephora_bot@glowlab.com', 'dummy_hash', 'USER', 'ACTIVE', NOW()) ON CONFLICT (email) DO NOTHING;")

# ---------------------------------------------------------
# BƯỚC 2: XỬ LÝ SẢN PHẨM (product_info.csv)
# ---------------------------------------------------------
if os.path.exists(PRODUCT_FILE):
    print(f"📦 Đang đọc {PRODUCT_FILE}...")
    df_prod = pd.read_csv(PRODUCT_FILE)
    
    for index, row in df_prod.iterrows():
        # Tạo UUID mới cho hệ thống
        new_uuid = str(uuid.uuid4())
        
        # Lấy ID cũ từ CSV để lát nữa khớp với Review
        old_csv_id = row.get('product_id') # Cột này có trong mô tả dataset của bạn
        if pd.notna(old_csv_id):
            csv_id_to_db_uuid[str(old_csv_id)] = new_uuid

        # Mapping thông tin
        name = row.get('product_name', 'No Name')
        brand = row.get('brand_name', 'No Brand')
        
        # Xử lý giá (USD -> VND)
        try:
            price = float(str(row.get('price_usd', 0)).replace('$','').strip()) * 25000
        except:
            price = 0
            
        desc = str(row.get('description', ''))[:1000] # Cắt bớt nếu quá dài
        img = row.get('image_url', '')
        
        # Câu lệnh SQL
        sql = f"INSERT INTO products (id, name, brand, price, description, image_url, rating_avg) VALUES ('{new_uuid}', {escape_sql(name)}, {escape_sql(brand)}, {price}, {escape_sql(desc)}, {escape_sql(img)}, 0);"
        sql_statements.append(sql)

        # Xử lý thành phần
        ing_str = row.get('ingredients', '')
        if pd.notna(ing_str):
            parts = [x.strip() for x in str(ing_str).split(',')]
            for p in parts:
                if 2 < len(p) < 200:
                    unique_ingredients.add(p)
                    product_ingredient_map.append((new_uuid, p))
else:
    print(f"❌ KHÔNG TÌM THẤY FILE {PRODUCT_FILE}")

# ---------------------------------------------------------
# BƯỚC 3: XỬ LÝ TỪ ĐIỂN THÀNH PHẦN
# ---------------------------------------------------------
print(f"🧪 Tìm thấy {len(unique_ingredients)} thành phần. Đang tạo từ điển...")
ing_name_to_id = {}
for ing_name in unique_ingredients:
    ing_id = str(uuid.uuid4())
    ing_name_to_id[ing_name] = ing_id
    sql = f"INSERT INTO ingredient_dictionary (id, name, function_tag, risk_level) VALUES ('{ing_id}', {escape_sql(ing_name)}, 'Unknown', 'Safe') ON CONFLICT (name) DO NOTHING;"
    sql_statements.append(sql)

# Liên kết SP - TP
for p_id, ing_name in product_ingredient_map:
    if ing_name in ing_name_to_id:
        ing_id = ing_name_to_id[ing_name]
        sql_statements.append(f"INSERT INTO product_ingredients (product_id, ingredient_id) VALUES ('{p_id}', '{ing_id}') ON CONFLICT DO NOTHING;")

# ---------------------------------------------------------
# BƯỚC 4: XỬ LÝ REVIEWS (Quét toàn bộ file reviews_*.csv)
# ---------------------------------------------------------
review_files = glob.glob(REVIEW_FILES_PATTERN)
print(f"⭐ Tìm thấy {len(review_files)} file reviews. Đang xử lý...")

count_rev = 0
for r_file in review_files:
    print(f"   -> Đang đọc {r_file}...")
    try:
        df_rev = pd.read_csv(r_file)
        
        for index, row in df_rev.iterrows():
            # Tìm sản phẩm tương ứng
            prod_csv_id = str(row.get('product_id'))
            
            if prod_csv_id in csv_id_to_db_uuid:
                real_uuid = csv_id_to_db_uuid[prod_csv_id]
                rev_id = str(uuid.uuid4())
                rating = row.get('rating', 5)
                
                # Gộp thông tin User vào nội dung comment
                raw_text = row.get('review_text', '')
                skin = row.get('skin_type', '')
                eye = row.get('eye_color', '')
                
                comment = str(raw_text)
                if pd.notna(skin): comment += f"\n(Da: {skin}"
                if pd.notna(eye): comment += f", Mắt: {eye})"
                
                comment = comment[:1900] # Giới hạn độ dài

                sql = f"INSERT INTO reviews (id, user_id, product_id, rating, comment, created_at) VALUES ('{rev_id}', '{sephora_user_id}', '{real_uuid}', {rating}, {escape_sql(comment)}, NOW());"
                sql_statements.append(sql)
                count_rev += 1
    except Exception as e:
        print(f"⚠️ Lỗi file {r_file}: {e}")

# ---------------------------------------------------------
# BƯỚC 5: GHI FILE
# ---------------------------------------------------------
print(f"💾 Đang ghi {len(sql_statements)} câu lệnh ra {OUTPUT_SQL}...")
with open(OUTPUT_SQL, 'w', encoding='utf-8') as f:
    f.write('\n'.join(sql_statements))

print(f"🎉 HOÀN TẤT! Đã xử lý {count_rev} reviews.")