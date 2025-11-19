"""
향상된 CLIP 이미지 처리 모듈
- 더 큰 CLIP 모델 사용 (ViT-L/14)
- 기존 clip_processor.py를 대체하지 않고 추가로 사용
"""

import torch
from PIL import Image
from transformers import CLIPProcessor, CLIPModel
from rembg import remove
import io

class EnhancedCLIPProcessor:
    def __init__(self, model_name="openai/clip-vit-large-patch14"):
        """더 강력한 CLIP 모델 초기화 (ViT-L/14)"""
        print(f"Loading Enhanced CLIP model: {model_name}...")
        self.device = "cuda" if torch.cuda.is_available() else "cpu"
        self.model = CLIPModel.from_pretrained(model_name).to(self.device)
        self.processor = CLIPProcessor.from_pretrained(model_name)
        self.model.eval()
        print(f"Enhanced model loaded on {self.device}")
    
    def remove_background(self, image_path):
        """rembg로 배경 제거"""
        try:
            with open(image_path, 'rb') as f:
                input_data = f.read()
            
            output_data = remove(input_data)
            image = Image.open(io.BytesIO(output_data)).convert('RGB')
            return image
        except Exception as e:
            print(f"Background removal failed for {image_path}: {e}")
            return Image.open(image_path).convert('RGB')
    
    def encode_image(self, image):
        """이미지를 CLIP 벡터로 변환 (더 큰 차원)"""
        inputs = self.processor(images=image, return_tensors="pt").to(self.device)
        
        with torch.no_grad():
            image_features = self.model.get_image_features(**inputs)
            # 정규화
            image_features = image_features / image_features.norm(dim=-1, keepdim=True)
        
        return image_features.cpu().numpy()[0].tolist()
    
    def process_image(self, image_path, remove_bg=True):
        """이미지 처리 전체 파이프라인"""
        try:
            if remove_bg:
                image = self.remove_background(image_path)
            else:
                image = Image.open(image_path).convert('RGB')
            
            vector = self.encode_image(image)
            
            return {
                'success': True,
                'vector': vector,
                'dimension': len(vector)
            }
        except Exception as e:
            return {
                'success': False,
                'error': str(e)
            }


if __name__ == "__main__":
    processor = EnhancedCLIPProcessor()
    test_image = "C:\\_dev5\\국책\\수동크롤링\\images\\test.jpg"
    result = processor.process_image(test_image)
    
    if result['success']:
        print(f"Enhanced Vector dimension: {result['dimension']}")
        print(f"First 5 values: {result['vector'][:5]}")
