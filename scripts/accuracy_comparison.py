"""
정확도 비교 테스트 스크립트
기존 방식 vs 개선된 방식 비교

사용법:
python accuracy_comparison.py --id 123 --top 10
"""

import argparse
import json
import time
from similarity_search import search_similar_images
from ensemble_similarity_search import ensemble_search

def compare_methods(product_id, top_n=10):
    """
    여러 검색 방법 비교
    """
    results = {}
    
    print(f"\n=== 상품 ID {product_id} 유사도 검색 비교 ===\n")
    
    # 1. 기본 방식
    print("1. 기본 검색 방식...")
    start = time.time()
    basic_result = search_similar_images(product_id, top_n)
    basic_time = time.time() - start
    
    if basic_result['success']:
        print(f"   - 소요 시간: {basic_time:.2f}초")
        print(f"   - 결과 수: {len(basic_result['similar_images'])}")
        results['basic'] = {
            'time': basic_time,
            'count': len(basic_result['similar_images']),
            'results': basic_result['similar_images']
        }
    
    # 2. 앙상블 방식 (재순위 미사용)
    print("\n2. 앙상블 검색 (재순위 X)...")
    start = time.time()
    ensemble_basic = ensemble_search(product_id, top_n, use_reranking=False)
    ensemble_basic_time = time.time() - start
    
    if ensemble_basic['success']:
        print(f"   - 소요 시간: {ensemble_basic_time:.2f}초")
        print(f"   - 결과 수: {len(ensemble_basic['similar_images'])}")
        results['ensemble_basic'] = {
            'time': ensemble_basic_time,
            'count': len(ensemble_basic['similar_images']),
            'results': ensemble_basic['similar_images']
        }
    
    # 3. 앙상블 방식 (재순위 사용)
    print("\n3. 앙상블 검색 (재순위 O)...")
    start = time.time()
    ensemble_rerank = ensemble_search(product_id, top_n, use_reranking=True)
    ensemble_rerank_time = time.time() - start
    
    if ensemble_rerank['success']:
        print(f"   - 소요 시간: {ensemble_rerank_time:.2f}초")
        print(f"   - 결과 수: {len(ensemble_rerank['similar_images'])}")
        results['ensemble_rerank'] = {
            'time': ensemble_rerank_time,
            'count': len(ensemble_rerank['similar_images']),
            'results': ensemble_rerank['similar_images']
        }
    
    # 결과 비교
    print("\n=== 결과 비교 ===")
    print(f"기본 방식: {basic_time:.2f}초")
    print(f"앙상블(재순위X): {ensemble_basic_time:.2f}초")
    print(f"앙상블(재순위O): {ensemble_rerank_time:.2f}초")
    
    # 상위 3개 결과 미리보기
    if results.get('ensemble_rerank'):
        print("\n[앙상블+재순위] 상위 3개:")
        for i, item in enumerate(results['ensemble_rerank']['results'][:3], 1):
            score = item.get('rerank_score', 0)
            distance = item.get('distance', 0)
            print(f"  {i}. 상품ID: {item['product_id']}, "
                  f"재순위 점수: {score:.4f}, 거리: {distance:.4f}")
    
    return results


def main():
    parser = argparse.ArgumentParser(description='Compare similarity search methods')
    parser.add_argument('--id', type=str, required=True, help='Product ID')
    parser.add_argument('--top', type=int, default=10, help='Number of results')
    parser.add_argument('--save', type=str, help='Save results to JSON file')
    
    args = parser.parse_args()
    
    results = compare_methods(args.id, args.top)
    
    if args.save:
        with open(args.save, 'w', encoding='utf-8') as f:
            json.dump(results, f, indent=2, ensure_ascii=False)
        print(f"\n결과 저장됨: {args.save}")


if __name__ == "__main__":
    main()
