import pandas as pd
import os
import glob

# 현재 스크립트 위치의 폴더에서 CSV 파일 찾기
current_dir = os.path.dirname(os.path.abspath(__file__))
csv_files = glob.glob(os.path.join(current_dir, '*.csv'))

if not csv_files:
    print("CSV 파일을 찾을 수 없습니다!")
    exit()

print(f"발견된 CSV 파일: {len(csv_files)}개")
for i, file in enumerate(csv_files, 1):
    print(f"{i}. {os.path.basename(file)}")

# 첫 번째 CSV 파일 사용 (또는 선택)
csv_file_path = csv_files[0]
print(f"\n처리할 파일: {os.path.basename(csv_file_path)}")

# CSV 파일 읽기
df = pd.read_csv(csv_file_path, encoding='utf-8-sig')

print(f"원본 데이터 로드 완료: {len(df)}개 행")
print(f"컬럼 목록: {df.columns.tolist()}")

# 이미지 컬럼명 확인
image_column = None
for col in df.columns:
    if 'image' in col.lower():
        image_column = col
        break

if image_column is None:
    print("이미지 컬럼을 찾을 수 없습니다!")
    exit()

print(f"\n이미지 컬럼 발견: '{image_column}'")
print(f"첫 번째 이미지 URL 예시: {df[image_column].iloc[0]}")

# URL에서 파일명만 추출하는 함수
def extract_filename(url):
    if pd.isna(url) or url == '':
        return ''
    
    try:
        # URL에서 파일명 부분만 추출
        # 예: https://img.danawa.com/prod_img/500000/387/834/img/20834387_1.jpg?shrink=330:*&_v=20250415142027
        # -> 20834387_1.jpg
        
        # ? 파라미터 제거
        url_without_params = url.split('?')[0]
        
        # 마지막 / 이후의 파일명 추출
        filename = url_without_params.split('/')[-1]
        
        return filename
    except Exception as e:
        print(f"URL 변환 실패: {url}, 에러: {e}")
        return url

# 이미지 URL을 파일명으로 변환
print("\nURL 변환 중...")
df[image_column] = df[image_column].apply(extract_filename)

# 변환 결과 확인
print(f"\n변환 완료!")
print(f"첫 번째 변환된 이미지: {df[image_column].iloc[0]}")
print(f"\n변환된 이미지 5개 샘플:")
print(df[image_column].head())

# 새 파일로 저장
output_path = csv_file_path.replace('.csv', '_converted.csv')
df.to_csv(output_path, index=False, encoding='utf-8-sig')

print(f"\n변환된 파일 저장 완료: {output_path}")
print(f"총 {len(df)}개 행 처리 완료")
