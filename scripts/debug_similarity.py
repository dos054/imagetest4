"""
유사도 디버깅 스크립트
실제로 어떤 값들이 나오는지 확인

사용법:
python debug_similarity.py --id 20798351_1.jpg
"""

import argparse
from weaviate_manager import WeaviateManager

def debug_similarity(product_id):
    manager = WeaviateManager()
    
    print(f"\n=== 상품 ID: {product_id} ===\n")
    
    # 1. 벡터 조회
    query_vector = manager.get_vector_by_id(product_id)
    
    if query_vector is None:
        print(f"❌ 벡터를 찾을 수 없습니다: {product_id}")
        manager.close()
        return
    
    print(f"✓ 벡터 조회 성공")
    print(f"  - 벡터 차원: {len(query_vector)}")
    print(f"  - 벡터 샘플 (처음 5개): {query_vector[:5]}")
    
    # 2. 유사도 검색
    print(f"\n=== 유사도 검색 결과 (상위 5개) ===\n")
    
    results = manager.search_similar(query_vector, limit=6)  # 자기 자신 포함
    
    for i, result in enumerate(results, 1):
        is_self = result['product_id'] == product_id
        marker = "👉 [자기 자신]" if is_self else ""
        
        print(f"{i}. {result['product_id']} {marker}")
        print(f"   - similarity: {result['similarity']:.4f}")
        print(f"   - distance: {result['distance']:.4f}")
        print(f"   - image_name: {result['image_name']}")
        print()
    
    manager.close()


def main():
    parser = argparse.ArgumentParser(description='Debug similarity search')
    parser.add_argument('--id', type=str, required=True, help='Product ID')
    args = parser.parse_args()
    
    debug_similarity(args.id)


if __name__ == "__main__":
    main()
