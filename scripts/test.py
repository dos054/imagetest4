from weaviate_manager import WeaviateManager

m = WeaviateManager()

product_id = "20798351_1.jpg"
vector = m.get_vector_by_id(product_id)

print(f"Type: {type(vector)}")
print(f"Length: {len(vector) if hasattr(vector, '__len__') else 'N/A'}")

if vector and len(vector) > 1:
    # 유사 검색
    results = m.search_similar(vector, limit=6)
    print(f"\nFound {len(results)} similar images:")
    for r in results:
        print(f"  {r['product_id']}: {r['similarity']:.4f}")
else:
    print("Vector problem!")

m.close()