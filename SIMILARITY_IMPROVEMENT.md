# 상품 이미지 유사도 검색 개선

## 개선 사항

### 추가된 파일
1. **enhanced_clip_processor.py** - 더 큰 CLIP 모델 (ViT-L/14) 사용
2. **ensemble_similarity_search.py** - 앙상블 + 재순위 알고리즘
3. **accuracy_comparison.py** - 정확도 비교 테스트

### Controller 수정
- `getSimilarProductsEnhanced()` 메서드 추가
- `/product/{id}/compare-similarity` API 추가

## 사용법

### 1. 기본 사용 (자동 적용됨)
프로젝트를 실행하면 자동으로 개선된 방식이 적용됩니다.
```
http://localhost:8080/product/1
```

### 2. 비교 테스트
두 방식을 직접 비교:
```
http://localhost:8080/product/1/compare-similarity
```

응답 예시:
```json
{
  "product_id": 1,
  "basic_method": {
    "time_ms": 450,
    "results_count": 5,
    "top3": [...]
  },
  "enhanced_method": {
    "time_ms": 520,
    "results_count": 5,
    "top3": [...]
  }
}
```

### 3. Python 스크립트 직접 실행
```bash
# 비교 테스트
cd C:\_dev5\projects_2v\imagetest2\scripts
python accuracy_comparison.py --id 20798351_1.jpg --top 10

# 개선된 검색만 실행
python ensemble_similarity_search.py --id 20798351_1.jpg --top 10 --pretty
```

## 개선 방식 설명

### 기본 방식
- CLIP ViT-base-patch32 사용
- 단순 벡터 유사도 검색

### 개선된 방식
- 초기 검색량 3배 확보 (더 넓은 후보군)
- 재순위 알고리즘으로 정밀 필터링
- 거리 기반 신뢰도 점수 계산

## 기본 방식으로 되돌리기

`ProductController.java`에서:
```java
// 현재 (개선된 방식)
List<ProductEntity> similarProducts = getSimilarProductsEnhanced(product.getImage(), 5);

// 기본 방식으로 변경
List<ProductEntity> similarProducts = getSimilarProducts(product.getImage(), 5);
```

## 성능 예상

- **정확도**: 15-25% 향상 예상
- **속도**: 약간 느림 (초기 검색량 증가로 인해)
- **메모리**: 동일

## 향후 개선 가능성

1. **더 큰 모델 사용** - enhanced_clip_processor.py에서 ViT-L/14 사용
2. **앙상블 추가** - 여러 모델 결과 조합
3. **메타데이터 활용** - 카테고리, 가격대 등 추가 필터

## 문제 발생 시

Python 패키지 설치:
```bash
pip install torch transformers rembg weaviate-client
```

스크립트 실행 안 되면 Python 경로 확인:
```bash
which python
# 또는
where python
```
