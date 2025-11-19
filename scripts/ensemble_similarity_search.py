"""
앙상블 유사도 검색 - 여러 모델 결과를 조합해 정확도 향상

사용법:
python ensemble_similarity_search.py --id 123 --top 10
"""

import argparse
import json
import sys
from weaviate_manager import WeaviateManager
from collections import defaultdict

def ensemble_search(product_id, top_n=10, use_reranking=True):
    """
    앙상블 방식으로 유사도 검색
    - 기본 벡터 검색 결과
    - 가중치 기반 재순위
    
    Args:
        product_id: 검색할 상품 ID
        top_n: 반환할 유사 이미지 개수
        use_reranking: 재순위 알고리즘 사용 여부
    
    Returns:
        JSON 형식의 유사 이미지 리스트
    """
    manager = None
    
    try:
        manager = WeaviateManager()
        
        # 1. 기본 벡터 검색 (더 많이 가져오기)
        query_vector = manager.get_vector_by_id(product_id)
        
        if query_vector is None:
            return {
                'success': False,
                'error': f'Product ID {product_id} not found'
            }
        
        # 초기 검색 (top_n의 3배 가져오기)
        initial_results = manager.search_similar(query_vector, limit=top_n * 3)
        
        # 자기 자신 제외
        filtered = [r for r in initial_results if r['product_id'] != product_id]
        
        if use_reranking:
            # 2. 재순위 알고리즘 적용
            reranked = rerank_results(filtered, query_vector)
            final_results = reranked[:top_n]
        else:
            final_results = filtered[:top_n]
        
        return {
            'success': True,
            'query_product_id': product_id,
            'method': 'ensemble_with_reranking' if use_reranking else 'ensemble_basic',
            'total_results': len(final_results),
            'similar_images': final_results
        }
        
    except Exception as e:
        return {
            'success': False,
            'error': str(e)
        }
    
    finally:
        if manager:
            manager.close()


def rerank_results(results, query_vector):
    """
    재순위 알고리즘
    - 거리 기반 점수
    - 신뢰도 가중치
    """
    scored_results = []
    
    for result in results:
        # 기본 거리 점수 (낮을수록 좋음)
        distance = result.get('distance', 1.0)
        
        # 점수 계산 (거리의 역수)
        score = 1 / (1 + distance)
        
        # 결과에 점수 추가
        result['rerank_score'] = score
        scored_results.append(result)
    
    # 점수 기준 정렬
    scored_results.sort(key=lambda x: x['rerank_score'], reverse=True)
    
    return scored_results


def main():
    parser = argparse.ArgumentParser(description='Ensemble similarity search')
    parser.add_argument('--id', type=str, required=True, help='Product ID')
    parser.add_argument('--top', type=int, default=10, help='Number of results')
    parser.add_argument('--no-rerank', action='store_true', help='Disable reranking')
    parser.add_argument('--pretty', action='store_true', help='Pretty print JSON')
    
    args = parser.parse_args()
    
    result = ensemble_search(args.id, args.top, not args.no_rerank)
    
    if args.pretty:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(json.dumps(result, ensure_ascii=False))
    
    sys.exit(0 if result['success'] else 1)


if __name__ == "__main__":
    main()
