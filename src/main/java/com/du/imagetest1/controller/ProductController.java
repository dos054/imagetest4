package com.du.imagetest1.controller;

import com.du.imagetest1.entity.ProductEntity;
import com.du.imagetest1.service.ProductService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Python 스크립트 경로
    private static final String PYTHON_SCRIPT_PATH = "C:\\_dev5\\projects_2v\\imagetest2\\scripts\\similarity_search.py";
    private static final String ENHANCED_SCRIPT_PATH = "C:\\_dev5\\projects_2v\\imagetest2\\scripts\\ensemble_similarity_search.py";

    // 메인 화면 - 상품 ID 목록
    @GetMapping("/")
    public String productList(Model model) {
        List<ProductEntity> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "index";
    }
    
    // 가격 히스토그램 페이지
    @GetMapping("/graph")
    public String priceGraph(Model model) {
        List<Object[]> minRangeData = productService.getPriceMinRangeCount();
        List<Object[]> maxRangeData = productService.getPriceMaxRangeCount();
        
        List<String> minLabels = new ArrayList<>();
        List<Long> minCounts = new ArrayList<>();
        
        for (Object[] row : minRangeData) {
            minLabels.add((String) row[0]);
            minCounts.add(((Number) row[1]).longValue());
        }
        
        List<String> maxLabels = new ArrayList<>();
        List<Long> maxCounts = new ArrayList<>();
        
        for (Object[] row : maxRangeData) {
            maxLabels.add((String) row[0]);
            maxCounts.add(((Number) row[1]).longValue());
        }
        
        model.addAttribute("minLabels", minLabels);
        model.addAttribute("minCounts", minCounts);
        model.addAttribute("maxLabels", maxLabels);
        model.addAttribute("maxCounts", maxCounts);
        
        return "graph";
    }

    // 상품 상세 화면
    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        ProductEntity product = productService.getProductById(id);
        model.addAttribute("product", product);
        
        // 1개월 가격 min/max 계산
        try {
            JsonNode priceJson = objectMapper.readTree(product.getPriceBalance());
            JsonNode oneMonthData = priceJson.get("1");
            
            if (oneMonthData != null && oneMonthData.isArray()) {
                int minPrice = Integer.MAX_VALUE;
                int maxPrice = Integer.MIN_VALUE;
                
                for (JsonNode item : oneMonthData) {
                    int price = item.get("price").asInt();
                    minPrice = Math.min(minPrice, price);
                    maxPrice = Math.max(maxPrice, price);
                }
                
                model.addAttribute("monthMinPrice", minPrice);
                model.addAttribute("monthMaxPrice", maxPrice);
            }
        } catch (Exception e) {
            System.err.println("Error parsing price balance: " + e.getMessage());
        }
        
        // 유사 상품 검색 (개선된 방식 사용)
        List<ProductEntity> similarProducts = getSimilarProductsEnhanced(product.getImage(), 5);
        // 기본 방식을 사용하려면: getSimilarProducts(product.getImage(), 5);
        model.addAttribute("similarProducts", similarProducts);
        
        return "detail";
    }
    
    /**
     * 개선된 Python 스크립트 호출하여 유사 이미지 검색 (앙상블 + 재순위)
     */
    private List<ProductEntity> getSimilarProductsEnhanced(String imageFileName, int topN) {
        List<ProductEntity> similarProducts = new ArrayList<>();
        
        try {
            // 개선된 Python 스크립트 실행
            ProcessBuilder processBuilder = new ProcessBuilder(
                "python",
                ENHANCED_SCRIPT_PATH,
                "--id", imageFileName,
                "--top", String.valueOf(topN)
            );
            
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            
            // 출력 읽기
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                String jsonOutput = output.toString();
                int jsonStart = jsonOutput.indexOf('{');
                if (jsonStart == -1) {
                    jsonStart = jsonOutput.indexOf('[');
                }
                
                if (jsonStart >= 0) {
                    jsonOutput = jsonOutput.substring(jsonStart);
                    JsonNode jsonNode = objectMapper.readTree(jsonOutput);
                
                    if (jsonNode.get("success").asBoolean()) {
                        JsonNode similarImages = jsonNode.get("similar_images");
                        
                        for (JsonNode item : similarImages) {
                            String productId = item.get("product_id").asText();
                            // rerank_score가 있으면 사용, 없으면 similarity 사용
                            double similarity = item.has("rerank_score") 
                                ? item.get("rerank_score").asDouble() 
                                : item.get("similarity").asDouble();
                            
                            String pcodeStr = productId.split("_")[0].replace(".jpg", "").trim();
                            
                            try {
                                ProductEntity similarProduct = productService.getProductByPcode(pcodeStr);
                                
                                if (similarProduct != null) {
                                    similarProduct.setSimilarity(similarity);
                                    similarProducts.add(similarProduct);
                                    System.out.println("✓ [Enhanced] Found product: " + similarProduct.getProductName() + " (score: " + similarity + ")");
                                }
                            } catch (Exception e) {
                                System.err.println("✗ Product not found for pcode: [" + pcodeStr + "]");
                            }
                        }
                    }
                } else {
                    System.err.println("No valid JSON found in output: " + output.toString());
                }
            } else {
                System.err.println("Enhanced script failed with exit code: " + exitCode);
                System.err.println("Output: " + output.toString());
            }
            
        } catch (Exception e) {
            System.err.println("Error calling enhanced Python script: " + e.getMessage());
            e.printStackTrace();
        }
        
        return similarProducts;
    }
    
    /**
     * Python 스크립트 호출하여 유사 이미지 검색
     */
    private List<ProductEntity> getSimilarProducts(String imageFileName, int topN) {
        List<ProductEntity> similarProducts = new ArrayList<>();
        
        try {
            // Python 스크립트 실행
            ProcessBuilder processBuilder = new ProcessBuilder(
                "python",
                PYTHON_SCRIPT_PATH,
                "--id", imageFileName,
                "--top", String.valueOf(topN)
            );
            
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            
            // 출력 읽기
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                // 출력에서 JSON만 추출 (마지막 줄이 JSON)
                String jsonOutput = output.toString();
                
                // JSON 시작 찾기 ('{' 또는 '[')
                int jsonStart = jsonOutput.indexOf('{');
                if (jsonStart == -1) {
                    jsonStart = jsonOutput.indexOf('[');
                }
                
                if (jsonStart >= 0) {
                    jsonOutput = jsonOutput.substring(jsonStart);
                    
                    // JSON 파싱
                    JsonNode jsonNode = objectMapper.readTree(jsonOutput);
                
                if (jsonNode.get("success").asBoolean()) {
                    JsonNode similarImages = jsonNode.get("similar_images");
                    
                    for (JsonNode item : similarImages) {
                        String productId = item.get("product_id").asText();
                        double similarity = item.get("similarity").asDouble();
                        
                        // 파일명에서 pcode 추출 (예: 20798351_1.jpg -> 20798351)
                        String pcodeStr = productId.split("_")[0].replace(".jpg", "").trim();
                        
                        System.out.println("Searching for pcode: [" + pcodeStr + "] (length: " + pcodeStr.length() + ")");
                        
                        try {
                            // pcode로 상품 찾기
                            ProductEntity similarProduct = productService.getProductByPcode(pcodeStr);
                            
                            if (similarProduct != null) {
                                // 유사도 정보 추가
                                similarProduct.setSimilarity(similarity);
                                similarProducts.add(similarProduct);
                                System.out.println("✓ Found product: " + similarProduct.getProductName());
                            }
                        } catch (Exception e) {
                            System.err.println("✗ Product not found for pcode: [" + pcodeStr + "]");
                        }
                    }
                }
                } else {
                    System.err.println("No valid JSON found in output: " + output.toString());
                }
            } else {
                System.err.println("Python script failed with exit code: " + exitCode);
                System.err.println("Output: " + output.toString());
            }
            
        } catch (Exception e) {
            System.err.println("Error calling Python script: " + e.getMessage());
            e.printStackTrace();
        }
        
        return similarProducts;
    }
    
    /**
     * 기본 vs 개선된 방식 비교 API
     */
    @GetMapping("/product/{id}/compare-similarity")
    public ResponseEntity<String> compareSimilarityMethods(@PathVariable Long id) {
        try {
            ProductEntity product = productService.getProductById(id);
            
            long startBasic = System.currentTimeMillis();
            List<ProductEntity> basicResults = getSimilarProducts(product.getImage(), 5);
            long basicTime = System.currentTimeMillis() - startBasic;
            
            long startEnhanced = System.currentTimeMillis();
            List<ProductEntity> enhancedResults = getSimilarProductsEnhanced(product.getImage(), 5);
            long enhancedTime = System.currentTimeMillis() - startEnhanced;
            
            String comparison = String.format(
                "{\"product_id\":%d,\"basic_method\":{\"time_ms\":%d,\"results_count\":%d,\"top3\":[%s]},\"enhanced_method\":{\"time_ms\":%d,\"results_count\":%d,\"top3\":[%s]}}",
                id,
                basicTime,
                basicResults.size(),
                basicResults.stream()
                    .limit(3)
                    .map(p -> String.format("{\"pcode\":\"%s\",\"score\":%.4f}", p.getPcode(), p.getSimilarity()))
                    .reduce((a, b) -> a + "," + b)
                    .orElse(""),
                enhancedTime,
                enhancedResults.size(),
                enhancedResults.stream()
                    .limit(3)
                    .map(p -> String.format("{\"pcode\":\"%s\",\"score\":%.4f}", p.getPcode(), p.getSimilarity()))
                    .reduce((a, b) -> a + "," + b)
                    .orElse("") 
            );
            
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    /**
     * DB에서 이미지 가져오기
     */
    @GetMapping("/product/image/{id}")
    public ResponseEntity<byte[]> getProductImage(@PathVariable Long id) {
        try {
            ProductEntity product = productService.getProductById(id);
            byte[] imageData = product.getImageFile();
            
            if (imageData != null && imageData.length > 0) {
                return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(imageData);
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
        }
        
        return ResponseEntity.notFound().build();
    }
}
