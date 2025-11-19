from weaviate_manager import WeaviateManager

m = WeaviateManager()

product_id = "20798351_1.jpg"
collection = m.client.collections.get("ProductImage")

# 원시 응답 확인
response = collection.query.fetch_objects(
    limit=1,
    include_vector=True
)

if response.objects:
    obj = response.objects[0]
    print(f"Properties: {obj.properties}")
    print(f"Vector type: {type(obj.vector)}")
    print(f"Vector keys: {obj.vector.keys() if isinstance(obj.vector, dict) else 'not dict'}")
    
m.close()
